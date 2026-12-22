---
name: iecoregen-generate
description: >-
  Run a benchmark's supplied MWE2 workflow with the iEcoreGen standalone JAR.
  Use the benchmark's conf.properties, capture the generator log, and locate
  the generated Java sources for compilation and testing.
---

# Generate Java with iEcoreGen

## Linux sample container

Call the OpenCode tool `iecoregen_generate` with no arguments before reading requirements or editing Java. The tool runs the staged workflow once with the experiment's timeout and writes the complete Java output to `iecoregen.log` as it runs. It returns the generation status, Java exit code, log path and total line count, Java file list, up to 20 matching failure lines, and a 30-line log tail. When Java sources exist, the tool places the supplied helpers alongside them and saves a copy before your changes.

Use the registered tool for generation. If it is unavailable, report the configuration error. Start with the tool summary, `requirement.txt`, and the Java sources under `src-gen/`. For log details, search `iecoregen.log` or read only the relevant line range. If generation failed and left partial Java under `src-gen/`, continue repairing that source. If it left no Java sources, report the failure.

## Windows standalone use

### Locate the benchmark inputs

- Find `iEcoreGen-standalone.jar` and `lib/` in the parent directory of `iecoregen-generate/`. The command below uses Windows PowerShell and Java 21.
- In the benchmark project named in the task, locate the supplied workflow, commonly `src/sample.mwe2`, and the benchmark's `conf.properties`. Use these existing files. If a required input is absent, report its expected path.
- Read `ecoreFile`, `llmConfig`, `rootPath` and `baseName` from the selected workflow. Check that the model, configuration and generated-source paths resolve to the intended benchmark. If `llmConfig = "conf.properties"`, run from the benchmark project directory that contains that file. Keep credentials out of commands and reports.
- Check that the supplied workflow has `scanClasspath = false` for the standalone JAR. Use the `languageModule` chosen by the benchmark owner. If the workflow still refers to an old location or has incompatible settings, identify the mismatch before running.
- A run clears the configured generated-source directory and can write operation annotations back to the input `.ecore`. Preserve edits that need to survive a rerun.

### Run and capture the log

Use the benchmark project directory as the terminal working directory. Replace the placeholders with the absolute distribution-root path and the path to the benchmark's supplied workflow.

```powershell
$distribution = (Resolve-Path -LiteralPath '<distribution-root>').ProviderPath
$jar = (Resolve-Path -LiteralPath (Join-Path $distribution 'iEcoreGen-standalone.jar')).ProviderPath
$workflow = (Resolve-Path -LiteralPath '<path-to-benchmark-sample.mwe2>').ProviderPath
$workflowArg = '/' + ([Uri]::new($workflow)).AbsolutePath.TrimStart('/')
$log = Join-Path (Get-Location).Path ('iecoregen-{0}.log' -f (Get-Date -Format 'yyyyMMdd-HHmmss-fff'))

& java -jar $jar -gen $workflowArg 2>&1 | Tee-Object -FilePath $log
$javaExitCode = $LASTEXITCODE
Write-Output "iEcoreGen exit code: $javaExitCode"
Write-Output "iEcoreGen log: $log"
```

The `-gen` argument starts with `/` before the drive letter because the CLI adds `file://` itself. `Tee-Object` keeps standard output and errors visible to the terminal tool and saves them for later reading. If the tool returns while Java is still running, continue polling the same session until it exits.

### Check the result and hand it off

- Check the reported Java exit code, the log, and the sources created by this run under the configured output directory, typically `src-gen/`. Treat `Failed to execute EMF generator` as a generation failure even if Java returned `0`. Report partial output as incomplete.
- Report the outcome and the log and output paths. If a separate agent takes over, put the log and the generated sources in a workspace that agent can read.
- For compilation and testing, use the target project's build configuration and dependencies. When compiling directly, the separate EMF JARs in the distribution's `lib/` can go on the classpath. Use `org.eclipse.emf.common` and `org.eclipse.emf.ecore` for the generated EMF classes and add `org.eclipse.emf.ecore.xmi` when the project uses XMI.
