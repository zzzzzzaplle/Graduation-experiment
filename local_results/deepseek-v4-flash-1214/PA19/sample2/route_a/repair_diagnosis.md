# Repair Diagnosis

## Failures reviewed

1. **`The feature 'initialValue' is not a valid changeable feature`** (11 errors)
   - `Pa19Helper.createGame` initialized the delay bar via
     `delayBar.eSet(DELAY_BAR__INITIAL_VALUE, delay)`, but the generated
     `DelayBar.initialValue` attribute was marked `changeable="false"` in
     `Pa19Package` and had no setter/`eSet` case.
   - Fix: made `DelayBar.initialValue` changeable in `Pa19Package`, added
     `DelayBar.setInitialValue(int)` plus `eSet`/`eUnset` handling, and updated
     `Pa19Helper.createGame` to call `setInitialValue(delay)`. This matches the
     requirement that the delay bar starts at the initial delay and preserves it
     across countdowns.

2. **`filledTiles.contains(new Coordinate(...))` returned `false`** (2 failures)
   - `Map.filledTiles` is an EMF `EObjectContainmentEList`, which uses identity
     comparison (`useEquals()` returns `false`) even though `Coordinate`
     implements value-based `equals`/`hashCode`.
   - Fix: overrode `useEquals()` to return `true` on the `filledTiles`
     containment list so coordinate membership checks are structural.

3. **Sink not marked filled at the boundary fill distance** (revealed after #2)
   - `Map.fillTiles` checked neighboring sink cells only while expanding pipes
     at depth `< distance`, so a sink adjacent to a pipe reached exactly at
     `distance` was never filled. Per the requirements/test plan, `sinkCell` is
     filled when reachable by the current water fill distance.
   - Fix: let the BFS loop process frontier pipes at depth `<= distance`,
     checking sink neighbors at all reachable depths while preventing further
     pipe expansion beyond `distance`.

## Verification

Recompiled `src-gen/` and `test/` via `.build/` and ran the JUnit console
launcher: all 27 tests pass (0 failures, 0 errors). Only `.java` files remain in
`src-gen/` and `test/`.
