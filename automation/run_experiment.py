from __future__ import annotations

import argparse
import json
import re
import shutil
import stat
import subprocess
import tempfile
import uuid
from concurrent.futures import ThreadPoolExecutor, as_completed
from dataclasses import replace
from pathlib import Path

from common import Experiment, load_experiment, read_properties, write_json


BUNDLE = Path(__file__).resolve().parents[1]
EMF_CLASSPATH = (
    "org.eclipse.emf.ecore_2.41.0.v20251025-0946.jar",
    "org.eclipse.emf.common_2.44.0.v20251025-0946.jar",
)


def workflow_source(case_dir: Path) -> Path:
    for name in ("src/sample.mwe2", "sample.mwe2", "src/sample1.mwe2"):
        path = case_dir / name
        if path.is_file():
            return path
    raise FileNotFoundError(f"Missing sample.mwe2 in {case_dir}")


def stage_workflow(source: Path, case: str, destination: Path) -> None:
    text = source.read_text(encoding="utf-8-sig")
    replacements = {
        "ecoreFile": f'"model/{case}.ecore"',
        "llmConfig": '"conf.properties"',
        "rootPath": '".."',
        "baseName": f'"{case}"',
    }
    for key, value in replacements.items():
        pattern = rf"^([ \t]*{key}[ \t]*=[ \t]*).*$"
        text, count = re.subn(pattern, lambda match: match[1] + value, text, flags=re.M)
        if count != 1:
            raise ValueError(f"{source.name}: expected one {key} setting")
    text = re.sub(r'^([ \t]*var[ \t]+rootPath[ \t]*=[ \t]*).*$', r'\1".."', text, flags=re.M)

    classpath = []
    for filename in EMF_CLASSPATH:
        if not (BUNDLE / "lib" / filename).is_file():
            raise FileNotFoundError(f"Missing bundled classpath JAR: lib/{filename}")
        classpath.append(f'classpath = "../../lib/{filename}"')

    text = re.sub(r"^[ \t]*classpath[ \t]*=[^\n]*(?:\n|$)", "", text, flags=re.M)
    text = re.sub(
        r"^([ \t]*)llmConfig[ \t]*=.*$",
        lambda match: "\n".join([match[0], *(match[1] + entry for entry in classpath)]),
        text, flags=re.M,
    )
    text, scan_settings = re.subn(
        r"^([ \t]*scanClasspath[ \t]*=[ \t]*).*$", r"\1false", text, flags=re.M,
    )
    if scan_settings == 0:
        text, count = re.subn(
            r"^([ \t]*)(languageModule[ \t]*=.*)$", r"\1scanClasspath = false\n\1\2", text, flags=re.M,
        )
        if count != 1:
            raise ValueError(f"{source.name}: expected one languageModule setting")
    destination.write_text(text, encoding="utf-8")


def is_link(path: Path) -> bool:
    return path.is_symlink() or bool(getattr(path.lstat(), "st_file_attributes", 0) & stat.FILE_ATTRIBUTE_REPARSE_POINT)


def reset_archive(experiment: Experiment, case: str, sample: int) -> Path: #箭头后面写返回值的类型
    root = experiment.output_root
    archive = experiment.archive(case, sample)
    if archive.resolve() != archive or not archive.is_relative_to(root) or archive.parent.parent.parent != root:
        raise ValueError(f"Unexpected sample archive path: {archive}")
    for directory in (archive.parent.parent, archive.parent, archive):
        if directory.exists() and is_link(directory):
            raise ValueError(f"Sample archive cannot traverse a link: {directory}")
    if archive.exists():
        shutil.rmtree(archive)
    archive.mkdir(parents=True)
    return archive


def stage_inputs(experiment: Experiment, case: str, workspace: Path) -> None:
    source = experiment.benchmark_root / case
    project = workspace / case
    for part in ("src", "model"):
        (project / part).mkdir(parents=True)
    shutil.copyfile(source / "model" / f"{case}_origin.ecore", project / "model" / f"{case}.ecore")
    stage_workflow(workflow_source(source), case, project / "src" / "sample.mwe2")
    if experiment.mode == "iecoregen-opencode":
        shutil.copyfile(source / "requirement.txt", project / "requirement.txt")
    elif experiment.mode == "iecoregen-mbtest":
        shutil.copyfile(source / "model" / f"{case}_origin.ecore", workspace / f"{case}_origin.ecore")
        shutil.copyfile(source / "requirement.txt", workspace / "requirement.txt")

    package = case.lower()
    helpers = source / package
    runner = source / "src" / f"{case}Runner.xtend"
    if runner.is_file():
        contents = runner.read_text(encoding="utf-8-sig")
        overlay = re.search(r"overlayFiles\s*=\s*#\[(.*?)\]", contents, re.S)
        if overlay:
            missing = [name for name in re.findall(r'"([^"]+\.java)"', overlay[1]) if not (helpers / name).is_file()]
            if missing:
                raise FileNotFoundError(f"Missing {case} tool sources: {', '.join(missing)}")
    visible_helpers = project / "src" / "edu" / package
    if helpers.is_dir():
        visible_helpers.mkdir(parents=True)
        for path in helpers.rglob("*.java"):
            target = visible_helpers / path.relative_to(helpers)
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(path, target)

    write_json(workspace / "task.json", {
        "case": case,
        "mode": experiment.mode,
        "generation_timeout": experiment.generation_timeout,
        "opencode_timeout": experiment.opencode_timeout,
        "test_timeout": experiment.test_timeout,
        "max_test_repair_iterations": experiment.max_test_repair_iterations,
        "max_repair_iterations": experiment.max_repair_iterations,
    })


def archive_redacted_log(log: Path, dest: Path, credentials: str, fallback: str) -> bool:
    dest.parent.mkdir(parents=True, exist_ok=True)
    if log.is_file() and log.resolve() == log and not is_link(log) and log.stat().st_size:
        with log.open(encoding="utf-8", errors="replace") as source, dest.open("w", encoding="utf-8") as target:
            for line in source:
                target.write(line.replace(credentials, "***REDACTED***"))
        return True
    dest.write_text(fallback, encoding="utf-8")
    return False


def archive_filtered_tree(source: Path, dest: Path, suffixes: set[str]) -> None:
    if not source.is_dir() or is_link(source):
        return
    for file in sorted(source.rglob("*")):
        if not file.is_file() or is_link(file) or file.resolve() != file:
            continue
        if file.suffix.lower() not in suffixes:
            continue
        target = dest / file.relative_to(source)
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(file, target)


def archive_mbtest(workspace: Path, archive: Path, case: str, credentials: str) -> None:
    archive_redacted_log(
        workspace / "compile_fix.log", archive / "compile_fix.log", credentials,
        "No compile_fix log was recorded for this sample.\n",
    )
    archive_sources(workspace / "skeleton", archive / "skeleton" / case.lower(), case)
    for route_key, with_diagrams in (("a", False), ("b", True)):
        route_out = workspace / f"out_{route_key}"
        route_dest = archive / f"route_{route_key}"
        route_dest.mkdir(parents=True, exist_ok=True)
        archive_redacted_log(
            workspace / f"route_{route_key}.log", route_dest / f"route_{route_key}.log", credentials,
            f"No route_{route_key} test-generation log was recorded.\n",
        )
        archive_redacted_log(
            workspace / f"repair_{route_key}.log", route_dest / f"repair_{route_key}.log", credentials,
            f"No route_{route_key} feedback-repair log was recorded.\n",
        )
        archive_sources(route_out / "sources", route_dest / case.lower(), case)
        archive_filtered_tree(route_out / "tests", route_dest / "tests", {".java"})
        if with_diagrams:
            archive_filtered_tree(route_out / "diagrams", route_dest / "diagrams", {".puml"})
        for eval_phase in ("eval_before", "eval_after"):
            archive_filtered_tree(
                route_out / eval_phase, route_dest / eval_phase,
                {".xml", ".log", ".json", ".txt"},
            )
        diagnosis = route_out / "repair_diagnosis.md"
        if diagnosis.is_file() and not is_link(diagnosis) and diagnosis.resolve() == diagnosis:
            archive_redacted_log(diagnosis, route_dest / "repair_diagnosis.md", credentials, "")


def archive_sources(source: Path, dest: Path, case: str) -> None:
    if not source.is_dir() or is_link(source):
        return
    package = Path("edu") / case.lower()
    for file in source.rglob("*.java"):
        if not file.is_file() or is_link(file) or file.resolve() != file:
            continue
        relative = file.relative_to(source)
        if relative.is_relative_to(package):
            relative = relative.relative_to(package)
        target = dest / relative
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(file, target)


def execute_sample(experiment: Experiment, case: str, sample: int) -> str:
    archive = reset_archive(experiment, case, sample)
    status = {"case": case, "sample": sample, "model": experiment.model, "mode": experiment.mode,
              "status": "failed", "stage": "prepare"}
    with tempfile.TemporaryDirectory(prefix="iecoregen-") as directory:
        workspace = Path(directory).resolve()
        try:
            stage_inputs(experiment, case, workspace)
            status["stage"] = "container"
            container = f"iecoregen-{case.lower()}-{sample}-{uuid.uuid4().hex[:12]}"
            command = [
                "docker", "run", "--rm", "--pull=never", "--name", container,
                "--mount", f"type=bind,source={workspace},target=/workspace/JavaBench",
                "--mount", f"type=bind,source={experiment.properties},target=/run/iecoregen/conf.properties,readonly",
                experiment.image,
            ]
            overall_timeout = experiment.generation_timeout + 90
            if experiment.mode == "iecoregen-opencode":
                overall_timeout += experiment.opencode_timeout
            elif experiment.mode == "iecoregen-mbtest":
                repair_budget = experiment.opencode_timeout * max(1, experiment.max_repair_iterations)
                overall_timeout += experiment.opencode_timeout + repair_budget + experiment.test_timeout + 180
            with (archive / "container.log").open("wb") as log:
                try:
                    result = subprocess.run(
                        command, stdout=log, stderr=subprocess.STDOUT, check=False, timeout=overall_timeout,
                    )
                except subprocess.TimeoutExpired:
                    status.update(status="timeout", reason="Container exceeded the host timeout")
                    subprocess.run(["docker", "rm", "--force", container], stdout=log, stderr=subprocess.STDOUT)
                    result = None
            if result is not None:
                status["container_exit_code"] = result.returncode
            result_path = workspace / "status.json"
            if result is not None and result_path.is_file() and not is_link(result_path):
                result_status = json.loads(result_path.read_text(encoding="utf-8"))
                if not isinstance(result_status, dict):
                    raise ValueError("Expected a sample status object")
                status.update(result_status)
                if result.returncode and status["status"] == "completed":
                    status.update(status="failed", reason="Container exited unsuccessfully")
            elif result is not None:
                status["reason"] = "Container exited without a generation status"
        except (OSError, ValueError) as error:
            status["reason"] = str(error)
        finally:
            project = workspace / case
            java_log = project / "iecoregen.log"
            credentials = read_properties(experiment.properties)["apikey"]
            if not archive_redacted_log(
                java_log, archive / "iecoregen.log", credentials,
                "No separate iecoregen log was recorded for this sample.\n",
            ):
                status["iecoregen_log_missing"] = True
            archive_redacted_log(
                workspace / "opencode.log", archive / "opencode.log", credentials,
                "No separate opencode log was recorded for this sample.\n",
            )
            archive_sources(project / "src-gen", archive / case.lower(), case)
            archive_sources(workspace / "iecoregen-sources", archive / "iecoregen" / case.lower(), case)
            if experiment.mode == "iecoregen-mbtest":
                archive_mbtest(workspace, archive, case, credentials)
            model = project / "model" / f"{case}.ecore"
            if model.is_file() and model.resolve() == model:
                shutil.copyfile(model, archive / f"{case}_{sample}.ecore")
            write_json(archive / "status.json", status)
    return status["status"]


def main() -> int:
    parser = argparse.ArgumentParser(description="Run one iEcoreGen container per benchmark sample.")
    parser.add_argument("--config", type=Path, required=True)
    args = parser.parse_args()
    try:
        experiment = load_experiment(args.config)
    except (OSError, ValueError) as error:
        parser.error(str(error))
    image = subprocess.run(["docker", "image", "inspect", experiment.image], stdout=subprocess.DEVNULL, check=False)
    if image.returncode:
        parser.exit(2, f"Cannot use image {experiment.image}. Check Docker and build the generator image first.\n")
    results = []
    with tempfile.TemporaryDirectory(prefix="iecoregen-conf-") as config_dir:
        snapshot = Path(config_dir).resolve() / "conf.properties"
        shutil.copyfile(experiment.properties, snapshot)
        experiment = replace(experiment, properties=snapshot, model=read_properties(snapshot)["model"])
        with ThreadPoolExecutor(max_workers=experiment.workers) as pool:
            tasks = {
                pool.submit(execute_sample, experiment, case, sample): (case, sample)
                for case in experiment.benchmarks for sample in experiment.samples
            }
            for future in as_completed(tasks):
                case, sample = tasks[future]
                try:
                    status = future.result()
                except (OSError, ValueError) as error:
                    print(f"{case}/sample{sample}: failed to archive: {error}")
                    status = "failed"
                print(f"{case}/sample{sample}: {status}", flush=True)
                results.append(status)
    return int(any(status != "completed" for status in results))


if __name__ == "__main__":
    raise SystemExit(main())
