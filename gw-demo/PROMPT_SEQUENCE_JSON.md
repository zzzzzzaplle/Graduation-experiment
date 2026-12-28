# Prompt Template: Generate Structured JSON Sequence Diagrams

You are generating **structured JSON sequence diagrams** representing key multi-step business scenarios from an EMF domain model and operation specifications. The business implementation is NOT present yet (`skeleton/` methods throw `UnsupportedOperationException`), so you must derive expected behavior strictly from `requirement.txt`, `class_diagram.puml`, `target_operations.md`, and the Javadoc specifications inside `skeleton/`.

A deterministic GraphWalker tool will consume your JSON files directly to generate the test plan. Follow the schema and structural rules strictly.

## Output Location

- Write one `.json` file per scenario under `diagrams/` (e.g., `diagrams/01_place_and_undo_pipe.json`).
- All keys, descriptions, conditions, returns, and checks must be in **English**.
- Output **valid JSON only** (no comments, no trailing commas, no Markdown fences inside `.json` files).

## Required JSON Schema

Top-level object:
- `"scenario"` (string, required): snake_case identifier matching the filename without `.json`.
- `"title"` (string, optional): short English summary of the scenario.
- `"actor"` (string, required): external caller initiating the test actions (e.g., `"Player"`, `"TestClient"`).
- `"participants"` (string[], optional): public domain classes interacted with by the actor.
- `"flow"` (FlowNode[], required, non-empty): ordered list of flow nodes.

Allowed `FlowNode` types (and **ONLY** these 4):
1. **`step`** — an external public method call made by the `actor`:
   ```json
   {
     "type": "step",
     "target": "ClassName",
     "call": "methodName(arg1, arg2)",
     "return": "optional expected return value or description",
     "checks": ["optional observable post-call checks"]
   }
   ```
   - `target` and `call` are required. Omit `return`/`checks` on `step` when the outcome depends on an immediately following `alt` block.
2. **`expect`** — expected outcome attached to the immediately preceding `step` (used inside `alt` branches or `loop` bodies):
   ```json
   {
     "type": "expect",
     "return": "optional expected return value",
     "checks": ["observable state assertions"]
   }
   ```
   - Must contain `"return"`, non-empty `"checks"`, or both.
3. **`alt`** — mutually exclusive outcome branches (at least 2 branches):
   ```json
   {
     "type": "alt",
     "branches": [
       { "condition": "clear English condition", "flow": [ ... ] },
       { "condition": "alternative condition", "flow": [ ... ] }
     ]
   }
   ```
4. **`loop`** — repeated block (the tool covers 0 iterations and 1 iteration):
   ```json
   {
     "type": "loop",
     "condition": "clear English loop condition",
     "flow": [ ... ]
   }
   ```

## Strict Modeling Rules

1. **External public calls only (no internal calls)**:
   - Every `step` must be a public operation from `class_diagram.puml` / `skeleton/` that a JUnit test can invoke directly.
   - Do **NOT** include private/internal helper calls triggered behind the scenes by the SUT; instead verify their observable state effects in `checks`.
2. **Nest causally dependent follow-up steps inside the branch that enables them**:
   - If a later step's outcome depends on an earlier `alt` branch, place the follow-up `step` and its expected outcome **inside each branch** of the earlier `alt` instead of chaining a second top-level `alt` after it.
   - Never chain two top-level `alt` blocks whose combinations could be logically contradictory.
3. **Split independent decision checks into separate scenario files**:
   - Do not combine unrelated independent queries as back-to-back top-level `alt` blocks in one file. Put each independent decision flow in its own `.json` file.
4. **Use `alt` / `loop` to cover both positive and negative/boundary outcomes**:
   - Avoid writing mostly linear single-path scenarios. Whenever a scenario tests a rule, precondition, win/loss/protection check, or retry behavior, use `alt` to explicitly cover both the valid/satisfied branch and the invalid/unsatisfied branch, or `loop` for retry/multi-turn behavior.
5. **Write purely observable `checks` (never assert internal method invocations)**:
   - Every item in `checks` must be verifiable via public getters, return values, collection contents, or rendered output (e.g., `"Game.getNumOfSteps() increments by 1"`, `"Game.getPiece(dest) equals movedPiece"`).
   - Do **NOT** write `"InternalMethod was called"` or `"was not called"`.
6. **Cover `target_operations.md` broadly with consistent domain values**:
   - Across your scenario files, cover the key workflows and target operations in `target_operations.md`.
   - Ensure any concrete coordinates, indices, or counts strictly obey `requirement.txt`.
7. **No extra fields**:
   - Do not invent extra node types (`opt`, `par`, `note`, `internal`) or scripting fields (`state`, `guard`, `effect`).
