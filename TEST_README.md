# JUnit 测试流程

关于 MBTest 的 `eval_before/`、`eval_after/`、Agent 输出和归档条件，见 [MBTest 样本归档说明](docs/MBTest归档说明.md)。

这里测试的是**已经归档的 Java 源码**。入口是 [evaluate.py](automation/evaluate.py)；它不会重新运行 iEcoreGen 或 OpenCode。

## 1. 选结果

改 `evaluate.py` 顶部的两个列表：

```python
TEST_BENCHMARKS = ["PA19", "PA20", "PA21", "PA22"]
TEST_SAMPLES = [1, 2, 3]
```

脚本会逐个测试这些“题目 × sample”组合。请按实际实验设置样本编号，选中的缺失源码会计为失败。

## 2. 从哪里开始

在 `maven-jars` 目录运行：

```powershell
python automation/evaluate.py --config experiment.yaml --stage final
```

`final` 测 OpenCode 处理后的源码。要看 OpenCode 接手前的结果，改用 `--stage iecoregen`；脚本会读取当时保存的源码快照。两次评测分别写报告。

## 3. 每个样本的编译

脚本从 `<output_root>/<model>/PAXX/sampleN/` 取源码，从 `JavaBench/PAXX/testcode/` 取测试。它先在临时目录编译源码，再把编译好的源码和 JUnit 等依赖放进 classpath，编译测试。测试需要的非 Java 资源也会复制过去。

`lib/` 中的 EMF、JUnit、Mockito 等 JAR 会进入 classpath。其中 `junit-platform-console-standalone-1.13.3.jar` 是测试运行器。源码或测试编译失败时，该样本到此结束，不会启动 JUnit。`test_timeout_seconds` 分别限制每次编译和 JUnit 运行，当前是 1200 秒。

## 4. JUnit 运行

编译完成后，脚本用 `java -jar` 启动 JUnit Console，扫描测试类目录，并把测试类、被测类和依赖 JAR 放进运行时 classpath。每个样本都会得到 `junit-console.log` 和 JUnit 生成的 `TEST-*.xml`。脚本从 XML 读取测试总数、跳过数、失败数和错误数，再算出通过数。

## 5. 怎么看结果

单个样本的编译日志、JUnit 日志和 XML 放在 `sampleN/evaluation/<stage>/`。模型汇总放在 `<output_root>/reports/<model>/`：

- `summary-<stage>.csv`：每个样本一行，记录是否编译成功，以及 `passed / total` 等测试数。
- `pass-at-k-<stage>.csv`：每题一行。`compile@k` 看源码是否编译通过；`pass@k` 只有在该样本**所有测试通过**时才算成功。当前计算 `k=1` 和 `k=3`，即从已测样本中抽取 k 个，至少一个成功的概率。
- `project-pass-at-k.csv` 按项目和模型分行，并排列出各阶段的样本数、Pass@1 和 Pass@3。每次评测后根据目录内各阶段已有的逐题报告更新。缺少某个项目的阶段数据时，对应单元格留空。
- `overall-<stage>.csv` 记录各题等权平均后的模型指标。终端也会显示每题和总体的 Pass@1、Pass@3。任一题选中的样本数不足 3 时，该题和总体的 @3 指标留空，终端显示 N/A。

`status=ok` 只表示发现并执行了测试，即使有失败用例也可能是 `ok`；判断测试是否全部通过，应看 `passed`、`total`、`failures` 和 `errors`。缺少归档源码的组合会记为 `missing_sources`。
