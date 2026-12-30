# gw-demo 的目录结构

```text
gw-demo/
├── samples/                   输入样例（JSON 格式的时序图）
├── src/                       Java 源代码
├── output/                    生成的图模型和测试计划
├── target/                    Maven 编译和打包的产物
├── pom.xml                    Maven 项目配置
├── README.md                  英文使用说明
├── README-zh.md               中文阅读指南
├── PROMPT_SEQUENCE_JSON.md    生成时序图 JSON 的提示词
└── WEB_TEST_PROMPT_*.md       网页测试实验的提示词
```

第一次看这个项目，先关注 [samples/](samples/)、[src/](src/) 和 [output/](output/) 三个目录。

```text
samples/  输入 JSON 时序图
    ↓
src/      读取并校验 JSON
          ↓
          构建图模型
          ↓
          让 GraphWalker 沿着图中的道路探索
          ↓
          把走过的路径整理成测试用例
    ↓
output/   保存图模型和测试计划
```

可以从[跳过队首管道并补充队列的样例](samples/02_skip_and_queue_refill.json)开始，再对照[生成的测试计划](output/test_plan.md)阅读。

# 理解gw-demo的两个阶段
```text
第一个阶段: 开发和部署工具。

gw-demo/src/
    │
    │ mvn clean package
    ▼
gw-demo/target/gw-testplan-standalone.jar
    │
    │ 复制到项目根目录
    ▼
maven-jars/gw-testplan-standalone.jar
    │
    │ Dockerfile COPY
    ▼
Docker 容器
    ├── gw-testplan-standalone.jar
    └── gw_testplan.js
```
```text
对应代码在 Dockerfile 第22~24行（docker/Dockerfile:22）。

第二个阶段: Agent 实际使用工具。

Agent 生成 JSON 时序图
          ↓
      diagrams/
          ↓
  调用 gw_testplan.js
          ↓
      启动 JAR
          ↓
      Main.java
          ↓
   读取并校验 JSON
          ↓
  GraphWalkerBuilder
        构建图
          ↓
  TestPlanGenerator
        探索图
          ↓
   TestPlanWriter
     写出测试计划
          ↓
    ┌─────┴─────┐
    ▼           ▼
gw_models/   test_plan/
                ├── test_plan.json
                └── test_plan.md
```