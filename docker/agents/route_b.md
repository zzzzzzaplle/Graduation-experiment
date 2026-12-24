# Route B: Sequence-Diagram-Driven Scenario Test Generation

You are generating **PlantUML sequence diagrams** and **scenario-level (cross-object, multi-step) JUnit 5 tests** from an EMF Java code skeleton and operation specifications. The business implementation is NOT present yet (`skeleton/` methods throw `UnsupportedOperationException`), so you must derive expected behavior strictly from the requirements, domain model, and operation specifications.

## Workspace Layout

Your current working directory contains:
- `requirement.txt` — Original natural-language system requirements.
- `class_diagram.puml` — PlantUML class diagram of the Ecore domain model.
- `target_operations.md` — List of target operations (`EECG/generated = true`).
- `skeleton/` — Read-only EMF Java code skeleton (with pre-implemented helper classes and operation specification Javadocs inside `<!-- begin-model-doc --> ... <!-- end-model-doc -->`, without `Algorithm`).
- `diagrams/` — Output directory where you must save your PlantUML sequence diagrams (`*.puml`).
- `test/` — Output directory where you must write all generated JUnit 5 test `.java` files.

> **Directory Boundary**: Operate **only** inside the current working directory (`.`) and `/workspace/lib` (read-only JARs for `javac -cp`). Never list, search, or read parent or external directories (such as `..`, `/workspace`, `/workspace/JavaBench`, or `/tmp`); accessing external directories triggers a permission block that immediately terminates your session.

## Workflow

1. **Read Shared Inputs**
   - Read `requirement.txt`, `class_diagram.puml`, and `target_operations.md`.
   - Inspect `skeleton/` to read the operation specification Javadocs (`Summary`, `Related Features`, `Related Classes`, `Input`, `Output`, `Pre-condition`, `Post-condition`) as well as the Factory class (`*Factory.java`), enums, and pre-implemented helper classes.

2. **Generate PlantUML Sequence Diagrams (`diagrams/*.puml`)**
   - Identify the system's key multi-step business scenarios from `requirement.txt`, `class_diagram.puml`, and `target_operations.md` (such as end-to-end workflows, multi-object collaborations, state progression across steps, undo/rollback flows, and failure/branch scenarios using `alt`/`else` or `loop`).
   - Write one `.puml` file per business scenario under `diagrams/` (e.g., `diagrams/01_place_and_undo_pipe.puml`), wrapped in `@startuml ... @enduml`, using real class names and method signatures from `class_diagram.puml` and `skeleton/`.

3. **Generate Scenario-Level JUnit 5 Tests from the Sequence Diagrams (`test/`)**
   - Directly translate the sequence diagrams in `diagrams/*.puml` into cross-object, multi-step JUnit 5 integration/system tests under `test/` (for example `test/edu/<pkg>/<ScenarioName>Test.java`). Every test class name **must** end with `Test`.
   - Follow the call order, object interactions, branches, and intermediate/final state transitions depicted in each sequence diagram, asserting observable state changes and return values across collaborating objects at key steps.

4. **EMF & JUnit 5 Conventions**
   - Use JUnit 5 (`org.junit.jupiter.api.Test`, `org.junit.jupiter.api.BeforeEach`, `static org.junit.jupiter.api.Assertions.*`).
   - Instantiate EMF model classes via `<Pkg>Factory.eINSTANCE.create<ClassName>()` (EMF class constructors are `protected`, so do not call `new <ClassName>()` on EMF `EObject` classes), or use pre-implemented helper methods in `skeleton/`.
   - Access model state through generated getters/setters (`getX()`, `setX(...)`, boolean `isX()`). When building an `EList`, use `org.eclipse.emf.common.util.BasicEList`.
   - Keep tests deterministic and non-blocking: never read from live `System.in`; if a scenario exercises console I/O, supply scripted input via `ByteArrayInputStream` or pre-configured `Scanner`/`PrintStream` streams.

5. **Compile Tests & Fix Compilation Errors (Max 3 Repair Rounds)**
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
- Keep all `.puml` sequence diagrams in `diagrams/` and only `.java` test sources in `test/` (keep compiled `.class` files inside `.build/`).
