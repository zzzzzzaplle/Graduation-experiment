# MBTest 样本归档说明

适用于升级后的 `iecoregen-mbtest`（单路线 `route_a`，完整实验流程见 [创新点2-引入顺序图的探索.md](./创新点2-引入顺序图的探索.md)）。

## 一、sampleX 的完整目录结构

```text
PA19/sample1/
├── PA19_1.ecore                 原始 Ecore 模型
├── status.json                  实验状态汇总（Python）
├── container.log                Docker 运行日志（Python + Docker）
├── iecoregen.log                iEcoreGen 运行日志（Python + Java）
├── compile_fix.log              原始业务代码编译修复日志（Python）
│
├── skeleton/                    代码骨架（已剥离 Algorithm）
│   └── pa19/
│
├── iecoregen/                   iEcoreGen 原始结果
│   └── pa19/
│
├── pa19/                        编译修复后的基线业务代码
│
├── route_a/                     基于 JSON 顺序图与 GraphWalker 的测试与修复路线
│   ├── diagrams/                Agent 生成的英文 JSON 顺序图（*.json）
│   ├── gw_models/               GraphWalker 原生图模型（*.gw.json）
│   ├── test_plan/               GraphWalker 生成的测试方案
│   │   ├── test_plan.json       结构化测试方案（机器可读）
│   │   └── test_plan.md         测试方案摘要（人工复核与阅读）
│   ├── tests/                   JUnit 5 测试代码（反馈修复时直接在此目录修改）
│   ├── eval_before/             反馈修复前的测试报告
│   ├── eval_after/              反馈修复后的测试报告(如果有)
│   ├── pa19/                    反馈修复后的最终业务代码
│   ├── repair_diagnosis.md      Agent 生成的失败归因与修改说明
│   ├── route_a.log              测试生成日志
│   └── repair_a.log             反馈修复日志
│
└── evaluation/                  JavaBench 标准测试结果
    ├── final/                   基线业务代码评测结果
    └── route_a/                 route_a 修复后业务代码评测结果
```

## 二、eval_before 和 eval_after

核心实现位于 `docker/run_sample.py` 的三个函数：
1. `execute_junit_suite`：编译代码、执行 JUnit、生成测试报告
2. `run_route_feedback`：控制反馈修复前后的测试流程
3. `run_mbtest`：组织整个 MBTest 实验流程

以 `PA19/sample1` 为例：

### 第一步：生成测试（`tests/`）

`route_a` 的测试生成 Agent 读取需求、类图、目标操作清单和 `skeleton/` 中的操作规约：
1. 先在 `diagrams/` 下生成英文 JSON 顺序图（`*.json`）；
2. 调用 OpenCode Custom Tool 运行 GraphWalker，产出 `gw_models/*.gw.json` 和 `test_plan/`（`test_plan.json`、`test_plan.md`）；
3. 严格按 `test_plan` 并结合 `skeleton/` 生成 JUnit 5 测试，编译通过后归档到 `route_a/tests/`。

### 第二步：生成 `eval_before`

用 `execute_junit_suite` 拿着编译修复后的基线业务代码和生成的测试跑一轮 JUnit：

```text
pa19/                    (基线业务代码)
       +
route_a/tests/           (生成测试)
       │
       ▼
    执行 JUnit
       │
       ▼
route_a/eval_before/     (summary.json / junit_failures.txt)
```

### 第三步：Agent 根据失败信息修复

Python 脚本收集失败信息，生成 `eval_before/junit_failures.txt`，连同 `requirement.txt`、`class_diagram.puml`、`test_plan/` 一起交给负责修复的 Agent（提示词见 `docker/agents/feedback_repair.md`）。

这一阶段同时开放 `src-gen/`（业务代码）和 `test/`（测试代码）的写权限，不强制规定改哪边，交给 Agent 根据测试报告和需求自行处理。

修改后的测试直接更新到 `route_a/tests/`，修改后的业务代码归档到 `route_a/pa19/`，修改说明记录在 `repair_diagnosis.md`。

### 第四步：生成 `eval_after`

```text
route_a/pa19/            (修复后业务代码)
       +
route_a/tests/           (修复后测试)
       │
       ▼
    执行 JUnit
       │
       ▼
route_a/eval_after/      (结果见 eval_after/summary.json)
```

最后再由 `automation/evaluate.py` 用 JavaBench 标准测试集评测 `pa19/`（写入 `evaluation/final/`）和 `route_a/pa19/`（写入 `evaluation/route_a/`）。
