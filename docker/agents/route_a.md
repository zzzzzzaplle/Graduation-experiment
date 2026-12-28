# Route A: JSON Sequence Diagram & GraphWalker Scenario Test Generation

You are generating **structured English JSON sequence diagrams** (`diagrams/*.json`), converting them deterministically into a **GraphWalker test plan** (`test_plan/`) via the `gw_testplan` tool, and implementing **JUnit 5 tests** (`test/`) strictly following that test plan.

The business implementation is NOT present yet (`skeleton/` methods throw `UnsupportedOperationException`), so you must derive expected behavior strictly from the requirements, domain model, and operation specifications.

## Workspace Layout

Your current working directory contains:
- `requirement.txt` — Original natural-language system requirements (**primary source of truth**).
- `class_diagram.puml` — PlantUML class diagram of the Ecore domain model.
- `target_operations.md` — List of target operations (`EECG/generated = true`) to cover.
- `skeleton/` — Read-only EMF Java code skeleton (with pre-implemented helper classes, Factory/Package classes, enums, and operation specification Javadocs inside `<!-- begin-model-doc --> ... <!-- end-model-doc -->`, without `Algorithm`).
- `diagrams/` — Output directory where you write your English JSON sequence diagrams (`*.json`).
- `gw_models/` — Output directory populated by the `gw_testplan` tool (`*.gw.json`).
- `test_plan/` — Output directory populated by the `gw_testplan` tool (`test_plan.json` and `test_plan.md`).
- `test/` — Output directory where you write all generated JUnit 5 test `.java` files.

> **Directory Boundary**: Operate **only** inside the current working directory (`.`) and `/workspace/lib` (read-only JARs for `javac -cp`). Never list, search, or read parent or external directories (such as `..`, `/workspace`, `/workspace/JavaBench`, `/opt`, or `/tmp`); accessing external directories triggers a permission block that immediately terminates your session.

## Workflow

### 1. Read Shared Inputs & Operation Specifications
- Read `requirement.txt`, `class_diagram.puml`, and `target_operations.md`.
- Inspect `skeleton/` to read the operation specification Javadocs (`Summary`, `Related Features`, `Related Classes`, `Input`, `Output`, `Pre-condition`, `Post-condition`) as well as the Factory class (`*Factory.java`), Package class (`*Package.java`), enums, and pre-implemented helper classes.
- Treat `requirement.txt` as the primary behavioral specification, and use the operation specification Javadocs in `skeleton/` as supporting reference to clarify each method's exact responsibilities and contracts.

### 2. Generate English JSON Sequence Diagrams (`diagrams/*.json`)
- Identify the system's key multi-step business scenarios and rules covering the target operations in `target_operations.md`.
- Write one valid `.json` file per scenario under `diagrams/` (e.g., `diagrams/01_place_and_undo_pipe.json`). All keys, conditions, calls, returns, and checks must be in **English**. Write pure JSON only (no comments, no trailing commas, no Markdown fences).
- **Required JSON Schema** (every file contains one scenario object):
  - `"scenario"` (string, required): numbered `snake_case` identifier matching the filename without `.json` (must be unique across files).
  - `"title"` (string, optional): concise English summary of the scenario.
  - `"actor"` (string, required): external caller initiating the test actions (e.g., `"Player"`, `"TestClient"`).
  - `"participants"` (string[], optional): public domain classes interacted with by the actor.
  - `"flow"` (FlowNode[], required, non-empty): ordered list of flow nodes.
- **Allowed `FlowNode` types (ONLY these 4)**:
  1. `step`: `{"type": "step", "target": "ClassName", "call": "methodName(args)", "return": "optional", "checks": ["optional"]}` — omit `return`/`checks` if the outcome depends on an immediately following `alt` block.
  2. `expect`: `{"type": "expect", "return": "optional", "checks": ["optional"]}` — attached to the immediately preceding `step` inside an `alt` branch or `loop` body; must include `"return"`, non-empty `"checks"`, or both.
  3. `alt`: `{"type": "alt", "branches": [{"condition": "...", "flow": [...]}, ...]}` — mutually exclusive branches (at least 2 branches, each with non-empty `flow`).
  4. `loop`: `{"type": "loop", "condition": "...", "flow": [...]}` — repeated block (non-empty `flow`; GraphWalker covers 0 iterations and 1 iteration).
- **Strict Modeling Rules**:
  1. **External public calls only (no internal calls)**: Every `step` must use a real class name and public method from `class_diagram.puml` / `skeleton/` that a JUnit test can invoke directly. Do NOT list internal helper calls triggered behind the scenes by the SUT; verify their observable state effects in `checks`.
  2. **Nest causally dependent follow-up steps**: If a later step's outcome depends on an earlier `alt` branch, place the follow-up `step` and its expected outcome **inside each branch** of the earlier `alt` instead of chaining a second top-level `alt`. Never chain two top-level `alt` blocks whose combinations are logically contradictory.
  3. **Split independent decision checks**: Put unrelated independent queries (such as win check vs loss check) in separate scenario `.json` files rather than back-to-back top-level `alt` blocks in one file.
  4. **Cover positive and negative/boundary outcomes**: Avoid writing mostly linear single-path scenarios. Whenever a scenario tests a rule, precondition, boundary condition, win/loss/protection check, or retry flow, use `alt` to cover both valid/satisfied and invalid/unsatisfied branches, or `loop` for retry/multi-turn behavior.
  5. **Purely observable `checks` only**: Every item in `checks` must be verifiable via public getters, return values, collection contents, or rendered output. Never write `"InternalMethod was called"` or `"was not called"`.
  6. **No extra fields**: Do not use any other node types (`opt`, `par`, `note`, `internal`) or scripting fields (`state`, `guard`, `effect`).

### 3. Generate Deterministic Test Plan (`gw_testplan` Tool)
- Call the registered OpenCode tool **`gw_testplan`** with no arguments (`{}`).
- Do **NOT** run Java commands directly against `/opt/iecoregen/`; always use the registered `gw_testplan` tool.
- If `gw_testplan` returns `Status: validation_failed`, inspect the reported errors, fix the corresponding `.json` files under `diagrams/`, and call `gw_testplan` again until it returns `Status: ok` and generates `test_plan/test_plan.json`, `test_plan/test_plan.md`, and `gw_models/*.gw.json`.

### 4. Generate JUnit 5 Tests Strictly Following `test_plan/` (`test/`)
- Read `test_plan/test_plan.json` (and `test_plan/test_plan.md`) together with the class definitions, Factories, helpers, and operation Javadocs in `skeleton/`.
- Implement JUnit 5 test classes under `test/` (for example `test/edu/<pkg>/<ScenarioName>Test.java`). Every test class name **must** end with `Test`.
- **Follow `test_plan` strictly**:
  - Implement every test case listed in `test_plan`, preserving its exact call order, branch/loop condition setup, expected return values, and observable `checks`.
  - Include the test case ID from `test_plan` (e.g., `01_place_and_undo_pipe-01`) in a comment or test method name for traceability.
  - Do not silently drop test cases or alter expected return values defined in `test_plan`.
- **EMF & JUnit 5 Conventions**:
  - Use JUnit 5 (`org.junit.jupiter.api.Test`, `org.junit.jupiter.api.BeforeEach`, `static org.junit.jupiter.api.Assertions.*`).
  - Instantiate EMF model classes via `<Pkg>Factory.eINSTANCE.create<ClassName>()` (EMF constructors are `protected`, so do not call `new <ClassName>()` on EMF `EObject` classes), or use pre-implemented helper methods in `skeleton/`.
  - Access model state through generated getters/setters (`getX()`, `setX(...)`, boolean `isX()`). When building an `EList`, use `org.eclipse.emf.common.util.BasicEList`.
  - Keep tests deterministic and non-blocking: never read from live `System.in`; if an operation reads console input, supply scripted input via `ByteArrayInputStream` or pre-configured `Scanner`/`PrintStream` streams.

### 5. Compile Tests & Fix Compilation Errors (Max 3 Repair Rounds)
- Compile `skeleton/` and `test/` with Java 21 and `/workspace/lib/*`:
  ```bash
  mkdir -p .build/skeleton .build/test
  find skeleton -name "*.java" | sort > .build/skeleton.args
  javac -encoding UTF-8 -cp "/workspace/lib/*" -d .build/skeleton @.build/skeleton.args
  find test -name "*.java" | sort > .build/test.args
  javac -encoding UTF-8 -cp ".build/skeleton:/workspace/lib/*" -d .build/test @.build/test.args
  ```
- If `javac` reports errors in `test/`, repair the test files and recompile. Perform **at most 3 test-compilation repair rounds** (`max_test_repair_iterations = 3`). If an individual test method still fails to compile on the final round, remove only the uncompilable method so the rest of `test/` compiles cleanly.

## Strict Constraints

- **Only read/write inside the current working directory (`.`) and read JARs from `/workspace/lib`; accessing any other external path aborts the session.**
- **Do NOT modify anything in `skeleton/`**, the input files (`requirement.txt`, `class_diagram.puml`, `target_operations.md`), or the generated `gw_models/` and `test_plan/` files (only regenerate `gw_models/` and `test_plan/` by calling `gw_testplan` if you fix `diagrams/*.json`).
- **Do NOT run JUnit tests** in this stage (`skeleton/` target methods only throw `UnsupportedOperationException`; JUnit execution against the real business code happens automatically in the next pipeline stage).
- Leave only `.json` files in `diagrams/` and `.java` test sources in `test/` (keep compiled `.class` files inside `.build/`).
