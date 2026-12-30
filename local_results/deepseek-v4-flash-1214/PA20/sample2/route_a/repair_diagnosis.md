# Repair Diagnosis

## Failure 1: KnightAvailableMovesTest#test_03_knight_available_moves_01
- **Cause:** `Knight.getAvailableMoves` validated candidates against `NilMoveRule`, `OutOfBoundaryRule`, `OccupiedRule`, `FirstNMovesProtectionRule`, `KnightMoveRule`, and `KnightBlockRule`, but omitted `VacantRule`. As a result, a friendly-occupied destination square was not filtered out, producing 8 moves instead of 7.
- **Fix:** Added `VacantRule` creation and validation to `src-gen/edu/pa20/Knight.java`, consistently with `Archer.getAvailableMoves` and the requirement that a move cannot target a friendly piece.

## Failure 2: KnightMoveRuleTest#test_01_knight_move_rule_03
- **Cause:** `KnightMoveRule.validate` checked for a null `move`, source, or destination but did not reject a null `game`, so `validate(null, move)` returned `true` for an L-shaped move.
- **Fix:** Added a `game == null` guard returning `false` in `src-gen/edu/pa20/KnightMoveRule.java`, consistent with the defensive null handling of the other rule classes.

## Verification
Recompiled all sources into `.build/` and ran the full JUnit 5 suite: 56 tests found, 56 successful, 0 failed.
