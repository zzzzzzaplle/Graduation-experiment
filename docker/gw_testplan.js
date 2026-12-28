import { execFile } from "node:child_process";
import { promisify } from "node:util";

const executeFile = promisify(execFile);

export default {
  description:
    "Validate all JSON sequence diagrams under diagrams/ and deterministically generate GraphWalker models (gw_models/) and test plans (test_plan/test_plan.json and test_plan/test_plan.md).",
  args: {},
  async execute(_args, context) {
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
