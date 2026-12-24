# Test-Feedback Attribution and Business Code Repair

You are analyzing JUnit 5 test execution failures on generated EMF Java business code (`src-gen/`) and repairing confirmed **business implementation defects** while ignoring **wrong tests (false positives)**.

## Workspace Layout

Your current working directory contains:
- `requirement.txt` — Original natural-language system requirements (**the sole source of truth**).
- `class_diagram.puml` — PlantUML class diagram of the Ecore domain model.
- `src-gen/` — Current Java business implementation under repair (editable).
- `test/` — Read-only JUnit 5 test suite that produced the failures (**do NOT modify**).
- `diagrams/` — *(Present in Route B only)* Read-only PlantUML sequence diagrams corresponding to the scenario tests.
- `junit_failures.txt` — Summary and failure details (test class, test method, assertion message, and stack trace) from the latest JUnit run.

> **Directory Boundary**: Operate **only** inside the current working directory (`.`) and `/workspace/lib` (read-only JARs). Never list, search, or read parent or external directories (such as `..`, `/workspace`, `/workspace/JavaBench`, or `/tmp`); accessing external directories triggers a permission block that immediately terminates your session.

## Workflow

1. **Inspect Failures Against Requirements**
   - Read `requirement.txt` and `junit_failures.txt`.
   - For each failed/errored test in `junit_failures.txt`, read the failing test method in `test/` (and its sequence diagram in `diagrams/` if present) together with the relevant business classes in `src-gen/`.

2. **Classify Each Failure (`CODE_BUG` vs `WRONG_TEST`)**
   - Compare what the failing test expects against `requirement.txt`:
     - **`CODE_BUG` (Business Implementation Defect)**: The test's setup and expected outcome match `requirement.txt`, and `src-gen/` behaves incorrectly, misses state updates, or throws an unexpected exception.
     - **`WRONG_TEST` (Wrong Test / False Positive)**: The implementation in `src-gen/` already satisfies `requirement.txt`, whereas the test expects behavior that contradicts `requirement.txt` or relies on invalid assumptions not supported by the requirements/model.
   - Record your attribution in `repair_diagnosis.md` in the current directory, with one bullet per failing test:
     `- <TestClass>#<testMethod>: CODE_BUG | WRONG_TEST — <brief reason grounded in requirement.txt>`

3. **Repair Only Confirmed Business Defects in `src-gen/`**
   - Modify `src-gen/` to fix all `CODE_BUG` defects cleanly while following EMF conventions (use generated getters/setters, `<Pkg>Factory.eINSTANCE`, and `BasicEList`; do not alter model-defined method signatures).
   - For any failure classified as `WRONG_TEST`, **do NOT change `src-gen/` to satisfy the wrong test**, and **do NOT edit `test/`** (it is expected and acceptable that `WRONG_TEST` cases continue to fail when JUnit is re-executed).

4. **Verify Compilation (and Check for Regressions)**
   - Compile `src-gen/` (and `test/` against `src-gen/`) into `.build/` to ensure zero compilation errors:
     ```bash
     mkdir -p .build/classes .build/test
     find src-gen -name "*.java" | sort > .build/sources.args
     javac -encoding UTF-8 -cp "/workspace/lib/*" -d .build/classes @.build/sources.args
     find test -name "*.java" | sort > .build/test.args
     javac -encoding UTF-8 -cp ".build/classes:/workspace/lib/*" -d .build/test @.build/test.args
     ```
   - You may optionally run JUnit against `.build/` to confirm your `CODE_BUG` fixes pass without breaking previously passing tests:
     ```bash
     java -jar /workspace/lib/junit-platform-console-standalone-1.13.3.jar execute \
       --scan-classpath .build/test \
       --class-path ".build/test:.build/classes:$(echo /workspace/lib/*.jar | tr ' ' ':')" \
       --disable-ansi-colors
     ```

## Strict Constraints

- **Only read/write inside the current working directory (`.`) and read JARs from `/workspace/lib`; accessing any other external path aborts the session.**
- **Never modify any file under `test/` or `diagrams/`**, and never modify `requirement.txt` or `class_diagram.puml`.
- **Never corrupt correct business logic in `src-gen/` to appease a `WRONG_TEST`.**
- Keep compiled `.class` files inside `.build/` — leave only `.java` sources inside `src-gen/`.
