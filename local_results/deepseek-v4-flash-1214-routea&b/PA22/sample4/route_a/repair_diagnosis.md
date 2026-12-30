# Repair Diagnosis

- edu.pa22.AbstractSokobanGameTest#processActionUndoKeepsUnlimitedQuotaUnchanged: CODE_BUG — requirement §4 requires undo to leave unlimited quota (-1) unchanged and treat empty transitions as no-op; GameState.undo dereferenced null moves map and threw NPE.
- edu.pa22.TerminalRenderingEngineTest#renderWritesFixedSizeBoardWithEntitySymbols: CODE_BUG — requirement §5 requires destinations to render as '@'; render failed to detect destination positions (contains on EMF list did not match equal positions).
- edu.pa22.GameStateTest#undoLeavesUnlimitedQuotaUnchanged: CODE_BUG — requirement §4 requires undo with empty current transition and checkpoint history to revert checkpoint and keep -1 quota; null moves map caused NPE.
- edu.pa22.GameStateTest#undoWithNoTransitionsChangesNothing: CODE_BUG — requirement §4 requires undo with no transitions to be a no-op; null moves map caused NPE.
- edu.pa22.AbstractSokobanGameTest#processActionUndoSucceedsAndDecrementsQuotaWhenCheckpointExists: CODE_BUG — requirement §4 requires undo to revert latest checkpoint and decrement finite quota; null moves map caused NPE.
- edu.pa22.GameStateTest#undoPopsOnlyMostRecentCheckpointAndKeepsEarlierOnes: CODE_BUG — requirement §4 requires undo to pop only latest checkpoint and keep earlier ones; null moves map caused NPE.
- edu.pa22.GameStateTest#checkpointWithEmptyTransitionChangesNothing: CODE_BUG — requirement §4 requires checkpoint with empty transition to do nothing; null moves map caused NPE.
- edu.pa22.GameStateTest#repeatedCheckpointDoesNotPushEmptyTransition: CODE_BUG — requirement §4 requires checkpoint with empty transition not to push; null moves map caused NPE.
- edu.pa22.TerminalRenderingEngineTest#renderDisplaysDestinationsAsAtSign: CODE_BUG — requirement §5 requires destinations to render as '@'; destination detection failed so '.' was rendered.
- edu.pa22.GameStateTest#undoReversesLatestCheckpointAndDecrementsFiniteQuota: CODE_BUG — requirement §4 requires undo to reverse latest checkpoint and decrement finite quota; null moves map caused NPE.
