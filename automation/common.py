from __future__ import annotations

import json
import re
from dataclasses import dataclass
from pathlib import Path
from urllib.parse import quote


def read_properties(path: Path) -> dict[str, str]:
    values = {}
    for line in path.read_text(encoding="utf-8-sig").splitlines():
        line = line.strip()
        if not line or line.startswith(("#", "!")):
            continue
        match = re.fullmatch(r"([^:=\s]+)\s*(?:[:=]\s*|\s+)(.*)", line)
        if match:
            values[match[1]] = match[2]
    if not all(values.get(key) for key in ("model", "url", "apikey")):
        raise ValueError("conf.properties must specify model, url and apikey")
    return values


def write_json(path: Path, data: dict) -> None:
    temporary = path.with_suffix(".tmp")
    temporary.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    temporary.replace(path)


def positive_integer(value: object, key: str) -> int:
    if type(value) is not int or value < 1:
        raise ValueError(f"{key} must be a positive integer")
    return value


def nonnegative_integer(value: object, key: str) -> int:
    if type(value) is not int or value < 0:
        raise ValueError(f"{key} must be a non-negative integer")
    return value


VALID_MODES = {"iecoregen", "iecoregen-opencode", "iecoregen-mbtest"}


def validate_model_dir(value: object) -> str:
    # 归档目录只能是 output_root 下的一级目录，reports 留给评估报告。
    if (not isinstance(value, str) or not value or value != value.strip()
            or value.endswith(".") or value.casefold() == "reports"
            or re.search(r'[<>:"/\\|?*\x00-\x1f]', value)
            or re.fullmatch(r"con|aux|nul|prn|conin\$|conout\$|(?:com|lpt)[1-9¹²³]",
                            value.partition(".")[0].rstrip(), re.IGNORECASE)):
        raise ValueError("model_dir must be a single valid directory name other than 'reports'")
    return value


@dataclass(frozen=True)
class Experiment:
    benchmark_root: Path
    output_root: Path
    properties: Path
    model: str
    mode: str
    benchmarks: tuple[str, ...]
    samples: tuple[int, ...]
    image: str
    workers: int
    generation_timeout: int
    opencode_timeout: int
    test_lib: Path | None
    test_timeout: int
    max_test_repair_iterations: int = 3
    max_repair_iterations: int = 1
    model_dir_override: str | None = None

    @property
    def model_dir(self) -> str:
        if self.model_dir_override is not None:
            return self.model_dir_override
        encoded = quote(self.model, safe="-_.")
        if encoded.endswith("."):
            encoded = encoded.rstrip(".") + "%2E" * (len(encoded) - len(encoded.rstrip(".")))
        if not encoded or re.fullmatch(r"(?i:con|aux|nul|prn|com[1-9]|lpt[1-9])(?:\..*)?", encoded):
            return "model-" + quote(self.model, safe="")
        return encoded

    def archive(self, case: str, sample: int) -> Path:
        return self.output_root / self.model_dir / case / f"sample{sample}"


def load_experiment(path: Path) -> Experiment:
    import yaml

    path = path.resolve(strict=True)
    config = yaml.safe_load(path.read_text(encoding="utf-8"))
    if not isinstance(config, dict):
        raise ValueError("experiment.yaml must contain a mapping")
    mode = config.get("mode")
    if mode not in VALID_MODES:
        raise ValueError("mode must be iecoregen, iecoregen-opencode or iecoregen-mbtest")
    cases = config.get("benchmarks")
    if not isinstance(cases, list) or not cases or any(
        not isinstance(case, str) or not re.fullmatch(r"PA\d+", case) for case in cases
    ):
        raise ValueError("benchmarks must be a nonempty list such as [PA19, PA20]")
    samples = config.get("samples")
    if not isinstance(samples, list) or not samples:
        raise ValueError("samples must be a nonempty list of sample numbers")
    samples = tuple(dict.fromkeys(positive_integer(sample, "sample") for sample in samples))

    def location(key: str, default: str | None = None) -> Path:
        value = config.get(key, default)
        if not isinstance(value, str) or not value.strip():
            raise ValueError(f"{key} must be a path")
        return (path.parent / Path(value).expanduser()).resolve()

    benchmark = location("benchmark_root", "JavaBench")
    output = location("output_root", "local_results")
    if output == benchmark or output.is_relative_to(benchmark) or benchmark.is_relative_to(output):
        raise ValueError("output_root must be separate from benchmark_root")
    properties = location("conf_properties")
    if properties.is_relative_to(output):
        raise ValueError("Place conf.properties outside output_root")
    model = read_properties(properties)["model"]
    return Experiment(
        benchmark, output, properties, model, mode, tuple(dict.fromkeys(cases)), samples,
        str(config.get("image", "iecoregen:experiment")),
        positive_integer(config.get("workers", 1), "workers"),
        positive_integer(config.get("generation_timeout_seconds", 1800), "generation_timeout_seconds"),
        positive_integer(config.get("opencode_timeout_seconds", 1800), "opencode_timeout_seconds"),
        location("test_lib") if config.get("test_lib") else None,
        positive_integer(config.get("test_timeout_seconds", 600), "test_timeout_seconds"),
        nonnegative_integer(config.get("max_test_repair_iterations", 3), "max_test_repair_iterations"),
        nonnegative_integer(config.get("max_repair_iterations", 1), "max_repair_iterations"),
        model_dir_override=validate_model_dir(config["model_dir"]) if "model_dir" in config else None,
    )
