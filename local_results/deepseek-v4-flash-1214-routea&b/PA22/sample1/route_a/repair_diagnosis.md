# Repair Diagnosis

- edu.pa22.GameStateTest#undo_unlimitedQuotaRemainsUnlimited: CODE_BUG — requirement section 4 requires undo to revert using transition and checkpoint history; an empty current transition has null moves and must be treated as having no moves rather than throwing NPE.
- edu.pa22.GameStateTest#undo_restoresCheckpointStateAndDecrementsFiniteQuota: CODE_BUG — requirement section 4 requires atomic undo of checkpoint state and decrementing finite quota only when a checkpoint is undone; undo must tolerate an empty current transition with null moves.
- edu.pa22.AbstractSokobanGameTest#processAction_undoWithPositiveQuotaDelegatesToStateUndo: CODE_BUG — requirement section 3 requires Undo with nonzero quota to delegate to GameState.undo and succeed; NPE from empty transition moves breaks this delegation.
- edu.pa22.TerminalRenderingEngineTest#render_writesExactGridWithSymbolsDestinationsAndAbsentCells: CODE_BUG — requirement section 5 requires an empty destination cell to render as '@'; rendering must match destinations by Position coordinate equality rather than EMF list object identity.
- edu.pa22.TerminalRenderingEngineTest#render_rendersEmptyDestinationAsAtSignAndEmptyAsDot: CODE_BUG — requirement section 5 requires empty destination cells to render as '@'; coordinate-equal destination positions must be recognized.
- edu.pa22.GameStateTest#undo_withNeitherCheckpointNorMovesChangesNothing: CODE_BUG — requirement section 4 requires undo with neither checkpoint nor accumulated moves to make no changes; empty transition moves must be handled without NPE.
