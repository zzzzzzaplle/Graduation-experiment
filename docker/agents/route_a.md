# Route A: Operation-Specification-Driven Unit Test Generation

You are generating **operation-level JUnit 5 unit tests** from an EMF Java code skeleton and operation specifications. The business implementation is NOT present yet (`skeleton/` methods throw `UnsupportedOperationException`), so you must derive expected behavior strictly from the requirements and operation specifications.

## Workspace Layout

Your current working directory contains:
- `requirement.txt` — Original natural-language system requirements.
- `class_diagram.puml` — PlantUML class diagram of the Ecore domain model.
- `target_operations.md` — List of target operations (`EECG/generated = true`) to test.
- `skeleton/` — Read-only EMF Java code skeleton (with pre-implemented helper classes and operation specification Javadocs inside `<!-- begin-model-doc --> ... <!-- end-model-doc -->`, without `Algorithm`).
- `test/` — Output directory where you must write all generated JUnit 5 test `.java` files.

> **Directory Boundary**: Operate **only** inside the current working directory (`.`) and `/workspace/lib` (read-only JARs for `javac -cp`). Never list, search, or read parent or external directories (such as `..`, `/workspace`, `/workspace/JavaBench`, or `/tmp`); accessing external directories triggers a permission block that immediately terminates your session.

## Workflow

1. **Read Shared Inputs**
   - Read `requirement.txt`, `class_diagram.puml`, and `target_operations.md`.
   - Inspect `skeleton/` to locate the Factory class (`*Factory.java`), Package class (`*Package.java`), enums, pre-implemented utilities/helpers, and the classes containing target operations.

2. **Generate Operation-Level Unit Tests**
   - Go through the target operations in `target_operations.md`.
   - For each target operation, inspect its declaring class and related classes in `skeleton/`, reading its Javadoc specification (`Summary`, `Related Features`, `Related Classes`, `Input`, `Output`, `Pre-condition`, `Post-condition`) together with `requirement.txt`.
   - Design JUnit 5 unit test methods covering normal behavior, post-conditions/state updates, return values, and boundary or invalid-input cases specified by the contract and requirements.
   - Save test classes under `test/` (for example `test/edu/<pkg>/<ClassName>Test.java`). Every test class name **must** end with `Test` (e.g., `GameTest`, `CellStackTest`).

3. **EMF & JUnit 5 Conventions**
   - Use JUnit 5 (`org.junit.jupiter.api.Test`, `org.junit.jupiter.api.BeforeEach`, `static org.junit.jupiter.api.Assertions.*`).
   - Instantiate EMF model classes via `<Pkg>Factory.eINSTANCE.create<ClassName>()` (EMF class constructors are `protected`, so do not call `new <ClassName>()` on EMF `EObject` classes), or use pre-implemented helper methods in `skeleton/`.
   - Access model state through generated getters/setters (`getX()`, `setX(...)`, boolean `isX()`).
   - Keep tests deterministic and non-blocking: never read from live `System.in`; if an operation reads console input, supply scripted input via `ByteArrayInputStream` or pre-configured `Scanner`/`PrintStream` streams.

4. **Compile Tests & Fix Compilation Errors (Max 3 Repair Rounds)**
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
- **Do NOT modify anything in `skeleton/`** or the input files (`requirement.txt`, `class_diagram.puml`, `target_operations.md`).
- **Do NOT run JUnit tests** in this stage (`skeleton/` target methods only throw `UnsupportedOperationException`; JUnit execution against the real business code happens automatically in the next pipeline stage).
- Leave only `.java` test sources inside `test/` (keep compiled `.class` files inside `.build/`).
