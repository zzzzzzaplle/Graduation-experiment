# JavaBench 官方评测说明

[evaluate.py](automation/evaluate.py) 在宿主机上使用 JDK 和 JavaBench 官方测试评测已归档的业务源码。评测不会重新启动 iEcoreGen 或 OpenCode，也不会使用 Agent 生成的测试。

## 1. 选择评测对象

在 [evaluate.py](automation/evaluate.py) 顶部设置 `TEST_BENCHMARKS` 和 `TEST_SAMPLES`。这两个列表独立于 [experiment.yaml](experiment.yaml) 中的生成范围。

例如，评测 PA20 和 PA22 的第 8 号样本时，使用以下设置。

```python
TEST_BENCHMARKS = ["PA20", "PA22"]
TEST_SAMPLES = [8]
```

脚本会评测选中的全部项目与样本组合。缺少源码的组合记为 `missing_sources`，仍计入样本总数。

在 MBTest 模式下，`--stage` 决定从[样本归档目录](docs/MBTest归档说明.md)中读取哪个版本。

| 阶段 | 源码相对路径 | 评测对象 |
| --- | --- | --- |
| `final` | `<包名>/` | 模块一生成的基线代码，尚未接受测试反馈 |
| `route_a` | `route_a/<包名>/` | 模块三结束后保留的最终代码 |
| `iecoregen` | `iecoregen/<包名>/` | 编译修复前的原始快照。若快照目录不存在，脚本会读取 `final` 对应目录 |

## 2. 启动评测

在 `maven-jars/` 下使用与生成实验相同的归档配置。保持两次评测的项目和样本范围一致，先评测基线，再评测最终代码。

```powershell
python automation/evaluate.py --config experiment.yaml --stage final
python automation/evaluate.py --config experiment.yaml --stage route_a
```

## 3. 测试执行流程

宿主机需能直接运行 `java` 和 `javac`，建议使用与实验镜像一致的 JDK 21。`lib/` 提供 EMF、JUnit 和 Mockito 等依赖。

```text
读取指定阶段的业务源码
    ↓
编译业务代码 → 编译 JavaBench/<Case>/testcode/ 下的官方测试
    ↓
复制测试资源，运行 JUnit Console
    ↓
解析 XML 报告，汇总各样本和各项目的结果
```

任一次编译失败，该样本就停止执行。`test_timeout_seconds` 分别限制每次编译和 JUnit 运行的时间。

## 4. 理解评测指标

| 指标 | 含义 |
| --- | --- |
| `passed / total` | 单个样本通过的用例数与测试总数 |
| `compile@k` | 从同一项目中不放回抽取 k 个样本，至少一个业务源码编译成功的概率 |
| `pass@k` | 同样抽取 k 个样本，至少一个样本通过全部官方测试的概率 |

`status=ok` 表示报告中有测试用例。只有 `status=ok` 且 `passed = total > 0` 才算全部通过，跳过的用例不计为通过。

脚本计算 k 为 1 和 3 的结果。某题样本不足 3 个时，该题及总体的 @3 指标留空，终端显示 `N/A`。

## 5. 查看报告

单个样本的编译日志、JUnit 日志和 XML 报告位于 `sample<N>/evaluation/<stage>/`。汇总表位于 `<output_root>/reports/<model_dir>/`。

| 文件 | 内容 |
| --- | --- |
| `summary-<stage>.csv` | 每个样本的编译状态和测试数量 |
| `pass-at-k-<stage>.csv` | 每个项目的编译和测试通过指标 |
| `overall-<stage>.csv` | 各项目等权平均后的总体指标 |
| `project-pass-at-k.csv` | 并列展示各阶段已有的逐题结果，方便对比 `final` 和 `route_a` |
