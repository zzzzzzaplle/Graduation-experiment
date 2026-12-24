from __future__ import annotations

import json
import os
import re
import shutil
import signal
import subprocess
import sys
import tempfile
from collections import deque
from collections.abc import Callable
from pathlib import Path
from threading import Thread
from xml.etree import ElementTree as ET

from common import read_properties, write_json
from prepare_inputs import prepare_static_inputs, strip_algorithm_from_skeleton


WORKSPACE = Path("/workspace/JavaBench")
MBTEST_TMP = Path(tempfile.gettempdir()) / "mbtest"
PROPERTIES = Path("/run/iecoregen/conf.properties")
JAR = Path("/opt/iecoregen/iEcoreGen-standalone.jar")
SKILL = Path("/opt/iecoregen/iecoregen-generate/SKILL.md")
AGENTS_DIR = Path("/opt/iecoregen/agents")
LIB_DIR = Path("/workspace/lib")
JUNIT_NAME = "junit-platform-console-standalone-1.13.3.jar"
GENERATION_TOOL = Path(__file__).with_name("iecoregen_generate.js")

SKELETON_READY_MARKER = "Enhancing generated code at"
GENERATION_FAILURE = re.compile(
    r"Failed to execute EMF generator|^Command error:|"
    r"^\s*(?:[a-zA-Z_]\w*\.)+[A-Z]\w*(?:Exception|Error):|"
    r"We cannot generate valid code at this stage", re.M,
)
FATAL_GENERATION_FAILURE = re.compile(
    r"Failed to execute EMF generator|^Command error:|"
    r"Failed after maximum retry|"
    r"We cannot generate valid code at this stage", re.M,
)
WORKFLOW_DONE_MARKER = re.compile(r"\bINFO\s+Workflow\s+-\s+Done\.")
SUMMARY_ERROR_LINES = 20
SUMMARY_TAIL_LINES = 30
SUMMARY_LINE_BYTES = 200
SUMMARY_JAVA_LIST_BYTES = 4096
MAX_FAILURE_STACK_LINES = 25


def run_stage(command: list[str], project: Path, log: Path, timeout: int,
              credentials: str, env: dict[str, str] | None = None, *,
              on_line: Callable[[str], None] | None = None,
              append: bool = False, header: str | None = None) -> tuple[int, bool]:
    mode = "a" if append else "w"
    with log.open(mode, encoding="utf-8") as output:
        if header:
            output.write(header)
            output.flush()
        process = subprocess.Popen(
            command, cwd=project, env=env, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
            stdin=subprocess.DEVNULL, text=True, encoding="utf-8", errors="replace", start_new_session=True,
        )
        assert process.stdout is not None

        def copy_output() -> None:
            for line in process.stdout:
                output.write(line.replace(credentials, "***REDACTED***"))
                output.flush()
                if on_line is not None:
                    on_line(line)

        copier = Thread(target=copy_output)
        copier.start()
        timed_out = False
        try:
            process.wait(timeout=timeout)
        except subprocess.TimeoutExpired:
            timed_out = True
        finally:
            try:
                os.killpg(process.pid, signal.SIGKILL)
            except ProcessLookupError:
                pass
            process.wait()
            copier.join()
            process.stdout.close()
        return process.returncode, timed_out


def install_helpers(project: Path, case: str) -> None:
    relative = Path("edu") / case.lower()
    source = project / "src" / relative
    destination = project / "src-gen" / relative
    if not source.is_dir():
        return
    for helper in source.rglob("*.java"):
        target = destination / helper.relative_to(source)
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.move(helper, target)


def copy_helpers_into(project: Path, destination_root: Path, case: str) -> None:
    relative = Path("edu") / case.lower()
    source = project / "src" / relative
    destination = destination_root / relative
    if not source.is_dir():
        return
    for helper in source.rglob("*.java"):
        target = destination / helper.relative_to(source)
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(helper, target)


def make_tree_readonly(path: Path) -> None:
    if path.is_file():
        path.chmod(0o444)
        return
    if not path.is_dir():
        return
    for item in path.rglob("*"):
        if item.is_file():
            item.chmod(0o444)


def copy_java_tree(source: Path, dest: Path) -> int:
    if dest.exists():
        shutil.rmtree(dest)
    count = 0
    if not source.is_dir():
        return count
    for file in sorted(source.rglob("*.java")):
        if not file.is_file():
            continue
        target = dest / file.relative_to(source)
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(file, target)
        count += 1
    return count


def copy_matching_files(source: Path, dest: Path, pattern: str) -> int:
    if dest.exists():
        shutil.rmtree(dest)
    count = 0
    if not source.is_dir():
        return count
    for file in sorted(source.rglob(pattern)):
        if not file.is_file():
            continue
        target = dest / file.relative_to(source)
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(file, target)
        count += 1
    return count


def has_sources(project: Path) -> bool:
    return any((project / "src-gen").rglob("*.java"))


def generation_report(project: Path, exit_code: int | None = None, *, timed_out: bool = False) -> dict:
    log = project / "iecoregen.log"
    log_missing = not log.is_file() or log.stat().st_size == 0
    fatal_failure = False
    any_exception = False
    workflow_done = False
    if not log_missing:
        with log.open(encoding="utf-8", errors="replace") as lines:
            for line in lines:
                if FATAL_GENERATION_FAILURE.search(line):
                    fatal_failure = True
                if GENERATION_FAILURE.search(line):
                    any_exception = True
                if WORKFLOW_DONE_MARKER.search(line):
                    workflow_done = True
    recovered_exceptions = any_exception and not fatal_failure and workflow_done
    failure = fatal_failure or (any_exception and not workflow_done)
    if timed_out:
        outcome = "timeout"
    elif failure or (exit_code is not None and (exit_code != 0 or not has_sources(project) or not workflow_done)):
        outcome = "failed"
    elif exit_code is None:
        outcome = "unknown"
    else:
        outcome = "completed"
    report = {
        "iecoregen_status": outcome,
        "iecoregen_exit_code": exit_code,
        "iecoregen_log_missing": log_missing,
    }
    if recovered_exceptions:
        report["iecoregen_recovered_exceptions"] = True
    return report


def summary_excerpt(line: str) -> str:
    text = line.rstrip("\r\n")
    prefix = text[:SUMMARY_LINE_BYTES].encode("utf-8")
    if len(text) <= SUMMARY_LINE_BYTES and len(prefix) <= SUMMARY_LINE_BYTES:
        return text
    return prefix[:SUMMARY_LINE_BYTES - 3].decode("utf-8", errors="ignore") + "..."


def generation_summary(project: Path, report: dict) -> str:
    log = project / "iecoregen.log"
    line_count = 0
    error_count = 0
    errors = []
    tail = deque(maxlen=SUMMARY_TAIL_LINES)
    if log.is_file():
        with log.open(encoding="utf-8", errors="replace") as lines:
            for line_count, line in enumerate(lines, 1):
                tail.append(f"{line_count}: {summary_excerpt(line)}")
                if match := GENERATION_FAILURE.search(line):
                    error_count += 1
                    if len(errors) < SUMMARY_ERROR_LINES:
                        start = max(0, match.start() - 40)
                        excerpt = summary_excerpt(line[start:])
                        errors.append(f"{line_count}: {'...' if start else ''}{excerpt}")

    java_files = sorted(
        path.relative_to(project).as_posix()
        for path in (project / "src-gen").rglob("*.java") if path.is_file()
    )
    listed_files = []
    remaining_bytes = SUMMARY_JAVA_LIST_BYTES
    for path in java_files:
        entry = f"- {path}"
        entry_bytes = len(entry.encode("utf-8")) + 1
        if entry_bytes > remaining_bytes:
            break
        listed_files.append(entry)
        remaining_bytes -= entry_bytes
    if len(listed_files) < len(java_files):
        listed_files.append(f"Showing {len(listed_files)} of {len(java_files)}. Use src-gen/**/*.java to list all files.")

    exit_code = report.get("iecoregen_exit_code")
    sections = [
        f"Generation status: {report['iecoregen_status']}",
        f"Java exit code: {exit_code if exit_code is not None else 'unavailable'}",
        f"Log: {log.name} ({line_count} lines)",
    ]
    if reason := report.get("reason"):
        sections.append(f"Reason: {summary_excerpt(reason)}")
    return "\n".join([
        *sections, "",
        f"Java files under src-gen/ ({len(java_files)}):", *(listed_files or ["(none)"]), "",
        f"Matching failure lines ({len(errors)} of {error_count}):", *(errors or ["(none)"]), "",
        f"Log tail ({len(tail)} of {line_count} lines):", *(tail or ["(none)"]),
    ])


def run_generation(project: Path, timeout: int, credentials: str, *,
                   on_line: Callable[[str], None] | None = None) -> dict:
    workflow_arg = (project / "src" / "sample.mwe2").as_uri().removeprefix("file://")
    exit_code, timed_out = run_stage(
        ["java", "-jar", str(JAR), "-gen", workflow_arg],
        project, project / "iecoregen.log", timeout, credentials, on_line=on_line,
    )
    return generation_report(project, exit_code, timed_out=timed_out)


def generate_for_opencode() -> str:
    task = json.loads((WORKSPACE / "task.json").read_text(encoding="utf-8"))
    project = WORKSPACE / task["case"]
    report_path = WORKSPACE / "iecoregen-status.json"
    credentials = read_properties(PROPERTIES)["apikey"]
    try:
        (WORKSPACE / ".iecoregen-started").mkdir()
    except FileExistsError:
        if report_path.is_file():
            report = json.loads(report_path.read_text(encoding="utf-8"))
        else:
            return generation_summary(project, {"iecoregen_status": "running"})
    else:
        report = generation_report(project)
        try:
            report = run_generation(project, task["generation_timeout"], credentials)
            if has_sources(project):
                install_helpers(project, task["case"])
                shutil.copytree(project / "src-gen", WORKSPACE / "iecoregen-sources")
        except OSError as error:
            report.update(iecoregen_status="failed", reason=str(error).replace(credentials, "***REDACTED***"))
        write_json(report_path, report)
    return generation_summary(project, report)


def write_opencode_config(work_dir: Path, properties: dict[str, str], *,
                          allow_opt: bool = False) -> None:
    name = properties["model"]
    external = {"/workspace/lib/*": "allow"}
    if allow_opt:
        external["/opt/iecoregen/*"] = "allow"
    write_json(work_dir / "opencode.json", {
        "$schema": "https://opencode.ai/config.json",
        "permission": {
            "external_directory": external,
        },
        "provider": {
            "experiment": {
                "npm": "@ai-sdk/openai-compatible",
                "name": "Experiment model",
                "options": {"baseURL": properties["url"].rstrip("/"), "apiKey": "{env:IECOREGEN_API_KEY}"},
                "models": {name: {"name": name}},
            },
        },
    })


def opencode_env(credentials: str, *, profile: str | None = None) -> dict[str, str]:
    env = {
        **os.environ,
        "IECOREGEN_API_KEY": credentials,
        "OPENCODE_DISABLE_AUTOUPDATE": "true",
    }
    if profile:
        home = Path(tempfile.gettempdir()) / "opencode-home" / profile
        data = home / ".local" / "share"
        state = home / ".local" / "state"
        cache = home / ".cache"
        config = home / ".config"
        for directory in (home, data, state, cache, config):
            directory.mkdir(parents=True, exist_ok=True)
        env.update({
            "HOME": str(home),
            "XDG_DATA_HOME": str(data),
            "XDG_STATE_HOME": str(state),
            "XDG_CACHE_HOME": str(cache),
            "XDG_CONFIG_HOME": str(config),
        })
    return env


def opencode_command(work_dir: Path, model_name: str, prompt: str) -> list[str]:
    return ["opencode", "run", "--model", f"experiment/{model_name}", "--dir", str(work_dir), prompt]


def prepare_opencode(project: Path, properties: dict[str, str]) -> list[str]:
    name = properties["model"]
    skill_path = project / ".opencode" / "skills" / "iecoregen-generate" / "SKILL.md"
    skill_path.parent.mkdir(parents=True)
    shutil.copyfile(SKILL, skill_path)
    tool_dir = project / ".opencode" / "tools"
    tool_dir.mkdir()
    shutil.copyfile(GENERATION_TOOL, tool_dir / GENERATION_TOOL.name)
    write_opencode_config(project, properties, allow_opt=True)
    prompt = (
        "First load the iecoregen-generate skill and call the iecoregen_generate tool once to run "
        "iEcoreGen. The tool uses the experiment's generation timeout and installs the staged Java "
        "helpers before returning. Use its summary and the generated Java in src-gen. "
        "If needed, search iecoregen.log or read only the relevant line range. "
        "Then read requirement.txt and review the generated Java against the requirements. "
        "If generation reports a failure and produced partial Java sources, continue repairing those "
        "sources without rerunning the JAR. If it produced no Java sources, report the failure. "
        "Fix incorrect or missing behavior in the Java sources under src-gen. "
        "Add Java classes there when needed. You can compile the source with Java 21 and the EMF "
        "JARs in /workspace/lib. Save the corrected implementation in src-gen."
    )
    return opencode_command(project, name, prompt)


def render_testgen_prompt(prompt_file: Path, max_test_repair_iterations: int) -> str:
    text = prompt_file.read_text(encoding="utf-8")
    if max_test_repair_iterations == 3:
        return text
    if max_test_repair_iterations == 0:
        text = text.replace("Max 3 Repair Rounds", "Compile Check Only, 0 Repair Rounds")
        text = text.replace(
            "Perform **at most 3 test-compilation repair rounds** (`max_test_repair_iterations = 3`). "
            "If an individual test method still fails to compile on the final round, remove only the "
            "uncompilable method so the rest of `test/` compiles cleanly.",
            "Do **not** perform iterative test-compilation repair (`max_test_repair_iterations = 0`).",
        )
        return text
    text = text.replace("Max 3 Repair Rounds", f"Max {max_test_repair_iterations} Repair Rounds")
    text = text.replace(
        "at most 3 test-compilation repair rounds** (`max_test_repair_iterations = 3`)",
        f"at most {max_test_repair_iterations} test-compilation repair rounds** "
        f"(`max_test_repair_iterations = {max_test_repair_iterations}`)",
    )
    return text


def runtime_dependencies() -> tuple[Path, list[Path]]:
    junit = LIB_DIR / JUNIT_NAME
    deps = sorted(jar for jar in LIB_DIR.glob("*.jar") if jar.name != JUNIT_NAME)
    return junit, deps


def compile_java_files(files: list[Path], classes_dir: Path, classpath: list[Path],
                       cwd: Path, log_path: Path, timeout: int) -> int:
    if not files:
        log_path.write_text("No Java files to compile.\n", encoding="utf-8")
        return 1
    classes_dir.mkdir(parents=True, exist_ok=True)
    argfile = classes_dir.parent / f"{classes_dir.name}.args"
    argfile.write_text(
        "\n".join('"' + f.resolve().as_posix().replace('"', '\\"') + '"' for f in files) + "\n",
        encoding="utf-8",
    )
    with log_path.open("w", encoding="utf-8") as out:
        return subprocess.run(
            ["javac", "-J-Dstdout.encoding=UTF-8", "-J-Dstderr.encoding=UTF-8",
             "-encoding", "UTF-8", "-d", str(classes_dir),
             "-cp", os.pathsep.join(map(str, classpath)), f"@{argfile}"],
            cwd=cwd, stdout=out, stderr=subprocess.STDOUT, check=False, timeout=timeout,
        ).returncode


def can_compile_sources(source_dir: Path, timeout: int, log_path: Path | None = None) -> bool:
    files = sorted(source_dir.rglob("*.java"))
    if not files:
        return False
    _, deps = runtime_dependencies()
    with tempfile.TemporaryDirectory(prefix="iecoregen-javac-") as tmp:
        work = Path(tmp)
        log = log_path if log_path is not None else (work / "javac.log")
        return compile_java_files(files, work / "classes", deps, work, log, timeout) == 0


def format_failure_report(summary: dict, failed_cases: list[dict]) -> str:
    lines = [
        f"JUnit Execution Summary: total={summary['total']}, passed={summary['passed']}, "
        f"failures={summary['failures']}, errors={summary['errors']}, skipped={summary['skipped']}",
        "",
    ]
    if not failed_cases:
        lines.append("All executed tests passed.")
        return "\n".join(lines) + "\n"
    for index, item in enumerate(failed_cases, 1):
        lines.append(f"=== Failure {index}: {item['classname']}#{item['name']} [{item['kind']}] ===")
        if item.get("type"):
            lines.append(f"Exception type: {item['type']}")
        if item.get("message"):
            lines.append(f"Message: {item['message']}")
        if item.get("trace"):
            lines.append("Stack trace excerpt:")
            lines.extend(f"  {trace_line}" for trace_line in item["trace"])
        lines.append("")
    return "\n".join(lines).rstrip() + "\n"


def execute_junit_suite(code_dir: Path, tests_dir: Path, report_dir: Path, timeout: int) -> dict:
    if report_dir.exists():
        shutil.rmtree(report_dir)
    report_dir.mkdir(parents=True, exist_ok=True)

    junit, deps = runtime_dependencies()
    test_files = sorted(tests_dir.rglob("*.java")) if tests_dir.is_dir() else []
    summary = {
        "status": "code_compile_error",
        "code_compiled": False,
        "test_batch_compiled": False,
        "test_files_total": len(test_files),
        "test_files_compiled": 0,
        "failed_test_files": [],
        "passed": 0,
        "total": 0,
        "skipped": 0,
        "failures": 0,
        "errors": 0,
    }
    if not test_files:
        summary["status"] = "no_tests"
        write_json(report_dir / "summary.json", summary)
        (report_dir / "junit_failures.txt").write_text("No test files were generated.\n", encoding="utf-8")
        return summary

    with tempfile.TemporaryDirectory(prefix="iecoregen-junit-") as tmp:
        work = Path(tmp)
        code_classes = work / "classes"
        test_classes = work / "test-classes"
        code_files = sorted(code_dir.rglob("*.java"))
        try:
            if compile_java_files(code_files, code_classes, deps, work, report_dir / "compile-code.log", timeout):
                write_json(report_dir / "summary.json", summary)
                (report_dir / "junit_failures.txt").write_text("Business code failed to compile.\n", encoding="utf-8")
                return summary
            summary["code_compiled"] = True

            test_cp = [code_classes, junit, *deps]
            if compile_java_files(test_files, test_classes, test_cp, work, report_dir / "compile-tests.log", timeout) == 0:
                summary["test_batch_compiled"] = True
                summary["test_files_compiled"] = len(test_files)
            else:
                # Fallback: compile helper test sources first, then compile each test file individually
                # so one uncompilable test file does not discard valid test classes.
                if test_classes.exists():
                    shutil.rmtree(test_classes)
                test_classes.mkdir(parents=True, exist_ok=True)
                helpers = [f for f in test_files if not re.search(r"Tests?\.java$", f.name)]
                candidates = [f for f in test_files if f not in helpers]
                compiled_count = 0
                if helpers:
                    if compile_java_files(helpers, test_classes, test_cp, work,
                                          report_dir / "compile-test-helpers.log", timeout) == 0:
                        compiled_count += len(helpers)
                    else:
                        for helper in helpers:
                            log_name = f"compile-helper-{helper.stem}.log"
                            if compile_java_files([helper], test_classes, [test_classes, *test_cp],
                                                  work, report_dir / log_name, timeout) == 0:
                                compiled_count += 1
                            else:
                                summary["failed_test_files"].append(helper.relative_to(tests_dir).as_posix())
                for candidate in candidates:
                    log_name = f"compile-test-{candidate.stem}.log"
                    if compile_java_files([candidate], test_classes, [test_classes, *test_cp],
                                          work, report_dir / log_name, timeout) == 0:
                        compiled_count += 1
                    else:
                        summary["failed_test_files"].append(candidate.relative_to(tests_dir).as_posix())
                summary["test_files_compiled"] = compiled_count
                if not any(test_classes.rglob("*.class")):
                    summary["status"] = "test_compile_error"
                    write_json(report_dir / "summary.json", summary)
                    (report_dir / "junit_failures.txt").write_text(
                        "All generated test files failed to compile.\n", encoding="utf-8",
                    )
                    return summary

            with (report_dir / "junit-console.log").open("w", encoding="utf-8") as console_out:
                subprocess.run(
                    ["java", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-jar", str(junit),
                     "execute", "--scan-classpath", str(test_classes),
                     "--include-classname", r"^(Test.*|.+[.$]Test.*|.*Tests?)$",
                     "--class-path", os.pathsep.join(map(str, [test_classes, code_classes, *deps])),
                     "--reports-dir", str(report_dir), "--disable-ansi-colors", "--fail-if-no-tests"],
                    cwd=work, stdout=console_out, stderr=subprocess.STDOUT, check=False, timeout=timeout,
                )
        except subprocess.TimeoutExpired:
            summary["status"] = "timeout"
            write_json(report_dir / "summary.json", summary)
            (report_dir / "junit_failures.txt").write_text("JUnit execution timed out.\n", encoding="utf-8")
            return summary

    failed_cases: list[dict] = []
    for xml in sorted(report_dir.glob("TEST-*.xml")):
        suite = ET.parse(xml).getroot()
        for key, attr in (("total", "tests"), ("skipped", "skipped"), ("failures", "failures"), ("errors", "errors")):
            summary[key] += int(suite.get(attr, "0"))
        for tc in suite.findall(".//testcase"):
            for kind in ("failure", "error"):
                node = tc.find(kind)
                if node is not None:
                    raw_trace = (node.text or "").splitlines()
                    excerpt = [line for line in raw_trace[:MAX_FAILURE_STACK_LINES]]
                    failed_cases.append({
                        "classname": tc.get("classname", ""),
                        "name": tc.get("name", ""),
                        "kind": kind,
                        "type": node.get("type", ""),
                        "message": (node.get("message") or "").strip(),
                        "trace": excerpt,
                    })
                    break
    summary["passed"] = summary["total"] - summary["skipped"] - summary["failures"] - summary["errors"]
    summary["status"] = "ok" if summary["total"] else "no_tests"
    write_json(report_dir / "summary.json", summary)
    (report_dir / "junit_failures.txt").write_text(format_failure_report(summary, failed_cases), encoding="utf-8")
    return summary


def stage_route_workspace(work_dir: Path, static_dir: Path, skeleton_dir: Path,
                          properties: dict[str, str], *, with_diagrams: bool) -> None:
    work_dir.mkdir(parents=True, exist_ok=True)
    for filename in ("requirement.txt", "class_diagram.puml", "target_operations.md"):
        dest = work_dir / filename
        shutil.copyfile(static_dir / filename, dest)
        make_tree_readonly(dest)
    shutil.copytree(skeleton_dir, work_dir / "skeleton")
    make_tree_readonly(work_dir / "skeleton")
    (work_dir / "test").mkdir(exist_ok=True)
    if with_diagrams:
        (work_dir / "diagrams").mkdir(exist_ok=True)
    write_opencode_config(work_dir, properties)


def run_route_feedback(route_key: str, original_sources: Path, static_dir: Path,
                       tests_dir: Path, diagrams_dir: Path | None, out_dir: Path,
                       properties: dict[str, str], task: dict) -> dict:
    credentials = properties["apikey"]
    model_name = properties["model"]
    test_timeout = task["test_timeout"]
    opencode_timeout = task["opencode_timeout"]
    max_repair = task["max_repair_iterations"]
    repair_log = WORKSPACE / f"repair_{route_key}.log"
    repair_dir = MBTEST_TMP / f"repair_{route_key}"
    repair_dir.mkdir(parents=True, exist_ok=True)

    shutil.copytree(original_sources, repair_dir / "src-gen")
    for filename in ("requirement.txt", "class_diagram.puml"):
        shutil.copyfile(static_dir / filename, repair_dir / filename)
        make_tree_readonly(repair_dir / filename)

    eval_before = execute_junit_suite(repair_dir / "src-gen", tests_dir, out_dir / "eval_before", test_timeout)
    route_status = {
        "eval_before": eval_before,
        "repair_rounds": 0,
        "repair_status": "skipped",
    }

    failing_count = eval_before["failures"] + eval_before["errors"]
    if max_repair == 0:
        repair_log.write_text("Feedback repair disabled (max_repair_iterations = 0).\n", encoding="utf-8")
    elif eval_before["status"] != "ok":
        repair_log.write_text(
            f"Feedback repair skipped because initial JUnit status was '{eval_before['status']}'.\n",
            encoding="utf-8",
        )
    elif failing_count == 0:
        repair_log.write_text("Feedback repair skipped because all generated tests passed on Original.\n", encoding="utf-8")
    else:
        prompt = (AGENTS_DIR / "feedback_repair.md").read_text(encoding="utf-8")
        write_opencode_config(repair_dir, properties)
        env = opencode_env(credentials, profile=f"repair_{route_key}")
        current_failures_file = out_dir / "eval_before" / "junit_failures.txt"
        current_eval = eval_before

        for round_idx in range(1, max_repair + 1):
            backup_src = MBTEST_TMP / f".backup_{route_key}_round{round_idx}"
            if backup_src.exists():
                shutil.rmtree(backup_src)
            shutil.copytree(repair_dir / "src-gen", backup_src)

            # Refresh read-only test/ (and diagrams/) before every repair round
            copy_java_tree(tests_dir, repair_dir / "test")
            make_tree_readonly(repair_dir / "test")
            if diagrams_dir is not None and diagrams_dir.is_dir():
                copy_matching_files(diagrams_dir, repair_dir / "diagrams", "*.puml")
                make_tree_readonly(repair_dir / "diagrams")
            shutil.copyfile(current_failures_file, repair_dir / "junit_failures.txt")

            header = f"=== Feedback Repair Round {round_idx}/{max_repair} ===\n"
            exit_code, timed_out = run_stage(
                opencode_command(repair_dir, model_name, prompt),
                repair_dir, repair_log, opencode_timeout, credentials, env,
                append=(round_idx > 1), header=header,
            )
            route_status["repair_rounds"] = round_idx
            diagnosis = repair_dir / "repair_diagnosis.md"
            if diagnosis.is_file():
                shutil.copyfile(diagnosis, out_dir / "repair_diagnosis.md")

            eval_after = execute_junit_suite(repair_dir / "src-gen", tests_dir, out_dir / "eval_after", test_timeout)
            if eval_after["status"] == "code_compile_error":
                # Do not leave uncompilable business code; roll back to last compilable snapshot.
                shutil.rmtree(repair_dir / "src-gen")
                shutil.copytree(backup_src, repair_dir / "src-gen")
                eval_after = execute_junit_suite(repair_dir / "src-gen", tests_dir, out_dir / "eval_after", test_timeout)
                eval_after["reverted_uncompilable_repair"] = True
            shutil.rmtree(backup_src, ignore_errors=True)

            route_status["eval_after"] = eval_after
            if timed_out:
                route_status["repair_status"] = "timeout"
                break
            if exit_code != 0:
                route_status["repair_status"] = "failed"
                break
            route_status["repair_status"] = "completed"
            current_eval = eval_after
            current_failures_file = out_dir / "eval_after" / "junit_failures.txt"
            if current_eval["status"] != "ok" or (current_eval["failures"] + current_eval["errors"]) == 0:
                break

    copy_java_tree(repair_dir / "src-gen", out_dir / "sources")
    return route_status


def run_mbtest(task: dict, project: Path, properties: dict[str, str],
               project_config: Path, status: dict) -> int:
    case = task["case"]
    credentials = properties["apikey"]
    model_name = properties["model"]
    opencode_timeout = task["opencode_timeout"]
    test_timeout = task["test_timeout"]
    max_test_repair = task["max_test_repair_iterations"]

    for log_name in ("compile_fix.log", "route_a.log", "route_b.log", "repair_a.log", "repair_b.log"):
        (WORKSPACE / log_name).write_text(f"{log_name} did not start.\n", encoding="utf-8")

    MBTEST_TMP.mkdir(parents=True, exist_ok=True)
    static_dir = MBTEST_TMP / "static_inputs"
    prepare_static_inputs(WORKSPACE / f"{case}_origin.ecore", WORKSPACE / "requirement.txt", static_dir)

    skeleton_dir = WORKSPACE / "skeleton"
    work_a = MBTEST_TMP / "work_a"
    work_b = MBTEST_TMP / "work_b"
    out_a = WORKSPACE / "out_a"
    out_b = WORKSPACE / "out_b"
    out_a.mkdir(exist_ok=True)
    out_b.mkdir(exist_ok=True)

    testgen_results: dict[str, dict] = {}
    testgen_threads: list[Thread] = []
    skeleton_state = {"captured": False, "stripped_methods": 0, "error": None}

    def launch_route_testgen(route_key: str, work_dir: Path, prompt_path: Path, log_path: Path) -> None:
        prompt = render_testgen_prompt(prompt_path, max_test_repair)
        rc, timed_out = run_stage(
            opencode_command(work_dir, model_name, prompt),
            work_dir, log_path, opencode_timeout, credentials,
            opencode_env(credentials, profile=f"route_{route_key}"),
        )
        testgen_results[route_key] = {
            "testgen_exit_code": rc,
            "testgen_status": "timeout" if timed_out else ("completed" if rc == 0 else "failed"),
        }

    def on_iecoregen_line(line: str) -> None:
        if skeleton_state["captured"] or SKELETON_READY_MARKER not in line:
            return
        skeleton_state["captured"] = True
        try:
            shutil.copytree(project / "src-gen", skeleton_dir)
            copy_helpers_into(project, skeleton_dir, case)
            skeleton_state["stripped_methods"] = strip_algorithm_from_skeleton(skeleton_dir)
            stage_route_workspace(work_a, static_dir, skeleton_dir, properties, with_diagrams=False)
            stage_route_workspace(work_b, static_dir, skeleton_dir, properties, with_diagrams=True)
            ta = Thread(target=launch_route_testgen, args=("a", work_a, AGENTS_DIR / "route_a.md", WORKSPACE / "route_a.log"))
            tb = Thread(target=launch_route_testgen, args=("b", work_b, AGENTS_DIR / "route_b.md", WORKSPACE / "route_b.log"))
            ta.start()
            tb.start()
            testgen_threads.extend((ta, tb))
        except OSError as err:
            skeleton_state["error"] = str(err)

    status.update(run_generation(project, task["generation_timeout"], credentials, on_line=on_iecoregen_line))
    project_config.unlink(missing_ok=True)

    if status["iecoregen_status"] != "completed" or not has_sources(project):
        for t in testgen_threads:
            t.join()
        status["status"] = status["iecoregen_status"] if status["iecoregen_status"] != "completed" else "failed"
        status["reason"] = "iEcoreGen did not complete generation. See iecoregen.log."
        return 1

    if skeleton_state["error"]:
        for t in testgen_threads:
            t.join()
        status["reason"] = f"Failed to capture skeleton: {skeleton_state['error']}"
        return 1

    if not skeleton_state["captured"]:
        status["reason"] = f"Skeleton capture marker ({SKELETON_READY_MARKER!r}) was not observed in iecoregen.log."
        return 1

    status["skeleton_stripped_methods"] = skeleton_state["stripped_methods"]
    install_helpers(project, case)
    shutil.copytree(project / "src-gen", WORKSPACE / "iecoregen-sources")

    # Ensure Original business code compiles before running Route A and Route B JUnit suites.
    status["stage"] = "compile_fix"
    if can_compile_sources(project / "src-gen", test_timeout):
        status["original_compile_status"] = "compiled_directly"
        (WORKSPACE / "compile_fix.log").write_text("Original sources compiled without errors.\n", encoding="utf-8")
    else:
        write_opencode_config(project, properties)
        fixer_prompt = (AGENTS_DIR / "compile_fixer.md").read_text(encoding="utf-8")
        fix_rc, fix_timeout = run_stage(
            opencode_command(project, model_name, fixer_prompt),
            project, WORKSPACE / "compile_fix.log", min(opencode_timeout, 900),
            credentials, opencode_env(credentials, profile="compile_fixer"),
        )
        (project / "opencode.json").unlink(missing_ok=True)
        shutil.rmtree(project / ".build", ignore_errors=True)
        if not fix_timeout and fix_rc == 0 and can_compile_sources(project / "src-gen", test_timeout):
            status["original_compile_status"] = "compiled_after_fix"
        elif can_compile_sources(project / "src-gen", test_timeout):
            status["original_compile_status"] = "compiled_after_fix"
        else:
            status["original_compile_status"] = "compile_failed"
            for t in testgen_threads:
                t.join()
            if work_a.is_dir():
                copy_java_tree(work_a / "test", out_a / "tests")
            if work_b.is_dir():
                copy_java_tree(work_b / "test", out_b / "tests")
                copy_matching_files(work_b / "diagrams", out_b / "diagrams", "*.puml")
            status["reason"] = "Original sources failed to compile after compile_fixer. See compile_fix.log."
            return 1

    original_sources = MBTEST_TMP / "original-sources"
    shutil.copytree(project / "src-gen", original_sources)

    status["stage"] = "testgen"
    for t in testgen_threads:
        t.join()

    tests_a_count = copy_java_tree(work_a / "test", out_a / "tests")
    tests_b_count = copy_java_tree(work_b / "test", out_b / "tests")
    diagrams_b_count = copy_matching_files(work_b / "diagrams", out_b / "diagrams", "*.puml")

    status["stage"] = "feedback_repair"
    feedback_results: dict[str, dict] = {}

    def run_feedback_worker(key: str, out_dir: Path, diagrams_dir: Path | None) -> None:
        feedback_results[key] = run_route_feedback(
            key, original_sources, static_dir, out_dir / "tests", diagrams_dir,
            out_dir, properties, task,
        )

    fa = Thread(target=run_feedback_worker, args=("a", out_a, None))
    fb = Thread(target=run_feedback_worker, args=("b", out_b, out_b / "diagrams"))
    fa.start()
    fb.start()
    fa.join()
    fb.join()

    route_a_info = {
        **testgen_results.get("a", {"testgen_status": "not_started"}),
        "test_file_count": tests_a_count,
        **feedback_results["a"],
    }
    route_a_info["status"] = "completed" if route_a_info.get("testgen_status") == "completed" else route_a_info.get("testgen_status", "failed")

    route_b_info = {
        **testgen_results.get("b", {"testgen_status": "not_started"}),
        "diagram_count": diagrams_b_count,
        "test_file_count": tests_b_count,
        **feedback_results["b"],
    }
    route_b_info["status"] = "completed" if route_b_info.get("testgen_status") == "completed" else route_b_info.get("testgen_status", "failed")

    status["route_a"] = route_a_info
    status["route_b"] = route_b_info
    status["opencode_status"] = "completed" if (
        route_a_info["status"] == "completed" and route_b_info["status"] == "completed"
    ) else "partial"
    status.update(status="completed", stage="complete", evaluable=True)
    return 0


def main() -> int:
    status = {"status": "failed", "stage": "iecoregen", "iecoregen_status": "not_started",
              "opencode_status": "not_started", "evaluable": False}
    opencode_log = WORKSPACE / "opencode.log"
    opencode_log.write_text("OpenCode did not start.\n", encoding="utf-8")
    credentials = ""
    project_config = None
    try:
        task = json.loads((WORKSPACE / "task.json").read_text(encoding="utf-8"))
        mode = task["mode"]
        status["mode"] = mode
        if mode == "iecoregen":
            status["opencode_status"] = "disabled"
            opencode_log.write_text("OpenCode is disabled for this experiment.\n", encoding="utf-8")
        case = task["case"]
        project = WORKSPACE / case
        properties = read_properties(PROPERTIES)
        credentials = properties["apikey"]
        project_config = project / "conf.properties"
        shutil.copyfile(PROPERTIES, project_config)

        if mode == "iecoregen":
            status.update(run_generation(project, task["generation_timeout"], credentials))
            if status["iecoregen_status"] != "completed":
                status["status"] = status["iecoregen_status"]
                status["reason"] = "iEcoreGen did not complete generation. See iecoregen.log."
                return 1
            install_helpers(project, case)
        elif mode == "iecoregen-opencode":
            status["stage"] = "opencode"
            command = prepare_opencode(project, properties)
            env = opencode_env(credentials)
            session_timeout = task["opencode_timeout"] + task["generation_timeout"]
            exit_code, timed_out = run_stage(command, project, opencode_log, session_timeout, credentials, env)
            report = WORKSPACE / "iecoregen-status.json"
            observed = generation_report(project)
            if report.is_file():
                recorded = json.loads(report.read_text(encoding="utf-8"))
                observed.update({key: recorded[key] for key in ("iecoregen_status", "iecoregen_exit_code")})
            status.update(observed)
            status["opencode_exit_code"] = exit_code
            if timed_out:
                status.update(status="timeout", opencode_status="timeout")
                return 1
            if exit_code or not has_sources(project):
                status["opencode_status"] = "failed"
                status["reason"] = "OpenCode did not complete the handoff. See opencode.log."
                return 1
            status["opencode_status"] = "completed"
        elif mode == "iecoregen-mbtest":
            opencode_log.write_text("See route_a/, route_b/ and compile_fix.log for iecoregen-mbtest logs.\n", encoding="utf-8")
            return run_mbtest(task, project, properties, project_config, status)
        else:
            raise ValueError(f"Unsupported mode: {mode}")

        status.update(status="completed", stage="complete", evaluable=True)
        return 0
    except (OSError, ValueError, KeyError) as error:
        message = str(error)
        status["reason"] = message.replace(credentials, "***REDACTED***") if credentials else message
        return 1
    finally:
        try:
            if project_config is not None:
                project_config.unlink(missing_ok=True)
        finally:
            write_json(WORKSPACE / "status.json", status)
        print(f'{status["stage"]}: {status["status"]}', flush=True)


if __name__ == "__main__":
    if sys.argv[1:] == ["--generate"]:
        print(generate_for_opencode(), flush=True)
    else:
        raise SystemExit(main())
