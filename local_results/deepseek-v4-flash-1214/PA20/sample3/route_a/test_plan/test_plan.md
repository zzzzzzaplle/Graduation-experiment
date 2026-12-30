# GraphWalker Test Plan

- Engine: `GraphWalker 4.3.3`
- Generator: `quick_random(edge_coverage(100)) + a_star(reached_vertex(v_start))`
- Seed: `42`

## Summary

| Scenario | Vertices | Edges | Edge Coverage | Test Cases | Time (ms) |
| --- | ---: | ---: | ---: | ---: | ---: |
| `01_piece_labels` | 4 | 4 | 100% (4/4) | 1 | 816 |
| `02_knight_available_moves` | 10 | 12 | 100% (12/12) | 3 | 33 |
| `03_archer_available_moves` | 10 | 12 | 100% (12/12) | 3 | 27 |
| `04_nil_move_rule` | 10 | 12 | 100% (12/12) | 3 | 18 |
| `05_occupied_rule` | 8 | 9 | 100% (9/9) | 2 | 25 |
| `06_out_of_boundary_rule` | 10 | 12 | 100% (12/12) | 3 | 23 |
| `07_vacant_rule` | 12 | 15 | 100% (15/15) | 4 | 23 |
| `08_knight_move_rule` | 8 | 9 | 100% (9/9) | 2 | 18 |
| `09_knight_block_rule` | 10 | 12 | 100% (12/12) | 3 | 16 |
| `10_protection_rule` | 10 | 12 | 100% (12/12) | 3 | 29 |
| `11_archer_move_rule` | 16 | 21 | 100% (21/21) | 6 | 33 |
| `12_move_piece` | 8 | 9 | 100% (9/9) | 2 | 20 |
| `13_update_score` | 10 | 12 | 100% (12/12) | 3 | 34 |
| `14_get_winner` | 12 | 15 | 100% (15/15) | 4 | 35 |
| `15_get_available_moves_player` | 8 | 9 | 100% (9/9) | 2 | 24 |
| `16_random_player_next_move` | 8 | 9 | 100% (9/9) | 2 | 17 |
| `17_console_player_next_move` | 8 | 9 | 100% (9/9) | 2 | 20 |
| `18_jeson_mor_start` | 10 | 12 | 100% (12/12) | 3 | 11 |
| **Total** | | | | **51** | |

## 01_piece_labels — Knight and Archer expose their display labels

- Actor: `TestClient`
- Participants: `Knight`, `Archer`

### `01_piece_labels-01`

**Test Steps:**
1. `Knight.getLabel()` -> expect return `'K'`
   - check: returned label is 'K'
2. `Archer.getLabel()` -> expect return `'A'`
   - check: returned label is 'A'

## 02_knight_available_moves — Knight legal move generation under global rules and blocking

- Actor: `TestClient`
- Participants: `Knight`, `JesonMor`, `Move`, `Place`

### `02_knight_available_moves-01`

**Branch / Loop Choices:**
- `alt`: source does not contain this knight or source is outside the board

**Test Steps:**
1. `Knight.getAvailableMoves(game, source)` -> expect return `empty EList<Move>`
   - check: returned list is empty

### `02_knight_available_moves-02`

**Branch / Loop Choices:**
- `alt`: board at source contains this knight and unblocked L-shaped destinations exist

**Test Steps:**
1. `Knight.getAvailableMoves(game, source)` -> expect return `non-empty EList<Move>`
   - check: every returned move has source equal to the given source
   - check: every returned destination is an L-shaped displacement from source
   - check: no returned move is blocked by a piece on its leg square
   - check: no returned destination holds a friendly piece

### `02_knight_available_moves-03`

**Branch / Loop Choices:**
- `alt`: all four orthogonal leg squares around the knight are occupied so no L move is legal

**Test Steps:**
1. `Knight.getAvailableMoves(game, source)` -> expect return `empty EList<Move>`
   - check: returned list is empty

## 03_archer_available_moves — Archer legal move generation with clear paths and single-screen captures

- Actor: `TestClient`
- Participants: `Archer`, `JesonMor`, `Move`, `Place`

### `03_archer_available_moves-01`

**Branch / Loop Choices:**
- `alt`: source does not contain this archer or source is outside the board

**Test Steps:**
1. `Archer.getAvailableMoves(game, source)` -> expect return `empty EList<Move>`
   - check: returned list is empty

### `03_archer_available_moves-02`

**Branch / Loop Choices:**
- `alt`: source contains this archer and legal orthogonal destinations exist

**Test Steps:**
1. `Archer.getAvailableMoves(game, source)` -> expect return `non-empty EList<Move>`
   - check: every returned move has source equal to the given source
   - check: every returned move is orthogonal from source with positive distance
   - check: every returned move either targets an empty square with a clear path or targets an occupied square with exactly one intervening screen
   - check: no returned destination holds a friendly piece

### `03_archer_available_moves-03`

**Branch / Loop Choices:**
- `alt`: archer is enclosed by adjacent pieces so no legal orthogonal move or capture exists

**Test Steps:**
1. `Archer.getAvailableMoves(game, source)` -> expect return `empty EList<Move>`
   - check: returned list is empty

## 04_nil_move_rule — NilMoveRule rejects null or zero-distance moves

- Actor: `TestClient`
- Participants: `NilMoveRule`, `Move`, `Place`

### `04_nil_move_rule-01`

**Branch / Loop Choices:**
- `alt`: move source and destination refer to the same square

**Test Steps:**
1. `NilMoveRule.validate(game, move)` -> expect return `false`
   - check: returned boolean is false

### `04_nil_move_rule-02`

**Branch / Loop Choices:**
- `alt`: move has distinct non-null source and destination squares

**Test Steps:**
1. `NilMoveRule.validate(game, move)` -> expect return `true`
   - check: returned boolean is true

### `04_nil_move_rule-03`

**Branch / Loop Choices:**
- `alt`: move source or destination is null

**Test Steps:**
1. `NilMoveRule.validate(game, move)` -> expect return `false`
   - check: returned boolean is false

## 05_occupied_rule — OccupiedRule requires the source square to contain a piece

- Actor: `TestClient`
- Participants: `OccupiedRule`, `JesonMor`, `Move`, `Place`

### `05_occupied_rule-01`

**Branch / Loop Choices:**
- `alt`: source square contains a piece

**Test Steps:**
1. `OccupiedRule.validate(game, move)` -> expect return `true`
   - check: returned boolean is true

### `05_occupied_rule-02`

**Branch / Loop Choices:**
- `alt`: source square is empty

**Test Steps:**
1. `OccupiedRule.validate(game, move)` -> expect return `false`
   - check: returned boolean is false

## 06_out_of_boundary_rule — OutOfBoundaryRule validates both squares lie within the board

- Actor: `TestClient`
- Participants: `OutOfBoundaryRule`, `JesonMor`, `Move`, `Place`

### `06_out_of_boundary_rule-01`

**Branch / Loop Choices:**
- `alt`: destination coordinate is negative or greater than or equal to size

**Test Steps:**
1. `OutOfBoundaryRule.validate(game, move)` -> expect return `false`
   - check: returned boolean is false

### `06_out_of_boundary_rule-02`

**Branch / Loop Choices:**
- `alt`: both source and destination coordinates are within [0, size-1]

**Test Steps:**
1. `OutOfBoundaryRule.validate(game, move)` -> expect return `true`
   - check: returned boolean is true

### `06_out_of_boundary_rule-03`

**Branch / Loop Choices:**
- `alt`: source coordinate is negative or greater than or equal to size

**Test Steps:**
1. `OutOfBoundaryRule.validate(game, move)` -> expect return `false`
   - check: returned boolean is false

## 07_vacant_rule — VacantRule checks source occupancy and ownership of destination

- Actor: `TestClient`
- Participants: `VacantRule`, `JesonMor`, `Move`, `Place`

### `07_vacant_rule-01`

**Branch / Loop Choices:**
- `alt`: source square is empty

**Test Steps:**
1. `VacantRule.validate(game, move)` -> expect return `false`
   - check: returned boolean is false

### `07_vacant_rule-02`

**Branch / Loop Choices:**
- `alt`: source contains a piece and destination holds a friendly piece

**Test Steps:**
1. `VacantRule.validate(game, move)` -> expect return `false`
   - check: returned boolean is false

### `07_vacant_rule-03`

**Branch / Loop Choices:**
- `alt`: source contains a piece and destination is empty

**Test Steps:**
1. `VacantRule.validate(game, move)` -> expect return `true`
   - check: returned boolean is true

### `07_vacant_rule-04`

**Branch / Loop Choices:**
- `alt`: source contains a piece and destination holds an opponent piece

**Test Steps:**
1. `VacantRule.validate(game, move)` -> expect return `true`
   - check: returned boolean is true

## 08_knight_move_rule — KnightMoveRule validates L-shaped displacement

- Actor: `TestClient`
- Participants: `KnightMoveRule`, `Move`, `Place`

### `08_knight_move_rule-01`

**Branch / Loop Choices:**
- `alt`: move has an L-shaped displacement of (2,1) or (1,2)

**Test Steps:**
1. `KnightMoveRule.validate(game, move)` -> expect return `true`
   - check: returned boolean is true

### `08_knight_move_rule-02`

**Branch / Loop Choices:**
- `alt`: move is orthogonal or diagonal with a non-L displacement

**Test Steps:**
1. `KnightMoveRule.validate(game, move)` -> expect return `false`
   - check: returned boolean is false

## 09_knight_block_rule — KnightBlockRule rejects L moves whose leg square is occupied

- Actor: `TestClient`
- Participants: `KnightBlockRule`, `JesonMor`, `Move`, `Place`

### `09_knight_block_rule-01`

**Branch / Loop Choices:**
- `alt`: move is L-shaped and the leg square along the two-square axis contains a piece

**Test Steps:**
1. `KnightBlockRule.validate(game, move)` -> expect return `false`
   - check: returned boolean is false

### `09_knight_block_rule-02`

**Branch / Loop Choices:**
- `alt`: move is L-shaped and the orthogonally adjacent leg square along the two-square axis is empty

**Test Steps:**
1. `KnightBlockRule.validate(game, move)` -> expect return `true`
   - check: returned boolean is true

### `09_knight_block_rule-03`

**Branch / Loop Choices:**
- `alt`: move is not L-shaped

**Test Steps:**
1. `KnightBlockRule.validate(game, move)` -> expect return `false`
   - check: returned boolean is false

## 10_protection_rule — FirstNMovesProtectionRule forbids captures during the protection phase

- Actor: `TestClient`
- Participants: `FirstNMovesProtectionRule`, `JesonMor`, `Move`, `Place`

### `10_protection_rule-01`

**Branch / Loop Choices:**
- `alt`: protection is active and destination square is occupied

**Test Steps:**
1. `FirstNMovesProtectionRule.validate(game, move)` -> expect return `false`
   - check: returned boolean is false

### `10_protection_rule-02`

**Branch / Loop Choices:**
- `alt`: protection is active and destination square is empty

**Test Steps:**
1. `FirstNMovesProtectionRule.validate(game, move)` -> expect return `true`
   - check: returned boolean is true

### `10_protection_rule-03`

**Branch / Loop Choices:**
- `alt`: protection is inactive and destination square is occupied

**Test Steps:**
1. `FirstNMovesProtectionRule.validate(game, move)` -> expect return `true`
   - check: returned boolean is true

## 11_archer_move_rule — ArcherMoveRule validates orthogonal movement, clear path and single screen

- Actor: `TestClient`
- Participants: `ArcherMoveRule`, `JesonMor`, `Move`, `Place`

### `11_archer_move_rule-01`

**Branch / Loop Choices:**
- `alt`: orthogonal positive-distance move to an empty destination with a completely clear path

**Test Steps:**
1. `ArcherMoveRule.validate(game, move)` -> expect return `true`
   - check: returned boolean is true

### `11_archer_move_rule-02`

**Branch / Loop Choices:**
- `alt`: orthogonal move to an empty destination with an intervening piece blocking the path

**Test Steps:**
1. `ArcherMoveRule.validate(game, move)` -> expect return `false`
   - check: returned boolean is false

### `11_archer_move_rule-03`

**Branch / Loop Choices:**
- `alt`: move source and destination are the same square

**Test Steps:**
1. `ArcherMoveRule.validate(game, move)` -> expect return `false`
   - check: returned boolean is false

### `11_archer_move_rule-04`

**Branch / Loop Choices:**
- `alt`: move is diagonal

**Test Steps:**
1. `ArcherMoveRule.validate(game, move)` -> expect return `false`
   - check: returned boolean is false

### `11_archer_move_rule-05`

**Branch / Loop Choices:**
- `alt`: orthogonal move to an occupied destination with zero or more than one intervening pieces

**Test Steps:**
1. `ArcherMoveRule.validate(game, move)` -> expect return `false`
   - check: returned boolean is false

### `11_archer_move_rule-06`

**Branch / Loop Choices:**
- `alt`: orthogonal positive-distance move to an occupied destination with exactly one intervening piece

**Test Steps:**
1. `ArcherMoveRule.validate(game, move)` -> expect return `true`
   - check: returned boolean is true

## 12_move_piece — movePiece relocates the piece and increments numMoves

- Actor: `TestClient`
- Participants: `JesonMor`, `Move`, `Place`

### `12_move_piece-01`

**Branch / Loop Choices:**
- `alt`: source contains a piece and destination is empty

**Test Steps:**
1. `JesonMor.movePiece(move)`
   - check: source square is empty after the move
   - check: destination square contains the moved piece
   - check: numMoves increased by exactly one
   - check: all other board squares are unchanged

### `12_move_piece-02`

**Branch / Loop Choices:**
- `alt`: source contains a piece and destination holds an opponent piece

**Test Steps:**
1. `JesonMor.movePiece(move)`
   - check: source square is empty after the move
   - check: destination square contains the moved piece
   - check: the captured opponent piece is no longer on the board
   - check: numMoves increased by exactly one

## 13_update_score — updateScore adds Manhattan distance to the player score

- Actor: `TestClient`
- Participants: `JesonMor`, `Player`, `Piece`, `Move`, `Place`

### `13_update_score-01`

**Branch / Loop Choices:**
- `alt`: player starts at score 10 and move has Manhattan distance 2

**Test Steps:**
1. `JesonMor.updateScore(player, piece, move)`
   - check: player score is 12 after the update

### `13_update_score-02`

**Branch / Loop Choices:**
- `alt`: player starts at score 0 and move has Manhattan distance 3

**Test Steps:**
1. `JesonMor.updateScore(player, piece, move)`
   - check: player score is 3 after the update

### `13_update_score-03`

**Branch / Loop Choices:**
- `alt`: move changes both x and y coordinates with Manhattan distance 6

**Test Steps:**
1. `JesonMor.updateScore(player, piece, move)`
   - check: player score increased by 6 from its previous value

## 14_get_winner — getWinner evaluates protection and post-move win conditions

- Actor: `TestClient`
- Participants: `JesonMor`, `Player`, `Knight`, `Move`, `Place`

### `14_get_winner-01`

**Branch / Loop Choices:**
- `alt`: protection is inactive and the opponent has no pieces remaining on the board

**Test Steps:**
1. `JesonMor.getWinner(lastPlayer, lastPiece, lastMove)` -> expect return `lastPlayer`
   - check: returned winner is the lastPlayer

### `14_get_winner-02`

**Branch / Loop Choices:**
- `alt`: protection is inactive and neither knight-off-center nor opponent-eliminated condition holds

**Test Steps:**
1. `JesonMor.getWinner(lastPlayer, lastPiece, lastMove)` -> expect return `null`
   - check: returned winner is null

### `14_get_winner-03`

**Branch / Loop Choices:**
- `alt`: protection is active and a knight moves off the central square

**Test Steps:**
1. `JesonMor.getWinner(lastPlayer, lastPiece, lastMove)` -> expect return `null`
   - check: returned winner is null

### `14_get_winner-04`

**Branch / Loop Choices:**
- `alt`: protection is inactive and a knight moves from the central square to a non-central destination

**Test Steps:**
1. `JesonMor.getWinner(lastPlayer, lastPiece, lastMove)` -> expect return `lastPlayer`
   - check: returned winner is the lastPlayer

## 15_get_available_moves_player — getAvailableMoves aggregates moves of all pieces owned by a player

- Actor: `TestClient`
- Participants: `JesonMor`, `Player`, `Move`, `Place`

### `15_get_available_moves_player-01`

**Branch / Loop Choices:**
- `alt`: player owns pieces with at least one legal move

**Test Steps:**
1. `JesonMor.getAvailableMoves(player)` -> expect return `non-empty EList<Move>`
   - check: returned list contains the union of legal moves of all pieces owned by player
   - check: every returned move originates from a square occupied by a piece owned by player
   - check: no move belonging solely to the opponent is included

### `15_get_available_moves_player-02`

**Branch / Loop Choices:**
- `alt`: player owns no pieces or none of the owned pieces has a legal move

**Test Steps:**
1. `JesonMor.getAvailableMoves(player)` -> expect return `empty EList<Move>`
   - check: returned list is empty

## 16_random_player_next_move — RandomPlayer selects one of the available legal moves

- Actor: `TestClient`
- Participants: `RandomPlayer`, `JesonMor`, `Move`, `Place`

### `16_random_player_next_move-01`

**Branch / Loop Choices:**
- `alt`: availableMoves contains several legal moves

**Test Steps:**
1. `RandomPlayer.nextMove(game, availableMoves)` -> expect return `a move equal to one element of availableMoves`
   - check: returned move is non-null
   - check: returned move equals one of the elements of availableMoves

### `16_random_player_next_move-02`

**Branch / Loop Choices:**
- `alt`: availableMoves contains a single legal move

**Test Steps:**
1. `RandomPlayer.nextMove(game, availableMoves)` -> expect return `the sole move in availableMoves`
   - check: returned move equals the only element of availableMoves

## 17_console_player_next_move — ConsolePlayer parses input and reprompts until a legal move is entered

- Actor: `TestClient`
- Participants: `ConsolePlayer`, `JesonMor`, `Move`, `Place`

### `17_console_player_next_move-01`

**Branch / Loop Choices:**
- `alt`: standard input first supplies a valid legal move in source->destination format

**Test Steps:**
1. `ConsolePlayer.nextMove(game, availableMoves)` -> expect return `the parsed legal move`
   - check: returned move equals the supplied legal move
   - check: returned move is present in availableMoves

### `17_console_player_next_move-02`

**Branch / Loop Choices:**
- `alt`: standard input first supplies a malformed or illegal move and then a valid legal move

**Test Steps:**
1. `ConsolePlayer.nextMove(game, availableMoves)` -> expect return `the parsed legal move`
   - check: an error message was printed for the rejected input
   - check: returned move equals the eventual legal move
   - check: returned move is present in availableMoves

## 18_jeson_mor_start — JesonMor start runs the game loop until a winner is determined

- Actor: `TestClient`
- Participants: `JesonMor`, `Player`, `Move`, `Place`

### `18_jeson_mor_start-01`

**Branch / Loop Choices:**
- `alt`: current player has no legal move at start and the opponent has a higher score

**Test Steps:**
1. `JesonMor.start()` -> expect return `the opponent player`
   - check: returned winner is the player with the higher score
   - check: numMoves remains 0

### `18_jeson_mor_start-02`

**Branch / Loop Choices:**
- `alt`: current player has no legal move at start and both scores are tied

**Test Steps:**
1. `JesonMor.start()` -> expect return `the current player`
   - check: returned winner is the current player
   - check: numMoves remains 0

### `18_jeson_mor_start-03`

**Branch / Loop Choices:**
- `alt`: current player executes a winning move after protection ends

**Test Steps:**
1. `JesonMor.start()` -> expect return `the winning player`
   - check: returned winner is the player who executed the winning move
   - check: numMoves is at least 1
   - check: the executing player's score increased by the move Manhattan distance

