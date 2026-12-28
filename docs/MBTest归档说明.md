# MBTest 样本归档说明

每个样本保存在 `<output_root>/<model_dir>/<Case>/sample<N>/`。下面以 `PA19/sample1` 为例，生成与评测流程见 [MBTest 三模块详解](./MBTest三模块详解.md)。

```text
PA19/sample1/
├── PA19_1.ecore                 写入操作规约后的 Ecore 模型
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
├── pa19/                        通过编译的基线业务代码
│
├── route_a/                     基于 JSON 顺序图与 GraphWalker 的测试与修复路线
│   ├── diagrams/                Agent 生成的英文 JSON 顺序图（*.json）
│   ├── gw_models/               GraphWalker 原生图模型（*.gw.json）
│   ├── test_plan/               GraphWalker 生成的测试方案
│   │   ├── test_plan.json       结构化测试方案（机器可读）
│   │   └── test_plan.md         测试方案摘要（人工复核与阅读）
│   ├── tests/                   反馈阶段结束后保留的 JUnit 5 测试源码
│   ├── eval_before/             反馈修复前的测试报告
│   ├── eval_after/              最后一次复测报告（进入修复后才有）
│   ├── pa19/                    反馈修复后的最终业务代码
│   ├── repair_diagnosis.md      Agent 的修改说明（若生成）
│   ├── route_a.log              测试生成日志
│   └── repair_a.log             反馈修复日志
│
└── evaluation/                  单独运行 JavaBench 官方评测后生成
    ├── final/                   基线业务代码评测结果
    └── route_a/                 route_a 修复后业务代码评测结果
```
