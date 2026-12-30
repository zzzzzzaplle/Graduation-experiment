# Repair Diagnosis

## Changes

1. **Destination rendering (`src-gen/edu/pa22/TerminalRenderingEngine.java`)**
   - EMF's `EList<Position>.contains(...)` compared positions by identity, so unoccupied destinations rendered as `.` instead of `@`. Replaced with coordinate-wise comparison against `state.getDestinations()`.
   - Fixes `RenderBoardTest` destination failures and the `@` symbols in `TerminalGameRunTest` output.

2. **InvalidInput reason (`src-gen/edu/pa22/AbstractSokobanGame.java`)**
   - When an `InvalidInput` action carries an empty/null message, `Failed.reason` was empty. Added fallback to `StringResources.INVALID_INPUT_MESSAGE`.
   - Fixes `ProcessActionInvalidInputTest`.

3. **Undo initialization / atomic reversal (`src-gen/edu/pa22/GameStateTransition.java`, `src-gen/edu/pa22/GameState.java`)**
   - `GameStateTransition` now initializes its `moves` map in the constructor, eliminating the `NullPointerException` on fresh transitions.
   - Reworked `GameState.undo()` to revert the current transition and then the latest checkpoint one at a time, capturing all moved entities, vacating their final positions, and restoring them to their original positions. This avoids incorrect merging of chained reverse moves via `add()`.
   - Fixes `GameStateUndoTest` and `ProcessActionUndoTest`.

4. **Push/Undo test case (`test/edu/pa22/TerminalGameRunTest.java`)**
   - `test24_terminal_game_run_05_pushUndoThenExit` reused `WIN_MAP`, whose push immediately wins the game, so per the requirements the loop stops before Undo/Exit can be processed. Changed it to use a non-winning map with a push, undo, and exit, updating the expected board strings accordingly.
   - This keeps behavior consistent with the requirement that the game stops on win (as verified by `test24_terminal_game_run_02_winOnPush`).

## Verification

Compiled `src-gen/` and `test/` into `.build/` and ran the full JUnit suite: **68 tests found, 68 successful, 0 failed**.
