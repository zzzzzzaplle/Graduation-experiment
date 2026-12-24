# iEcoreGen + OpenCode 实验流程

这份说明记录一次样本从启动脚本到归档源码的过程。以 `iecoregen-opencode` 模式为主；实验范围和模型由 [experiment.yaml](experiment.yaml) 与 `conf.properties` 决定。

## 1. 启动实验

在本目录运行：

```powershell
python automation/run_experiment.py --config experiment.yaml
```

脚本读取题目、样本编号、模型配置、并行数和超时时间，确认 Docker 镜像存在，然后为每个“题目 × 样本”安排一次独立运行。例如 `PA19 × sample1` 和 `PA19 × sample2` 会进入不同的临时工作区和容器，彼此不共享代码修改。重跑相同样本时，该样本原有的归档目录会先清空。

## 2. 拼装 Workspace

对每个样本，宿主机从 `JavaBench/PAXX/` 复制本次需要的文件，大致形成：

```text
临时工作区/
├─ task.json                 # 题目、模式和时限
└─ PAXX/
   ├─ model/PAXX.ecore      # 从 PAXX_origin.ecore 复制
   ├─ src/sample.mwe2       # 工作流副本
   ├─ src/edu/paxx/*.java   # 题目提供的辅助类
   └─ requirement.txt       # 交给 OpenCode 阅读
```

脚本只修改工作流副本：让它指向本次复制的 Ecore、模型配置和容器内的 EMF JAR，并沿用原工作流指定的 `languageModule`。`conf.properties` 在宿主机先做快照，再以只读方式挂载进容器；原始 benchmark 文件不参与后续改写。

## 3. 启动容器与 OpenCode

宿主机把临时工作区挂载到容器的 `/workspace/JavaBench`，每个样本启动一个容器。容器把生成 Skill 和 `iecoregen_generate.js` 工具放进 `PAXX/.opencode/`，写入模型服务配置，


然后执行
``` text
OpenCode 调用 iecoregen_generate({})
          → JS 执行 python3 run_sample.py --generate
          → Python 调用 iEcoreGen JAR
```
(这么做的原因是因为iecoregen流程太长,如果让opencode直接执行bash会形成 tool calling超时)
(所以是这么绕过的:await 会等 Python 进程退出；Python 又在等 iEcoreGen JAR。整个调用链没经过 OpenCode 的 Bash 命令工具)
等价于下面的命令：
```text
opencode run --model experiment/<model> --dir /workspace/JavaBench/PAXX "<prompt>"
```
`<model>` 来自 `conf.properties`；API 密钥通过环境变量提供给 OpenCode。这里的 `<prompt>` 由 `docker/run_sample.py` 固定组装，不是把整份 `requirement.txt` 塞进命令行。

## 4. Prompt、生成与修复

Prompt 大意是：“先读生成 Skill，调用 `iecoregen_generate` 一次；查看生成摘要和 `src-gen`；再读 `requirement.txt`，检查并修复 Java 源码……”。OpenCode 收到这段文字后自行读取工作区文件。

`iecoregen_generate` 调用容器里的 Python 脚本，由它执行 `java -jar iEcoreGen-standalone.jar -gen <sample.mwe2>`。JAR 生成的 Java 放在 `PAXX/src-gen/`，完整输出写入 `iecoregen.log`。工具把生成状态、错误摘录和源码文件列表返回给 OpenCode；若有源码，还会把题目辅助类放进 `src-gen/`，并在修复前保存一份快照。随后 OpenCode 根据需求修改 `src-gen/` 中的 Java；若生成失败但留下部分代码还可以继续修复

## 5. 归档

容器结束后，宿主机把结果放到 `<output_root>/<model_dir>/PAXX/sampleN/`，评估报告写入 `<output_root>/reports/<model_dir>/`。

在 `experiment.yaml` 中可设置 `model_dir: deepseek-v4-flash-1223`。该值只能是单个目录名，不能使用 `reports`。省略此项时沿用编码后的模型名（例如 `/` 编码为 `%2F`）。API 调用仍使用 `conf.properties` 中的 `model`。

运行、检查和评估同一批样本时请使用相同的配置。重复运行会清空同一目录下对应案例的同编号样本，保留旧结果时请换一个目录名。

| 文件 | 内容 |
| --- | --- |
| `paxx/` | OpenCode 处理后的最终 Java 源码。 |
| `iecoregen/paxx/` | OpenCode 接手前的 Java 快照；只有生成了源码才会出现。 |
| `PAXX_N.ecore` | 这次运行使用的 Ecore |
| `iecoregen.log`、`opencode.log`、`container.log` | 生成、修复和容器运行记录。 |
| `status.json` | 这次样本及两个阶段的完成状态。 |

失败或超时的样本也会归档已有产物；其他样本继续运行。纯 `iecoregen` 模式跳过 OpenCode，直接运行 JAR，最终 Java 同样归档到 `paxx/`。
