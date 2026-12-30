# Repair Diagnosis

1. **GameState null handling and undo correctness (`src-gen/edu/pa22/GameState.java`)**
   - `move()` now creates `currentTransition` lazily when it is null, fixing the NPE when moving without an explicitly initialized transition.
   - `checkpoint()` and `undo()` now treat a null/empty `moves` map as an empty transition instead of throwing NPE.
   - Extracted `revert()` and made undo null-safe; transitions are reverted in reverse insertion order.

2. **Transition move recording (`src-gen/edu/pa22/GameStateTransition.java`)**
   - `add()` now records each move with a `LinkedHashMap` using `put(from, to)` instead of collapsing chains, preserving chronological order needed for reliable undo.

3. **User-facing messages (`src-gen/edu/pa22/AbstractSokobanGame.java`)**
   - Replaced hard-coded failure strings with `StringResources.UNDO_QUOTA_RUN_OUT` and `StringResources.PLAYER_NOT_FOUND` as required.

4. **Destination rendering (`src-gen/edu/pa22/TerminalRenderingEngine.java`)**
   - Render destination check now compares `Position` coordinates by value rather than relying on EMF reference-list identity containment, so `@` is rendered correctly.

5. **Incorrect test assertion (`test/edu/pa22/MultiTurnTerminalLoopTest.java`)**
   - After the first `a` command the player actually moves left, changing the board; the test previously counted the unchanged board text. Updated it to count rendered boards by top/bottom wall lines and assert the expected moved board.
