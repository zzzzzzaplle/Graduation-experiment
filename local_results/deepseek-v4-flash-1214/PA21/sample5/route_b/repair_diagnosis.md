# Repair Diagnosis

- SerializerPlayUndoTest#loadConfigurePlayUndoAndSaveRoundTrip: WRONG_TEST — After undoing the Alive move, requirement.txt §4 requires all collected Gems to be restored to their positions (1,2) and (1,3), and the test itself asserts a Gem at (1,3) at line 66, yet line 69 asserts that (1,3) is empty. The two assertions are mutually contradictory; src-gen correctly restores the Gem at (1,3).
- AliveSlideAndUndoTest#aliveSlideCollectsGemsThenUndoRestoresBoardAndScore: WRONG_TEST — After undo, requirement.txt §4 requires restoring the collected Gem at (1,3), and the test itself asserts a Gem there at line 77, yet line 73 asserts that (1,3).getEntity() is null. The assertions contradict each other; src-gen correctly restores the Gem at (1,3).
