# gw-demo — Sequence Diagram JSON to GraphWalker Test Plan

Standalone prototype demonstrating deterministic conversion from LLM-generated **JSON sequence diagrams** into structured **test plans** using **GraphWalker 4.3.3**.

## Pipeline

1. **Input**: English JSON sequence diagram (`step`, `expect`, `alt`, `loop` — no `internal` messages and no `state/guard/effect` in v1).
2. **Model Construction (`GraphWalkerBuilder`)**: Deterministically builds a GraphWalker `Model` with unique vertex/edge IDs, explicit loop skip (0x) and enter (1x) paths, and a terminal `e_reset` edge back to `v_start`.
3. **GraphWalker Execution (`TestPlanGenerator`)**: Runs `QuickRandomPath` with a fixed random seed until 100% edge coverage is reached and the traversal returns cleanly to `v_start`.
4. **Output (`TestPlanWriter`)**: Splits the traversal on `e_reset` into independent test cases, exporting:
   - `output/test_plan.json` (structured test plan for downstream agents/tools)
   - `output/test_plan.md` (human-readable review summary)
   - `output/gw_models/<scenario>.gw.json` (generated GraphWalker graph topology)

## Quick Run

```powershell
mvn -f pom.xml compile exec:java "-Dexec.args=samples output --seed 42"
```
