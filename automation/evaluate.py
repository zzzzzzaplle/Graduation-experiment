from __future__ import annotations

import argparse
import csv
import json
import math
import os
import shutil
import subprocess
import tempfile
from pathlib import Path
from xml.etree import ElementTree as ET

from common import load_experiment


# Edit these two lists to choose which archived runs to evaluate.
# They select tests only; experiment.yaml still controls model and paths.
TEST_BENCHMARKS = ["PA19", "PA20", "PA21", "PA22"]
TEST_SAMPLES = [1, 2, 3, 4, 5]

BUNDLE = Path(__file__).resolve().parents[1]
JUNIT_NAME = "junit-platform-console-standalone-1.13.3.jar"


def run(command: list[str], cwd: Path, log: Path, timeout: int) -> int:
    with log.open("w", encoding="utf-8") as output:
        return subprocess.run(
            command, cwd=cwd, stdout=output, stderr=subprocess.STDOUT, check=False, timeout=timeout,
        ).returncode


def compile_java(source: Path, classes: Path, deps: list[Path], cwd: Path, log: Path, timeout: int) -> int:
    files = sorted(source.rglob("*.java"))
    if not files:
        log.write_text(f"No Java sources in {source}\n", encoding="utf-8")
        return 1
    classes.mkdir()
    argfile = classes.parent / f"{classes.name}.args"
    argfile.write_text("\n".join('"' + file.resolve().as_posix().replace('"', '\\"') + '"' for file in files) + "\n", encoding="utf-8")
    return run(
        ["javac", "-J-Dstdout.encoding=UTF-8", "-J-Dstderr.encoding=UTF-8", "-encoding", "UTF-8", "-d", str(classes),
         "-cp", os.pathsep.join(map(str, deps)), f"@{argfile}"], cwd, log, timeout,
    )


def empty_result(status: str) -> dict:
    return {"status": status, "compiled": False, "passed": 0, "total": 0, "skipped": 0, "failures": 0, "errors": 0}


def evaluate_sample(source: Path, tests: Path, report: Path, dependencies: list[Path],
                    junit: Path, timeout: int) -> dict:
    report.mkdir(parents=True, exist_ok=True)
    for old in report.glob("TEST-*.xml"):
        old.unlink()
    for old in report.glob("*.log"):
        old.unlink()
    result = empty_result("compile_error")
    with tempfile.TemporaryDirectory(prefix="iecoregen-eval-") as directory:
        work = Path(directory).resolve()
        code_classes = work / "classes"
        test_classes = work / "test-classes"
        try:
            if compile_java(source, code_classes, dependencies, work, report / "compile-code.log", timeout):
                return result
            result["compiled"] = True
            if compile_java(tests, test_classes, [code_classes, junit, *dependencies], work, report / "compile-tests.log", timeout):
                result["status"] = "test_compile_error"
                return result

            for resource in tests.rglob("*"):
                if resource.is_file() and resource.suffix not in {".java", ".class"} and "build" not in resource.relative_to(tests).parts:
                    target = test_classes / resource.relative_to(tests)
                    target.parent.mkdir(parents=True, exist_ok=True)
                    shutil.copyfile(resource, target)

            run(
                ["java", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-jar", str(junit),
                 "execute", "--scan-classpath", str(test_classes),
                 "--class-path", os.pathsep.join(map(str, [test_classes, code_classes, *dependencies])),
                 "--reports-dir", str(report), "--disable-ansi-colors", "--fail-if-no-tests"],
                work, report / "junit-console.log", timeout,
            )
        except subprocess.TimeoutExpired:
            result["status"] = "timeout"
            return result

        for xml in report.glob("TEST-*.xml"):
            suite = ET.parse(xml).getroot()
            for key, attr in (("total", "tests"), ("skipped", "skipped"), ("failures", "failures"), ("errors", "errors")):
                result[key] += int(suite.get(attr, "0"))
        result["passed"] = result["total"] - result["skipped"] - result["failures"] - result["errors"]
        result["status"] = "ok" if result["total"] else "no_tests"
    return result


def pass_at_k(total: int, successful: int, k: int) -> str:
    if total < k:
        return ""
    return f"{1 - math.comb(total - successful, k) / math.comb(total, k):.6f}"


def write_reports(root: Path, stage: str, rows: list[dict]) -> None:
    root.mkdir(parents=True, exist_ok=True)
    with (root / f"summary-{stage}.csv").open("w", encoding="utf-8", newline="") as output:
        writer = csv.DictWriter(output, fieldnames=list(rows[0]))
        writer.writeheader()
        writer.writerows(rows)
    with (root / f"pass-at-k-{stage}.csv").open("w", encoding="utf-8", newline="") as output:
        writer = csv.writer(output)
        writer.writerow(("benchmark", "model", "samples", "compile@1", "compile@3", "pass@1", "pass@3"))
        for case in dict.fromkeys(row["benchmark"] for row in rows):
            group = [row for row in rows if row["benchmark"] == case]
            compiled = sum(row["compiled"] for row in group)
            passed = sum(row["status"] == "ok" and row["passed"] == row["total"] for row in group)
            writer.writerow([case, group[0]["model"], len(group), *(
                pass_at_k(len(group), count, k) for count in (compiled, passed) for k in (1, 3)
            )])


def main() -> int:
    parser = argparse.ArgumentParser(description="Evaluate archived Java sources using the host JDK and JUnit.")
    parser.add_argument("--config", type=Path, required=True)
    parser.add_argument("--stage", choices=("final", "iecoregen"), default="final")
    args = parser.parse_args()
    experiment = load_experiment(args.config)
    if not TEST_BENCHMARKS or not TEST_SAMPLES:
        parser.error("TEST_BENCHMARKS and TEST_SAMPLES must not be empty.")
    if not experiment.test_lib:
        parser.error("Set test_lib to the directory with the JUnit and Mockito JARs.")
    junit = experiment.test_lib / JUNIT_NAME
    if not junit.is_file():
        parser.error(f"Missing {junit}")
    dependencies = sorted(set((BUNDLE / "lib").glob("*.jar")) |
                          {jar for jar in experiment.test_lib.glob("*.jar") if jar != junit})
    rows = []
    for case in TEST_BENCHMARKS:
        tests = experiment.benchmark_root / case / "testcode"
        for sample in TEST_SAMPLES:
            archive = experiment.archive(case, sample)
            source = archive / case.lower()
            if args.stage == "iecoregen" and experiment.mode == "iecoregen-opencode":
                source = archive / "iecoregen" / case.lower()
            try:
                generation = json.loads((archive / "status.json").read_text(encoding="utf-8")).get("status", "missing")
            except (OSError, ValueError):
                generation = "missing"
            result = empty_result("missing_sources")
            if source.is_dir():
                result = evaluate_sample(source, tests, archive / "evaluation" / args.stage,
                                         dependencies, junit, experiment.test_timeout)
            row = {"benchmark": case, "model": experiment.model, "sample": sample, "generation": generation, **result}
            rows.append(row)
            print(f'{case}/sample{sample}: {result["status"]} {result["passed"]}/{result["total"]}', flush=True)
    write_reports(experiment.output_root / "reports" / experiment.model_dir, args.stage, rows)
    return int(any(row["status"] != "ok" for row in rows))


if __name__ == "__main__":
    raise SystemExit(main())
