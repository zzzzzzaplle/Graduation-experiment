# Repair Diagnosis

All 19 JUnit 5 tests now pass. Changes were limited to `src-gen/`:

1. **DelayBar / Pa19Helper initialization crash**
   - `DelayBar.initialValue` is modeled as non-changeable, so `Pa19Helper.createGame` calling `delayBar.eSet(DELAY_BAR__INITIAL_VALUE, delay)` threw `IllegalArgumentException`.
   - Added `DelayBar.setInitialValue(int)` and updated `Pa19Helper.createGame` to call it.

2. **Map.tryPlacePipe infinite recursion**
   - `tryPlacePipe(row, col, pipe)` delegated to `tryPlacePipe1(coord, pipe)`, while `tryPlacePipe1` delegated back to `tryPlacePipe`, causing `StackOverflowError`.
   - Implemented `tryPlacePipe1` to validate bounds, verify the target is a `FillableCell` with no existing pipe, assign the pipe, and return success.

3. **Undo returning null pipe to queue**
   - `Game.undoStep` cleared the board cell (`map.undo`) before reading `cell.getPipe()`, so `pipeQueue.undo(null)` violated the EMF "no null" constraint.
   - Captured the cell's pipe before clearing the board and passed the saved pipe to `pipeQueue.undo`.

4. **filledTiles coordinate membership mismatch**
   - `Map.filledTiles` is an EMF containment `EObjectContainmentEList`, whose default `contains`/`indexOf` use object identity rather than `Coordinate.equals`.
   - Overrode the `filledTiles` list's `useEquals`, `contains`, and `indexOf` to use value equality so coordinates added by `fillTiles` match the equal cells' coordinates as required by the tests.
