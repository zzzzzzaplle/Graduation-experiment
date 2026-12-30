# Repair Diagnosis

- TerminalRenderingEngineTest#renderWritesBoardUsingAllMapSymbols: CODE_BUG — requirement.txt §5 requires destination Empty cells to render '@'; EMF EObjectResolvingEList uses identity comparison for contains(), so coordinate-based destination matching is needed.
- AbstractSokobanGameTest#processUndoWithUnlimitedQuotaKeepsMinusOne: CODE_BUG — requirement.txt §4 requires undo to revert checkpoint moves; GameStateTransition.getMoves() returned null causing NPE.
- AbstractSokobanGameTest#processUndoWithPositiveQuotaAndNoMovesSucceedsWithoutChanges: CODE_BUG — requirement.txt §4 requires undo with no moves/checkpoints to be a no-op; GameStateTransition.getMoves() returned null causing NPE.
- GameStateTest#undoKeepsPositiveQuotaWhenNoMovesOrCheckpointsExist: CODE_BUG — requirement.txt §4 requires no quota change when nothing to undo; getMoves() null caused NPE.
- AbstractSokobanGameTest#processUndoWithCheckpointDecrementsFiniteQuotaAndRevertsPush: CODE_BUG — requirement.txt §4 requires atomic reversion of push moves in reverse chronological order; getMoves() was null and used unordered HashMap.
- GameStateTest#undoWithEmptyHistoryAndEmptyTransitionChangesNothing: CODE_BUG — requirement.txt §4 requires no-op undo when history and transition are empty; getMoves() null caused NPE.
- GameStateTest#checkpointWithEmptyTransitionChangesNothing: CODE_BUG — requirement.txt §4 says checkpoint on empty transition does nothing; getMoves() null caused NPE.
- GameStateTest#repeatedCheckpointAfterEmptyTransitionDoesNotGrowHistory: CODE_BUG — requirement.txt §4 says checkpoint on empty transition does nothing; getMoves() null caused NPE.
- GameStateTest#undoWithCheckpointRevertsPushAndDecrementsFiniteQuota: CODE_BUG — requirement.txt §4 requires reverse chronological atomic undo of checkpoint moves and finite quota decrement; getMoves() null and unordered map broke this.
- GameStateTest#undoWithUnlimitedQuotaKeepsMinusOne: CODE_BUG — requirement.txt §4 requires undo to revert checkpoint moves while unlimited quota remains -1; getMoves() null caused NPE.
