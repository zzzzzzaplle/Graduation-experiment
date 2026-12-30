# Repair Diagnosis

## Failure

`Scenario06StopcellSetentityTest` failed on both `setentity` cases:

- `setentity(null)` returned `null` instead of the previously held `Player`.
- `setentity(player)` returned `player` instead of the previous entity `null`.

## Root Cause

In `src-gen/edu/pa21/StopCell.java`, `setPlayer(Player)` called `setEntity(newPlayer)` and returned `newPlayer` rather than the previously stored entity. `StopCell.setentity(Entity)` delegates to `setPlayer`, so both overloads returned the wrong value. It also bypassed `EntityCell.setentity`, which maintains bidirectional ownership.

## Fix

`StopCell.setPlayer(Player)` now delegates to `super.setentity(newPlayer)` (the `EntityCell` implementation that detaches the old entity and attaches ownership to the new one) and returns the previous entity cast to `Player`. Non-`Player` entities still throw `IllegalArgumentException`.

## Verification

Recompiled `src-gen/` and `test/` into `.build/` and re-ran JUnit: all 50 tests pass.
