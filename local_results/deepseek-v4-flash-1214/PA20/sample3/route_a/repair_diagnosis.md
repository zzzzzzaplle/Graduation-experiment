# Repair Diagnosis

- edu.pa20.ArcherTest#archerCanCaptureEnemyWithExactlyOneScreen: CODE_BUG — requirement allows Archer to capture an enemy with exactly one screen after protection; VacantRule incorrectly required an empty destination, rejecting all captures.
- edu.pa20.KnightTest#enemyDestinationIsAllowedWhenProtectionOver: CODE_BUG — requirement allows moving onto an enemy piece when protection is over; same VacantRule destination-empty check rejected captures.
- edu.pa20.JesonMorTest#startRunsMoveAndReturnsWinner: CODE_BUG — requirement does not forbid placing a piece on the central square during configuration; addInitialPiece's unsupported prohibition threw InvalidConfigurationError, and removing it allows the intended central-exit knight scenario.
