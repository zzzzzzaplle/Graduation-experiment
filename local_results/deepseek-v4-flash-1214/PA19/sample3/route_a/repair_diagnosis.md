# Repair Diagnosis

1. **DelayBar initial value not settable** — `Pa19Helper.createGame` calls `delayBar.eSet(DELAY_BAR__INITIAL_VALUE, delay)`, but the generated model marked `initialValue` as non-changeable, causing `IllegalArgumentException` during game creation. Made `initialValue` changeable in `DelayBar` (`setInitialValue`, `eSet`, `eUnset`) and updated the Ecore feature metadata in `Pa19Package`.

2. **Unimplemented Map operations** — Implemented the placeholder methods in `Map`:
   - `tryPlacePipe` / `tryPlacePipe1`: bounds check against playable area, fillable/empty validation, pipe placement.
   - `undo`: clears the placed pipe, resets its filled state, removes coordinate from `filledTiles`.
   - `fillTiles`: distance-limited BFS from source with mutual connection checks, fill tracking, and `prevFilledTiles`/`prevFilledDistance` handling.
   - `checkPath`: fill-state-independent BFS from source to sink.
   - `hasLost`: loss only after water has started and the latest flow added no new pipe.

3. **Filled tile list equality** — EMF's `EObjectContainmentEList` uses identity comparison by default, so `filledTiles.contains(coord)` failed despite `Coordinate.equals`. Overrode `useEquals()` to compare coordinates by value.

4. **Pipe ownership during placement** — Because `Pipe` is contained by both the queue and fillable cells in the Ecore model, using `setPipe` while the pipe was still in the queue removed it from the queue automatically, causing `Game.placePipe`'s subsequent `consume()` to discard the next pipe. Placement/undo now update the cell's pipe via `basicSetPipe`, keeping queue consumption explicit in `Game.placePipe`.

5. **Missing source/sink wiring in `createGame`** — `Pa19Helper.createGame` built the map manually without setting `sourceCell`/`sinkCell`. It now delegates to `createMap(rows, cols, cells)`, which identifies and wires the source and sink cells.

All 60 JUnit tests pass after the changes.
