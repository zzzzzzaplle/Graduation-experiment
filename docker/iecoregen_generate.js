import { execFile } from "node:child_process";
import { promisify } from "node:util";

const executeFile = promisify(execFile);

export default {
  description: "Run iEcoreGen once for this sample and return a compact generation summary.",
  args: {},
  async execute(_args, context) {
    const { stdout } = await executeFile(
      "python3",
      ["/opt/iecoregen/run_sample.py", "--generate"],
      {
        cwd: context.directory,
        signal: context.abort,
        killSignal: "SIGINT",
      },
    );
    return stdout.trim();
  },
};
