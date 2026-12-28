# 基于顺序图的测试生成与反馈修复

实验要回答一个问题。**在看不到业务实现的情况下，根据需求和模型生成的测试，能否帮助修复业务代码？**

![单个样本从生成到评测的完整流程，绿色为实验产物，蓝色为处理步骤，黄色为判断条件](./MBTest-flow.svg)

[高清 PNG](./MBTest-flow.png) · [矢量图 SVG](./MBTest-flow.svg) · [样本归档说明](./MBTest归档说明.md)

## 1. 启动实验，截取代码骨架

在 `maven-jars` 下启动当前的 `iecoregen-mbtest` 实验。

```powershell
python automation/run_experiment.py --config experiment.yaml
```

[run_experiment.py](../automation/run_experiment.py) 按配置为每个样本准备独立工作区，启动 Docker 容器。容器中的 [run_sample.py](../docker/run_sample.py) 准备原始需求、类图和目标操作清单，再调用 iEcoreGen JAR。

当日志出现 `Enhancing generated code at`，EMF 已生成带规约的代码骨架。Python 立即复制骨架，补入辅助类，移除 Javadoc 的 `Algorithm` 段落，保留接口和操作规约。此时启动测试生成，业务代码继续补全。

## 2. 从同一份骨架并行生成代码和测试

**业务代码一侧**，iEcoreGen 补全方法并合并源码。Python 保存原始源码，再尝试编译。编译失败时由 OpenCode 修复。通过编译的版本作为基线，仍无法编译则该样本提前结束。

**测试一侧**，一个 OpenCode 会话依据[测试生成提示词](../docker/agents/route_a.md)完成三步。输入只有原始需求、类图、目标操作清单和只读骨架副本。

| 谁来做 | 具体做什么 | 产物（位于 `route_a/`） |
| --- | --- | --- |
| 大模型 | 按业务场景写出公开方法的调用顺序、分支、循环和预期结果 | `diagrams/*.json` |
| [gw_testplan](../docker/gw_testplan.js) 与 GraphWalker | 校验 JSON 结构，转换成图模型，遍历模型并将路径整理为测试大纲 | `gw_models/*.gw.json`、`test_plan/test_plan.json` 和 `test_plan/test_plan.md` |
| 大模型 | 按大纲构造对象、调用方法、编写断言，在骨架上编译 JUnit 5 测试。当前提示词最多允许 3 轮编译修正 | `tests/` |

工具固定随机种子为 42，以覆盖全部模型边为目标。**调用路径由模型遍历得到，预期结果来自顺序图。** 即使遍历了全部边，也无法据此判断顺序图是否写对了业务规则。

## 3. 执行测试，按失败原因修复

两边结束后，Python 用生成的测试运行基线代码，报告写入 `route_a/eval_before/`。

- JUnit 正常返回结果且存在失败或错误时，[修复 Agent](../docker/agents/feedback_repair.md) 对照原始需求、类图、测试大纲和失败详情，自行决定修改业务代码、测试代码或两者，随后重跑 JUnit，写入 `eval_after/`。若某轮修改后出现编译错误或仍有失败，报错信息会写入下一轮的 `junit_failures.txt` 继续迭代，直到全部通过或达到 `max_repair_iterations`（当前配置为 1 轮）。
- 测试全部通过，或没有得到有效的 JUnit 结果时，跳过修复，沿用原来的代码和测试。两种情况都可能没有 `eval_after/`。

基线业务代码保留在样本根目录下；反馈阶段结束后的业务代码和测试代码分别存入 `route_a/<包名>/` 和 `route_a/tests/`。

## 4. 用同一套官方测试判断业务代码有没有改善

每个样本保留三个业务代码版本。下表中的 `<包名>` 是项目名的小写形式。

| 版本 | 相对样本根目录的位置 | 用途 |
| --- | --- | --- |
| 原始源码 | `iecoregen/<包名>/` | 保留 iEcoreGen 刚生成的结果 |
| 基线代码 | `<包名>/` | 已通过编译，尚未接受测试反馈。评测名为 `final` |
| 最终代码 | `route_a/<包名>/` | 反馈阶段结束后保留的版本。评测名为 `route_a` |

主流程到归档结束。`completed` 只表示流程完成。官方评测由 [evaluate.py](../automation/evaluate.py) 单独执行。评测范围由脚本顶部的 `TEST_BENCHMARKS` 和 `TEST_SAMPLES` 选定，先跑基线，再跑最终版本。

```powershell
python automation/evaluate.py --config experiment.yaml --stage final
python automation/evaluate.py --config experiment.yaml --stage route_a
```

由于修复时可以改测试，复测通过数上升也可能来自测试本身的变化。使用同一套 JavaBench 官方测试，才能逐条比较哪些用例从失败变为通过，哪些从通过退回失败。

