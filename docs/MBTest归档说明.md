# MBTest 样本归档说明

适用于 `iecoregen-mbtest`。

## 一、sampleX 的完整目录结构
```text
PA19/sample1/
├── PA19_1.ecore                 原始Ecore模型
├── status.json                  实验状态汇总(Python)
├── container.log                Docker 运行日志(Python+Docker)
├── iecoregen.log                iEcoreGen 运行日志(Python + Java)
├── opencode.log                 OpenCode 日志
├── compile_fix.log              编译修复日志(Python)
│
├── skeleton/                    代码骨架
│   └── pa19/
│
├── iecoregen/                   iEcoreGen 原始结果
│   └── pa19/
│
├── pa19/                        编译修复后的基线代码
│
├── route_a/                     路线 A
│   ├── tests/                   Agent 生成的单元测试
│   ├── eval_before/             反馈修复前的测试报告
│   ├── eval_after/              反馈修复后的测试报告
│   ├── pa19/                    路线 A 最终业务代码
│   ├── repair_diagnosis.md      Agent 生成的错误诊断(提示词要求输出该文件)
│   ├── route_a.log              测试生成日志
│   └── repair_a.log             业务代码修复日志
│
├── route_b/                     路线 B
│   ├── diagrams/                Agent 生成的顺序图
│   ├── tests/                   Agent 生成的场景测试
│   ├── eval_before/             以下用上
│   ├── eval_after/
│   ├── pa19/
│   ├── repair_diagnosis.md
│   ├── route_b.log
│   └── repair_b.log
│
└── evaluation/                  JavaBench 标准测试结果
    ├── final/
    ├── route_a/
    └── route_b/
```

## 二、eval_before 和 eval_after 
核心实现位于：
```text
docker/run_sample.py
三个函数
1.execute_junit_suite 编译代码、执行 JUnit、生成测试报告
2.run_route_feedback 控制反馈修复前后的测试流程
3.run_mbtest 组织整个 MBTest 实验流程
```
比如PA19/sample1
### 第一步 准备代码
Route A 的 Agent 一共生成了 7 个testcode.包含63个测试用例。
route_a/tests/edu/pa19/
├── CellStackTest.java
├── DelayBarTest.java
├── FillableCellTest.java
├── GameTest.java
├── MapTest.java
├── PipeQueueTest.java
└── PipeTest.java

### 第二步 生成 eval_before
然后eval_before = execute_junit_suite(...)
这一步就是拿着iecoregen的裸结果去跑测试 得到一个eval_before/summary.json

### 第三步：Agent 根据失败信息修复
Python 脚本收集失败信息，生成：
eval_before/junit_failures.txt
然后交给负责反馈修复的 Agent。

这个 Agent 的提示词也是你项目中明确编写好的：
docker/agents/feedback_repair.md
Agent 分析失败原因，判断是业务代码错误，还是生成的测试本身存在问题，并尝试修复业务代码。

其分析过程记录在：
repair_diagnosis.md

### 第四步：生成 eval_after
```
route_a/pa19/     
       +
route_a/tests/     
       │
       ▼
    执行 JUnit
       │
       ▼
route_a/eval_after/
实际结果见 eval_after/summary.json
```