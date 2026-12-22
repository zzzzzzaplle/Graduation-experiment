from __future__ import annotations

import json
import os
import re
import shutil
import signal
import subprocess
import sys
from collections import deque
from pathlib import Path
from threading import Thread

from common import read_properties, write_json


WORKSPACE = Path("/workspace/JavaBench")
PROPERTIES = Path("/run/iecoregen/conf.properties")
JAR = Path("/opt/iecoregen/iEcoreGen-standalone.jar")
SKILL = Path("/opt/iecoregen/iecoregen-generate/SKILL.md")
GENERATION_TOOL = Path(__file__).with_name("iecoregen_generate.js")

GENERATION_FAILURE = re.compile(
    r"Failed to execute EMF generator|^Command error:|"
    r"^\s*(?:[a-zA-Z_]\w*\.)+[A-Z]\w*(?:Exception|Error):|"
    r"We cannot generate valid code at this stage", re.M,
)
SUMMARY_ERROR_LINES = 20
SUMMARY_TAIL_LINES = 30
SUMMARY_LINE_BYTES = 200
SUMMARY_JAVA_LIST_BYTES = 4096


def run_stage(command: list[str], project: Path, log: Path, timeout: int,
              credentials: str, env: dict[str, str] | None = None) -> tuple[int, bool]:
    with log.open("w", encoding="utf-8") as output:
        process = subprocess.Popen(
            command, cwd=project, env=env, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
            stdin=subprocess.DEVNULL, text=True, encoding="utf-8", errors="replace", start_new_session=True,
        )
        assert process.stdout is not None

        def copy_output() -> None:
            for line in process.stdout:
                output.write(line.replace(credentials, "***REDACTED***"))
                output.flush()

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
    for helper in source.rglob("*.java"):
        target = destination / helper.relative_to(source)
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.move(helper, target)


def has_sources(project: Path) -> bool:
    return any((project / "src-gen").rglob("*.java"))


def generation_report(project: Path, exit_code: int | None = None, *, timed_out: bool = False) -> dict:
    log = project / "iecoregen.log"
    log_missing = not log.is_file() or log.stat().st_size == 0
    failure = False
    if not log_missing:
        with log.open(encoding="utf-8", errors="replace") as lines:
            failure = any(GENERATION_FAILURE.search(line) for line in lines)
    if timed_out:
        outcome = "timeout"
    elif failure or (exit_code is not None and (exit_code != 0 or not has_sources(project))):
        outcome = "failed"
    elif exit_code is None:
        outcome = "unknown"
    else:
        outcome = "completed"
    return {"iecoregen_status": outcome, "iecoregen_exit_code": exit_code, "iecoregen_log_missing": log_missing}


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


def run_generation(project: Path, timeout: int, credentials: str) -> dict:
    workflow_arg = (project / "src" / "sample.mwe2").as_uri().removeprefix("file://")
    exit_code, timed_out = run_stage(
        ["java", "-jar", str(JAR), "-gen", workflow_arg],
        project, project / "iecoregen.log", timeout, credentials,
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


def prepare_opencode(project: Path, properties: dict[str, str]) -> list[str]:
    name = properties["model"]
    skill_path = project / ".opencode" / "skills" / "iecoregen-generate" / "SKILL.md"
    skill_path.parent.mkdir(parents=True)
    shutil.copyfile(SKILL, skill_path)
    tool_dir = project / ".opencode" / "tools"
    tool_dir.mkdir()
    shutil.copyfile(GENERATION_TOOL, tool_dir / GENERATION_TOOL.name)
    write_json(project / "opencode.json", {
        "$schema": "https://opencode.ai/config.json",
        "permission": {
            "external_directory": {
                "/opt/iecoregen/*": "allow",
                "/workspace/lib/*": "allow",
            },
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
    return ["opencode", "run", "--model", f"experiment/{name}", "--dir", str(project), prompt]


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
            env = {
                **os.environ,
                "IECOREGEN_API_KEY": credentials,
                "OPENCODE_DISABLE_AUTOUPDATE": "true",
            }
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
