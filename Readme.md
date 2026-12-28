# iEcoreGen 实验运行说明

在 `maven-jars/` 目录下执行以下命令。当前实验使用 `iecoregen-mbtest`，完整流程见 [MBTest 三模块详解](docs/MBTest三模块详解.md)。

## 1. 选择实验模式

在 [experiment.yaml](experiment.yaml) 中设置 `mode`。

| 模式 | 执行内容 |
| --- | --- |
| `iecoregen` | 直接调用 iEcoreGen JAR 生成业务源码 |
| `iecoregen-opencode` | OpenCode 调用 iEcoreGen，再根据需求检查和修正源码 |
| `iecoregen-mbtest` | 并行生成业务代码和基于模型的测试，执行 JUnit，根据失败结果反馈修复 |

## 2. 准备环境

宿主机需要 Python、PyYAML 和 Docker Compose。启动 Docker 后，首次运行时构建镜像。

```powershell
docker compose -f docker/compose.yaml build
```

镜像名为 `iecoregen:experiment`。更新容器内使用的 JAR、依赖、脚本或提示词后，需要重新构建镜像。

在 `conf.properties` 中填写服务地址 `url`、密钥 `apikey`、模型名 `model` 和请求超时秒数 `timeout`。仅修改模型配置或实验参数时，无需重建镜像。

## 3. 配置实验

以下示例为 PA20 和 PA22 各运行一次，样本编号均为 8。

```yaml
benchmarks: [PA20, PA22]
samples: [8]
workers: 2
```

| 配置项 | 作用 |
| --- | --- |
| `workers` | 同时运行的样本数上限，每个样本使用独立工作区和容器 |
| `generation_timeout_seconds` | iEcoreGen 生成时限 |
| `opencode_timeout_seconds` | 单次 OpenCode 会话的通用时限 |
| `test_timeout_seconds` | 单次编译或 JUnit 执行时限 |
| `max_test_repair_iterations` | 测试生成阶段允许的编译修正轮数 |
| `max_repair_iterations` | 测试执行后的反馈修复轮数，设为 0 时只进行首次测试 |

`model_dir` 决定结果目录名，实际调用的模型由 `conf.properties` 中的 `model` 决定。省略 `model_dir` 时，脚本使用编码后的模型名。

## 4. 启动与检查实验

**重跑前注意**，同一结果目录下的同项目、同编号样本会被清空。希望保留旧结果时，先更换 `model_dir`。

```powershell
python automation/run_experiment.py --config experiment.yaml
python automation/check_samples.py --config experiment.yaml
```

第一条命令运行实验，第二条检查样本是否缺失、超时或失败。`completed` 表示流程完成，测试通过情况需查看评测报告。

## 5. 查看结果

每个样本归档到 `<output_root>/<model_dir>/<Case>/sample<N>/`。失败或超时的样本也会保留已经生成的产物。

- [样本归档说明](docs/MBTest归档说明.md) 列出源码、测试大纲、测试代码和报告的位置。
- [JavaBench 官方评测说明](TEST_README.md) 介绍如何用同一套官方测试对比反馈修复前后的代码。
