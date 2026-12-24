# Repair Diagnosis

- edu.pa19.MapTest#tryPlacePipeFailsOnOutOfBoundsCoordinates: CODE_BUG — tryPlacePipe and tryPlacePipe1 delegate to each other causing unbounded recursion; placement must validate playable bounds, fillable cell, and emptiness per requirement.
- edu.pa19.GameTest#placePipeFailsOnWallAndLeavesStateUnchanged: CODE_BUG — placement recurses infinitely instead of rejecting wall cells and leaving state unchanged.
- edu.pa19.GameTest#undoStepRevertsMostRecentPlacement: CODE_BUG — undoStep clears the cell before reading its pipe, passing null to PipeQueue.undo; requirement says the cleared pipe must be returned to the front of the queue.
- edu.pa19.MapTest#tryPlacePipeFailsOnWallAndTerminationCells: CODE_BUG — tryPlacePipe recursion prevents rejecting non-fillable wall/termination cells.
- edu.pa19.MapTest#undoClearsPipeAtCoordinateOnly: CODE_BUG — tryPlacePipe recursion prevents placement before undo; placing and clearing must work per requirement.
- edu.pa19.GameTest#placePipeFailsOnOccupiedCellAndLeavesStateUnchanged: CODE_BUG — placement recursion prevents detecting occupied cells and preserving the original pipe.
- edu.pa19.GameTest#placePipeFailsOnOutOfBoundsCoordinates: CODE_BUG — placement recursion prevents bounds rejection for out-of-bounds coordinates.
- edu.pa19.MapTest#tryPlacePipeSucceedsOnEmptyFillableCell: CODE_BUG — placement recursion prevents placing a pipe on an empty fillable cell.
- edu.pa19.MapTest#checkPathReturnsFalseForCornerNotOpeningToSource: CODE_BUG — win path must be connected from the source stepping in its pointing direction, so the first pipe must open back toward the source; current check ignores this.
- edu.pa19.MapTest#fillTilesDoesNotFillMismatchedPipe: CODE_BUG — water flow must only fill pipes mutually connected to the source; first pipe vertical does not open toward the right-pointing source.
- edu.pa19.MapTest#fillTilesWithZeroDistanceFillsNoPipe: CODE_BUG — water expands up to the given fill distance, so distance 0 must fill no pipe.
- edu.pa19.GameTest#placePipeFailsOnTerminationCellAndLeavesStateUnchanged: CODE_BUG — placement recursion prevents rejecting termination cells and preserving state.
- edu.pa19.GameTest#placePipeSucceedsOnEmptyFillableCellAndUpdatesState: CODE_BUG — placement recursion prevents placing the pipe, consuming the queue, recording history, and counting a step.
- edu.pa19.MapTest#fillTilesFillsMutuallyConnectedPipesWithinDistance: CODE_BUG — fillTiles(1) must fill only the first pipe next to the source, not the second pipe at distance 2.
- edu.pa19.GameTest#placePipeThenUndoStepRestoresPipeAndCell: CODE_BUG — placement recursion and undo clearing the pipe before restoring it prevent undo from working.
- edu.pa19.MapTest#tryPlacePipeFailsOnOccupiedCellAndLeavesOriginalPipe: CODE_BUG — placement recursion prevents rejecting an occupied cell while keeping the original pipe.
- edu.pa19.GameTest#hasLostDelegatesToMapLossDetectionWithoutModifyingState: CODE_BUG — loss detection requires tracking newly filled tiles and the last fill distance; fillTiles currently records neither, so hasLost never becomes true after flow stalls.
- edu.pa19.MapTest#hasLostBecomesTrueWhenUpdateFillsNoNewPipesAfterFlowStarted: CODE_BUG — after water has started and a flow update fills no new pipes, hasLost must become true; filledTiles/prevFilledTiles/prevFilledDistance are not maintained.
