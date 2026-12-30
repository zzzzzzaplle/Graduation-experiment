import { execFile } from "node:child_process";
import { promisify } from "node:util";
// 几行代码赋予 JS 启动外部程序的能力
const executeFile = promisify(execFile);

export default { //这这就是提供给 Agent 的工具接口
  description:
    "Validate all JSON sequence diagrams under diagrams/ and deterministically generate GraphWalker models (gw_models/) and test plans (test_plan/test_plan.json and test_plan/test_plan.md).",
  args: {},
  async execute(_args, context) {//context就包含了Agent运行时的所有信息
    try {
      const { stdout } = await executeFile(
        "java",
        [
          "-Xmx512m",
          "-jar",
          "/opt/iecoregen/gw-testplan-standalone.jar",
          "diagrams",
          "test_plan",
          "--gw-models-dir",
          "gw_models",
          "--seed",
          "42",
        ],
        {
          cwd: context.directory,
          signal: context.abort,
          killSignal: "SIGINT",
          timeout: 120000,
          maxBuffer: 4 * 1024 * 1024,
        },
      );
      return stdout.trim();
    } catch (error) {
      if (context.abort?.aborted) {
        throw error;
      }
      const output = [error.stdout, error.stderr].filter(Boolean).join("\n").trim();
      return output || `Status: error\nMessage: ${error.message}`;
    }
  },
};
