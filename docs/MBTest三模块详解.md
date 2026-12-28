# MBTest 实验详解

本实验考察一个问题：在看不到业务实现的情况下，根据需求和模型生成的测试能否帮助修复业务代码？

![单个样本从生成到评测的完整流程，绿色为实验产物，蓝色为处理步骤，黄色为判断条件](./MBTest-flow.svg)

[高清 PNG](./MBTest-flow.png) · [矢量图 SVG](./MBTest-flow.svg) · [样本归档说明](./MBTest归档说明.md)

在 `maven-jars/` 下执行以下命令，启动 `iecoregen-mbtest` 实验。

```powershell
python automation/run_experiment.py --config experiment.yaml
```

```text
原始需求与 Ecore 模型
        ↓
模块一生成带规约的代码骨架
        ├── 原始骨架 → 模块一继续补全业务逻辑 → 基线业务代码
        └── 骨架副本 → 模块二生成顺序图和测试 → JUnit 测试代码
                                              ↓ 两边汇合
                                     模块三执行测试与反馈修复
                                              ↓
                                     归档最终代码与测试报告
```

模块二在模块一补全业务逻辑时启动。模块三等两边结束后再运行。下文的提示词均为中文简写，点击文件名可查看原文。

# 模块一 · iEcoreGen-Baseline 基线代码生成

## 1. 粗粒度介绍

本模块向模块二提供**代码骨架副本**，向模块三提供**通过编译、尚未接受测试反馈的业务代码**。

```text
Ecore 模型与系统需求
    ↓
生成操作规约 → 按类审查并修正规约
    ↓
EMF 生成带规约的代码骨架 ──→ 复制骨架，移除 Algorithm → 模块二
    ↓
大模型补全业务方法，程序合并源码
    ↓
编译业务代码
    ├── 通过 → 输出基线业务代码
    └── 失败 → OpenCode 修复编译错误 → Python 复编
                                        ├── 通过 → 输出基线业务代码
                                        └── 失败 → 结束该样本
```

## 2. 中粒度介绍

### 2.1 准备工作区，启动 iEcoreGen

[run_experiment.py](../automation/run_experiment.py) 为每个样本创建独立工作区，复制原始 Ecore 模型、需求文档和辅助 Java 类，并将 MWE2 工作流中的项目路径和依赖路径改为容器内路径。

容器中的 [run_sample.py](../docker/run_sample.py) 直接启动 JAR。以 `<Case>` 表示项目名，命令如下。

```bash
java -jar /opt/iecoregen/iEcoreGen-standalone.jar \
    -gen "/workspace/JavaBench/<Case>/src/sample.mwe2"
```

### 2.2 需求分解与操作规约生成

[EOperationAnnotator.xtend](../../edu.ustb.sei.mde.eecg/src/edu/ustb/sei/mde/eecg/llm/enhancement/EOperationAnnotator.xtend) 的 `getPrompt()` 从 Ecore 包注解中读取系统需求，将其与 PlantUML 类图、待处理操作清单一起放入提示词。

> 根据需求和类图，明确每个操作的职责，为清单中的操作逐一生成规约……

[PromptCommons.xtend](../../edu.ustb.sei.mde.eecg/src/edu/ustb/sei/mde/eecg/llm/enhancement/PromptCommons.xtend) 定义了八个字段，分别为功能描述、算法、相关特征、相关类、输入、输出、前置条件和后置条件。

程序将规约写回 Ecore，并将对应操作标记为 `EECG/generated = true`。若只完成了部分操作，下一次请求只处理剩余操作。

### 2.3 操作规约审查与修正

同一文件中的 `getVerificationPrompt()` 按类组织请求，输入系统需求、类图和当前类已有的操作规约。

> 检查各项规约是否完整、是否与需求一致。只返回需要修改的规约……

程序用返回结果更新对应操作，保留其余规约。

### 2.4 生成骨架，启动模块二

EMF 将规约写入 Java 方法的 Javadoc，业务方法暂时保留待实现标记。Python 监听到 `Enhancing generated code at` 时，立即复制 `src-gen/`，加入辅助类，移除副本中的 `Algorithm` 段落。

原始骨架保留算法描述，供业务补全使用。模块二从此时开始读取只读副本。

### 2.5 补全业务逻辑，合并源码

[CodeCompletion.xtend](../../edu.ustb.sei.mde.eecg/src/edu/ustb/sei/mde/eecg/llm/enhancement/CodeCompletion.xtend) 按类组织请求。`getPrompt()` 由任务说明、EMF 编码规范、精简后的当前类源码和输出格式组成。

> 阅读待实现方法的 Javadoc，依照 Algorithm 补全方法体，保留方法签名，补齐 import，返回完整 Java 类……

这一轮提示词没有单独附上完整需求和类图。模型可通过 `JavaSourceTools` 查询相关源码。程序解析返回的 Java 类，将目标方法合并回原始骨架。

### 2.6 编译业务代码，按需修复

Python 加入辅助类，保存原始业务源码，再用 `javac` 编译。只有编译失败时，才读取 [compile_fixer.md](../docker/agents/compile_fixer.md) 全文并启动一次 OpenCode 会话。

> 运行 javac 查看错误，只修改影响编译的代码。最多修复 3 轮，编译通过后立即停止……

会话结束后，Python 独立复编。复编通过的源码成为基线。

## 3. 细粒度介绍

### 3.1 实验配置参数

当前 [experiment.yaml](../experiment.yaml) 中与模块一相关的配置如下。

| 参数 | 当前值 | 作用 |
| --- | --- | --- |
| `mode` | `iecoregen-mbtest` | 启用三个模块 |
| `benchmarks` | `[PA20, PA22]` | 选择实验项目 |
| `samples` | `[8]` | 每个项目运行编号为 8 的样本 |
| `workers` | `2` | 最多同时运行两个样本 |
| `generation_timeout_seconds` | `3600` | 整个 iEcoreGen JAR 最长运行 60 分钟 |
| `opencode_timeout_seconds` | `1800` | OpenCode 通用超时，模块一编译修复另设 900 秒上限 |
| `test_timeout_seconds` | `1200` | Python 每次调用 javac 最长等待 20 分钟 |

### 3.2 大模型配置参数

`conf.properties` 指定模型、服务地址、认证密钥和单次模型请求的超时时间。

### 3.3 iEcoreGen 内部控制参数

这些参数主要写在 Java/Xtend 源码以及 MWE2 工作流中。

### 3.4 编译修复参数

[compile_fixer.md](../docker/agents/compile_fixer.md) 要求最多修复 3 轮，Python 将整个修复会话限制在 900 秒内。

### 3.5 最终归档产物

样本目录为 `<output_root>/<model_dir>/<Case>/sample<N>/`，其中 `<包名>` 为项目名的小写形式。

```text
sample<N>/
├── <Case>_<N>.ecore    写入操作规约后的模型
├── skeleton/<包名>/    移除 Algorithm 的骨架副本，交给模块二
├── iecoregen/<包名>/   加入辅助类后、编译修复前的源码
├── <包名>/             通过编译的基线业务代码，交给模块三
├── iecoregen.log       规约生成、审查与代码补全日志
├── compile_fix.log     编译检查或修复日志
└── status.json         样本运行状态
```

如果首次编译通过，原始源码和基线源码相同。模块三在副本上修改代码，样本根目录下的基线始终保留。

---

# 模块二 · 基于模型的测试代码生成

## 1. 粗粒度介绍

模块二使用需求和骨架设计测试。业务方法仍是空实现，这一阶段只检查测试能否编译。

```text
原始需求 + UML 类图 + 目标操作清单 + 骨架副本
    ↓
大模型生成 JSON 顺序图
    ↓
工具校验结构 ── 失败 → Agent 修改顺序图后重新校验
    ↓ 通过
转换为 GraphWalker 模型
    ↓
遍历模型，生成测试大纲
    ↓
大模型按大纲编写 JUnit 5 测试
    ↓
依赖骨架编译并修正测试代码
    ↓
输出测试源码 → 模块三
```

## 2. 中粒度介绍

### 2.1 准备测试工作区

[prepare_inputs.py](../automation/prepare_inputs.py) 准备静态输入。[run_sample.py](../docker/run_sample.py) 的 `stage_route_workspace()` 复制骨架、创建输出目录并注册工具。

```text
work_a/
├── requirement.txt                 原始需求，判断预期行为的主要依据
├── class_diagram.puml              从原始 Ecore 提取的类图
├── target_operations.md            待覆盖的目标操作
├── skeleton/                       只读骨架、操作规约、Factory 和辅助类
├── diagrams/                       Agent 写入 JSON 顺序图
├── gw_models/                      工具写入 GraphWalker 模型
├── test_plan/                      工具写入测试大纲
├── test/                           Agent 写入 JUnit 测试
├── .opencode/tools/gw_testplan.js   OpenCode 自定义工具
└── opencode.json                   模型及工具权限配置
```

目标操作清单从原始 Ecore 提取，包含无注解的操作，以及已显式标记 `EECG/generated = true` 的操作。

### 2.2 组织提示词，启动 OpenCode

**整个模块使用一份 [route_a.md](../docker/agents/route_a.md) 和一次 OpenCode 会话。** 会话内可以多次请求模型或调用工具。

Python 的 `render_testgen_prompt()` 读取模板，按配置调整编译修复轮数。模板先说明角色、工作区和访问范围，再按五步安排任务。需求、类图和源码放在工作区，由 Agent 按需读取。

```text
opencode run --model experiment/<model> --dir <work_a> "<渲染后的 route_a.md>"
```

### 2.3 生成 JSON 顺序图

`route_a.md` 第 1、2 步要求 Agent 先读需求、类图、目标操作和骨架规约，再按业务场景建模。

> 识别关键的多步业务场景，每个场景写一份英文 JSON。只描述外部可调用的公开方法，用可观察的结果验证状态变化……

每张图用 `scenario` 标识场景，`actor` 表示外部调用者，`flow` 表示有序行为。可选的 `title` 和 `participants` 补充场景描述与参与类。

| 节点 | 描述 | 转成图模型后的含义 |
| --- | --- | --- |
| `step` | 调用目标、方法、可选的返回值和检查项 | 一条调用边 |
| `expect` | 前一步调用的预期返回值或状态变化 | 一条预期结果边 |
| `alt` | 至少两条条件分支 | 从同一点分叉，分别执行后汇合 |
| `loop` | 循环条件和循环体 | 跳过循环或执行一次 |

提示词要求将依赖前一步结果的操作嵌入对应分支，把相互独立的判断拆成不同场景，同时覆盖正常、异常和边界情况。当前格式不引入 `state`、`guard` 或 `effect`。

### 2.4 校验顺序图，转换模型

`route_a.md` 第 3 步要求 Agent 调用无参数工具 `gw_testplan({})`。

> 如果工具返回 validation_failed，按错误信息修改对应 JSON，再次调用工具……

```text
OpenCode → gw_testplan.js → gw-testplan-standalone.jar
                                ↓
                         读取 diagrams/*.json
                                ↓
                         校验必填字段与节点结构
                            ├── 失败 → 返回错误，交给 Agent 修图
                            └── 通过 → 生成 gw_models/*.gw.json
```

[gw_testplan.js](../docker/gw_testplan.js) 在当前工作区执行以下命令。

```bash
java -Xmx512m -jar /opt/iecoregen/gw-testplan-standalone.jar \
    diagrams test_plan --gw-models-dir gw_models --seed 42
```

[SequenceDiagramJson.java](../gw-demo/src/main/java/edu/ustb/iecoregen/gwdemo/SequenceDiagramJson.java) 校验结构，[GraphWalkerBuilder.java](../gw-demo/src/main/java/edu/ustb/iecoregen/gwdemo/GraphWalkerBuilder.java) 将节点转换为图中的顶点和边。

以取款 100 元为例，下面两条分支分别对应两种初始余额。

```text
起点 → withdraw(100)
          ├── 余额 ≥ 100 → 返回 true，余额减少 100 ─┐
          └── 余额 < 100 → 返回 false，余额不变 ────┤
                                                  ↓
                                            汇合 → 回到起点
```

### 2.5 遍历模型，生成测试大纲

[TestPlanGenerator.java](../gw-demo/src/main/java/edu/ustb/iecoregen/gwdemo/TestPlanGenerator.java) 调用 GraphWalker 遍历图，再把路径整理成测试用例。

```text
QuickRandomPath 探索模型，目标为覆盖全部边
    ↓
AStarPath 返回起点，补完最后一条路径
    ↓
按 e_reset 切分路径 → 根据边 ID 序列去重
    ↓
还原分支条件、方法调用、预期返回值和检查项
    ↓
test_plan.json（供程序读取） + test_plan.md（供人工查看）
```

取款示例会得到余额充足和余额不足两条测试路径。**GraphWalker 决定走哪些路径，顺序图提供预期结果。** 工具保留自然语言条件，不求解条件能否同时成立。覆盖全部模型边也无法证明需求已全部覆盖。

### 2.6 根据大纲生成 JUnit 测试

`route_a.md` 第 4 步要求 Agent 读取测试大纲与骨架，将每条路径落实为测试方法。

> 保留用例编号、初始条件和调用顺序。使用 EMF Factory 创建对象，将返回值和可观察的状态变化写成断言……

例如，余额充足的路径可以设置初始余额 1,000 元，调用 `withdraw(100)`，断言返回 `true`，再检查余额为 900 元。

### 2.7 编译与修正测试代码

`route_a.md` 第 5 步要求 Agent 自行调用 `javac`。本阶段禁止修改骨架或运行 JUnit。

```text
编译 skeleton/ → .build/skeleton/
    ↓
依赖骨架和 /workspace/lib/* 编译 test/
    ├── 通过 → 保留测试源码
    └── 失败 → 修正测试代码并复编
                  └── 最后一轮仍失败 → 按提示词移除无法编译的测试方法
```

## 3. 细粒度介绍

### 3.1 Agent 与工具参数

| 参数 | 当前值 | 作用 |
| --- | --- | --- |
| `opencode_timeout_seconds` | 1,800 秒 | 顺序图生成、工具调用、测试编写和编译共用一次会话预算 |
| `max_test_repair_iterations` | 3 | 写进提示词的测试编译修复上限 |
| 顺序图校验重试次数 | 未单独设置 | 受整个会话时间限制 |
| `-Xmx512m` | 512 MB | 转换工具的 Java 堆上限 |
| `timeout` | 120,000 毫秒 | 单次工具调用最长 120 秒 |
| `maxBuffer` | 4 MB | 工具进程输出缓冲上限 |

### 3.2 路径生成参数

| 设置 | 当前值 | 作用 |
| --- | --- | --- |
| `--seed` | 42 | 每张图开始遍历前重置随机种子，便于复现 |
| `EdgeCoverage(100)` | 100% | 以访问全部模型边为目标 |
| `loop` | 0 次或 1 次 | 只展开跳过和进入两种路径 |
| 路径去重 | 边 ID 序列 | 合并完全相同的遍历路径 |

场景数量由模型根据需求决定，用例数量取决于图结构与遍历结果。

### 3.3 完成状态和归档

Python 根据 OpenCode 是否超时及退出码记录 `testgen_status`，另行统计图、模型、大纲和测试文件。`test_plan_ready` 只检查 `test_plan.json` 是否存在。

编译修正和用例对应关系由提示词约束。Python 在模块三才独立编译，因此模块二会话正常结束也可能存在遗漏或无法编译的用例。

```text
route_a/
├── diagrams/           英文 JSON 顺序图
├── gw_models/          GraphWalker 模型
├── test_plan/          JSON 与 Markdown 测试大纲
├── tests/              模块三结束后保留的测试源码
└── route_a.log         测试生成日志
```

---

# 模块三 · 测试执行与反馈修复

## 1. 粗粒度介绍

模块三首次将生成的测试与真实业务实现放在一起。出现失败时，Agent 根据原始需求判断该改业务代码、测试代码，还是两者都改。

```text
基线业务代码 + JUnit 测试代码
    ↓
先编译业务代码，再依赖业务代码编译测试
    ↓
执行 JUnit，生成首次测试报告
    ├── 无失败或错误 → 归档
    ├── 未取得有效测试结果 → 记录原因并归档
    └── 有失败或错误，且允许修复
             ↓
        Agent 读取需求和失败报告，修改代码
             ↓
        Python 重新编译、执行测试
             ├── 仍需修复且有剩余轮数 → 带最新报告进入下一轮
             └── 停止 → 归档最终源码、测试与报告
```

## 2. 中粒度介绍

### 2.1 准备反馈工作区

[run_sample.py](../docker/run_sample.py) 的 `run_route_feedback()` 创建 `repair_a/`。业务代码从基线复制，测试代码来自模块二。

```text
repair_a/
├── requirement.txt      原始需求，只读
├── class_diagram.puml   类图，只读
├── test_plan/           测试大纲，存在时复制，只读
├── src-gen/             业务代码，可修改
├── test/                测试代码，可修改
├── junit_failures.txt   进入修复前放入的最新失败报告
└── repair_diagnosis.md  Agent 写入的修改说明
```

### 2.2 编译业务代码与测试代码

`execute_junit_suite()` 先检查测试源码是否存在。模块二曾用骨架检查接口兼容性，这次要用真实业务类重新编译。

```text
检查 test/ 下是否有 Java 文件 ── 无 → no_tests
    ↓ 有
编译 src-gen/ → classes/ ── 失败 → code_compile_error
    ↓ 通过
依赖 classes/、JUnit 和其他 JAR 批量编译 test/
    ├── 通过 → 执行 JUnit
    └── 失败 → 先编译测试辅助类，再逐个编译测试文件
                  ├── 留下 class 文件 → 交给 JUnit 扫描
                  └── 没有 class 文件 → test_compile_error
```

例如，10 个测试文件中有 2 个编译失败，其余 8 个仍有机会运行。报告会分别记录源文件编译情况和实际执行的测试用例数。

### 2.3 执行 JUnit，提取失败信息

Python 调用 JUnit Platform Console Standalone 扫描测试类，解析 `TEST-*.xml`，生成两份报告。

| 文件 | 主要内容 | 谁来使用 |
| --- | --- | --- |
| `summary.json` | 编译情况、测试总数、通过、失败、错误和跳过数量 | Python 决定是否修复 |
| `junit_failures.txt` | 失败的类名、方法名、异常类型、错误信息和调用栈摘要 | Agent 定位问题 |

取款用例失败时，报告可能包含以下内容。

```text
AccountTest#testWithdraw
AssertionFailedError
expected: <900> but was: <1000>
at AccountTest.testWithdraw(AccountTest.java:42)
```

单看这条信息，只能知道预期值与实际值不同。还要对照需求、账户初始状态和取款条件，才能判断哪一方有误。

### 2.4 决定是否启动修复

首次测试必须同时满足以下三个条件，Python 才会启动 OpenCode。

- `max_repair_iterations > 0`，允许反馈修复。
- `status = ok`，JUnit 报告中的测试总数大于零。
- `failures + errors > 0`，至少有一个失败或错误。

首次编译未产生可用结果、没有测试或执行超时时，程序记录原因并跳过反馈修复。部分文件编译失败时，是否启动修复取决于已运行用例的结果。

### 2.5 组织提示词，启动修复会话

每轮开始前，Python 将最新报告复制到 `repair_a/junit_failures.txt`，读取 [feedback_repair.md](../docker/agents/feedback_repair.md) 全文并启动新的 OpenCode 会话。

```text
opencode run --model experiment/<model> --dir <repair_a> "<feedback_repair.md 全文>"
```

提示词先交代可用文件和修改范围，再给出任务及本地验证命令。

> 结合原始需求、失败报告和相关代码，自行判断需要修改的内容。简要记录修改，重新编译并运行 JUnit……

每轮提示词保持不变，变化的是工作区中的代码和报告。提示词没有预设错误归属，也没有要求优先修改某一方。

### 2.6 复测与迭代

```text
最新失败报告
    ↓
OpenCode 修改业务代码和／或测试代码
    ↓
Agent 按提示词自行编译和测试
    ↓
会话结束 → Python 独立编译和复测 → eval_after/
    ├── 会话超时或异常退出 → 停止
    ├── 复测有效且无失败、错误 → 停止
    ├── 达到轮数上限 → 停止
    └── 其他情况 → 用最新报告和当前代码开始下一轮
```

进入修复后，即使修改导致编译失败，只要会话正常退出且仍有剩余轮数，下一轮也可读取编译错误。当前脚本保留最后一轮的代码，不自动回滚。

## 3. 细粒度介绍

### 3.1 迭代次数与超时

| 参数 | 当前值 | 作用 |
| --- | --- | --- |
| `max_repair_iterations` | 1 | Python 最多启动 1 轮反馈修复，设为 0 时只做首次测试 |
| `opencode_timeout_seconds` | 1,800 秒 | 每轮修复会话的时间上限 |
| `test_timeout_seconds` | 1,200 秒 | 每次调用 javac 或 JUnit 的时间上限 |
| `MAX_FAILURE_STACK_LINES` | 25 行 | 每个失败用例保留的调用栈长度 |
| `format_compile_failure(max_lines=100)` | 100 行 | 编译失败时提取的日志长度上限 |

按当前配置，Python 最多执行首次测试和一次复测。Agent 在会话内自行运行的测试另计。模块二的 `max_test_repair_iterations` 不影响这里的轮数。

### 3.2 测试执行与统计

JUnit Console 使用 `--scan-classpath` 扫描测试目录，按 `--include-classname` 过滤测试类，用 `--reports-dir` 指定报告目录。Python 根据 XML 中的用例数量计算结果。

```text
通过数 = 总数 − 跳过数 − 失败数 − 错误数
触发修复的数量 = 失败数 + 错误数
```

跳过的用例和未编译通过的测试文件不会计入失败数。因此，判断测试结果时要同时查看 `skipped`、`failed_test_files` 和实际执行数量。

### 3.3 最终归档与独立评测

[run_experiment.py](../automation/run_experiment.py) 将最终文件归档到样本目录。

```text
sample<N>/
├── <包名>/                    模块一保留的基线业务代码
└── route_a/
    ├── <包名>/                最终业务代码
    ├── tests/                 最终测试代码
    ├── eval_before/           首次测试报告
    ├── eval_after/            最后一次复测报告，进入修复后才有
    ├── repair_diagnosis.md    修复说明，Agent 生成时保留
    └── repair_a.log           各轮修复日志
```

多轮修复会覆盖 `eval_after/`。当前只归档一份最终测试源码，若 Agent 修改了测试，首次报告与复测报告对应的测试内容就可能不同。

### 3.4 用 JavaBench 官方测试对比修复效果

主流程到归档结束。反馈修复时，Agent 可以同时修改业务代码和测试代码，因此生成测试的通过率变化可能来自测试本身。要判断业务代码是否改善，使用同一套 JavaBench 官方测试分别评测基线 `final` 和最终版本 `route_a`。具体步骤见 [JavaBench 官方评测说明](../TEST_README.md)。
