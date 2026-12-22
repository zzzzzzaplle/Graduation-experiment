from __future__ import annotations

import argparse
import json
from pathlib import Path

from common import load_experiment


def main() -> int:
    parser = argparse.ArgumentParser(description="Find missing, timed-out or failed samples in an experiment.")
    parser.add_argument("--config", type=Path, required=True)
    args = parser.parse_args()
    experiment = load_experiment(args.config)
    failed = 0
    for case in experiment.benchmarks:
        for sample in experiment.samples:
            archive = experiment.archive(case, sample)
            status_path = archive / "status.json"
            try:
                result = json.loads(status_path.read_text(encoding="utf-8"))
                if not isinstance(result, dict):
                    raise ValueError("Expected a sample status object")
            except (OSError, ValueError):
                result = {"status": "missing", "stage": "archive"}
            status = result.get("status", "missing")
            if status == "completed" and not any((archive / case.lower()).rglob("*.java")):
                status = "missing sources"
            if status != "completed":
                failed += 1
                print(f"{case}/sample{sample}: {status} ({result.get('stage', 'unknown')}) | {archive}")
            elif result.get("opencode_status") == "completed":
                notes = []
                if result.get("iecoregen_status") in {"failed", "timeout", "unknown"}:
                    notes.append(f'iEcoreGen: {result["iecoregen_status"]}')
                if result.get("iecoregen_log_missing"):
                    notes.append("missing iEcoreGen log")
                if notes:
                    print(f"{case}/sample{sample}: OpenCode completed, ready for evaluation | {', '.join(notes)}")
    print(f"{failed} sample(s) need attention.")
    return int(failed != 0)


if __name__ == "__main__":
    raise SystemExit(main())
