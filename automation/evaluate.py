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
# 
# 以 PA19/sample1 为例。
# | 参数 | 被测业务代码目录 | 使用的测试代码 | 评测目的 |
# | --stage final | sample1/pa19/ | JavaBench/PA19/testcode/ | 评测反馈修复前的代码 |
# | --stage route_a | sample1/route_a/pa19/ | JavaBench/PA19/testcode/ | 评测路线 A 修复后的代码 |
# | --stage route_b | sample1/route_b/pa19/ | JavaBench/PA19/testcode/ | 评测路线 B 修复后的代码 |

# 三条

# Edit these two lists to choose which archived runs to evaluate.
# They select tests only; experiment.yaml still controls model and paths.
TEST_BENCHMARKS = ["PA19", "PA20", "PA21", "PA22"]
TEST_SAMPLES = [1, 2, 3, 4, 5]

BUNDLE = Path(__file__).resolve().parents[1]
JUNIT_NAME = "junit-platform-console-standalone-1.13.3.jar"
STAGES = ("final", "iecoregen", "route_a", "route_b")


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


def pass_at_k(total: int, successful: int, k: int) -> float | None:
    if total < k:
        return None
    return 1 - math.comb(total - successful, k) / math.comb(total, k)


def write_metrics(root: Path, stage: str, rows: list[dict]) -> None:
    metrics = ("compile@1", "compile@3", "pass@1", "pass@3")
    scores = []
    model = rows[0]["model"]

    def report(writer, label, prefix, values):
        writer.writerow([*prefix, *("" if v is None else f"{v:.6f}" for v in values)])
        p1, p3 = ("N/A" if v is None else f"{v:.2%}" for v in values[2:])
        print(f"{label}: Pass@1={p1}  Pass@3={p3}")

    with (root / f"pass-at-k-{stage}.csv").open("w", encoding="utf-8", newline="") as output:
        writer = csv.writer(output)
        writer.writerow(("benchmark", "model", "samples", *metrics))
        for case in dict.fromkeys(row["benchmark"] for row in rows):
            group = [row for row in rows if row["benchmark"] == case]
            compiled = sum(row["compiled"] for row in group)
            passed = sum(row["status"] == "ok" and row["passed"] == row["total"] > 0 for row in group)
            values = [pass_at_k(len(group), count, k) for count in (compiled, passed) for k in (1, 3)]
            scores.append(values)
            report(writer, case, [case, model, len(group)], values)

    # Give each benchmark equal weight and require full coverage for each k.
    averages = [None if None in column else sum(column) / len(column) for column in zip(*scores)]
    with (root / f"overall-{stage}.csv").open("w", encoding="utf-8", newline="") as output:
        writer = csv.writer(output)
        writer.writerow(("stage", "model", "benchmarks", "samples", *metrics))
        report(writer, f"{stage} overall", [stage, model, len(scores), len(rows)], averages)


def write_project_comparison(root: Path) -> None:
    projects = {}
    columns = ["benchmark", "model"]
    for stage in STAGES:
        path = root / f"pass-at-k-{stage}.csv"
        if not path.is_file():
            continue
        fields = ("samples", "pass@1", "pass@3")
        columns.extend(f"{stage}_{field}" for field in fields)
        with path.open(encoding="utf-8-sig", newline="") as source:
            for row in csv.DictReader(source):
                case, model = row["benchmark"], row["model"]
                project = projects.setdefault((case, model), {"benchmark": case, "model": model})
                for field in fields:
                    project[f"{stage}_{field}"] = row[field]
    with (root / "project-pass-at-k.csv").open("w", encoding="utf-8", newline="") as output:
        writer = csv.DictWriter(output, fieldnames=columns)
        writer.writeheader()
        writer.writerows(projects.values())


def write_reports(root: Path, stage: str, rows: list[dict]) -> None:
    root.mkdir(parents=True, exist_ok=True)
    with (root / f"summary-{stage}.csv").open("w", encoding="utf-8", newline="") as output:
        writer = csv.DictWriter(output, fieldnames=list(rows[0]))
        writer.writeheader()
        writer.writerows(rows)
    write_metrics(root, stage, rows)
    write_project_comparison(root)


def parse_testcase_outcomes(report: Path) -> dict[str, bool]:
    outcomes: dict[str, bool] = {}
    if not report.is_dir():
        return outcomes
    for xml in sorted(report.glob("TEST-*.xml")):
        try:
            suite = ET.parse(xml).getroot()
        except ET.ParseError:
            continue
        for case in suite.findall(".//testcase"):
            if case.find("skipped") is not None:
                continue
            key = f'{case.get("classname", "")}#{case.get("name", "")}'
            failed = case.find("failure") is not None or case.find("error") is not None
            outcomes[key] = not failed
    return outcomes


def main() -> int:
    parser = argparse.ArgumentParser(description="Evaluate archived Java sources using the host JDK and JUnit.")
    parser.add_argument("--config", type=Path, required=True)
    parser.add_argument("--stage", choices=STAGES, default="final")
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
            if args.stage == "iecoregen" and (archive / "iecoregen" / case.lower()).is_dir():
                source = archive / "iecoregen" / case.lower()
            elif args.stage in {"route_a", "route_b"}:
                source = archive / args.stage / case.lower()
            try:
                generation = json.loads((archive / "status.json").read_text(encoding="utf-8")).get("status", "missing")
            except (OSError, ValueError):
                generation = "missing"
            result = empty_result("missing_sources")
            report_dir = archive / "evaluation" / args.stage
            if source.is_dir():
                result = evaluate_sample(source, tests, report_dir,
                                         dependencies, junit, experiment.test_timeout)
            extra = {}
            if args.stage in {"route_a", "route_b"}:
                baseline_outcomes = parse_testcase_outcomes(archive / "evaluation" / "final")
                stage_outcomes = parse_testcase_outcomes(report_dir)
                if baseline_outcomes and stage_outcomes:
                    extra["newly_passed"] = sum(
                        1 for k, ok in stage_outcomes.items() if ok and baseline_outcomes.get(k) is False
                    )
                    extra["regressions"] = sum(
                        1 for k, ok in stage_outcomes.items() if not ok and baseline_outcomes.get(k) is True
                    )
                else:
                    extra["newly_passed"] = ""
                    extra["regressions"] = ""
            row = {"benchmark": case, "model": experiment.model, "sample": sample, "generation": generation, **result, **extra}
            rows.append(row)
            suffix = ""
            if extra.get("regressions", "") != "":
                suffix = f' (+{extra["newly_passed"]}/-{extra["regressions"]} vs final)'
            print(f'{case}/sample{sample}: {result["status"]} {result["passed"]}/{result["total"]}{suffix}', flush=True)
    write_reports(experiment.output_root / "reports" / experiment.model_dir, args.stage, rows)
    return int(any(row["status"] != "ok" for row in rows))


if __name__ == "__main__":
    raise SystemExit(main())
