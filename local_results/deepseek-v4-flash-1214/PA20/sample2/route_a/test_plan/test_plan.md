# GraphWalker Test Plan

- Engine: `GraphWalker 4.3.3`
- Generator: `quick_random(edge_coverage(100)) + a_star(reached_vertex(v_start))`
- Seed: `42`

## Summary

| Scenario | Vertices | Edges | Edge Coverage | Test Cases | Time (ms) |
| --- | ---: | ---: | ---: | ---: | ---: |
| `01_knight_move_rule` | 10 | 12 | 100% (12/12) | 3 | 611 |
| `02_knight_block_rule` | 10 | 12 | 100% (12/12) | 3 | 20 |
| `03_knight_available_moves` | 8 | 9 | 100% (9/9) | 2 | 18 |
| `04_archer_move_rule` | 14 | 18 | 100% (18/18) | 5 | 24 |
| `05_archer_available_moves` | 10 | 12 | 100% (12/12) | 3 | 14 |
| `06_vacant_rule` | 12 | 15 | 100% (15/15) | 4 | 15 |
| `07_occupied_rule` | 10 | 12 | 100% (12/12) | 3 | 19 |
| `08_out_of_boundary_rule` | 10 | 12 | 100% (12/12) | 3 | 12 |
| `09_nil_move_rule` | 8 | 9 | 100% (9/9) | 2 | 9 |
| `10_protection_rule` | 12 | 15 | 100% (15/15) | 4 | 11 |
| `11_piece_available_moves_contract` | 8 | 9 | 100% (9/9) | 2 | 10 |
| `12_piece_labels` | 4 | 4 | 100% (4/4) | 1 | 9 |
| `13_update_score` | 8 | 9 | 100% (9/9) | 2 | 13 |
| `14_move_piece` | 8 | 9 | 100% (9/9) | 2 | 9 |
| `15_get_winner` | 12 | 15 | 100% (15/15) | 4 | 8 |
| `16_get_available_moves_player` | 10 | 12 | 100% (12/12) | 3 | 13 |
| `17_start` | 12 | 15 | 100% (15/15) | 4 | 13 |
| `18_console_player_retry` | 8 | 9 | 100% (9/9) | 2 | 5 |
| `19_random_player_selection` | 8 | 9 | 100% (9/9) | 2 | 8 |
| `20_turn_loop` | 8 | 9 | 100% (9/9) | 2 | 6 |
| **Total** | | | | **56** | |

## 01_knight_move_rule — Knight L-shaped displacement validation

- Actor: `TestClient`
- Participants: `KnightMoveRule`, `JesonMor`, `Move`, `Place`

### `01_knight_move_rule-01`

**Branch / Loop Choices:**
- `alt`: the move displacement is straight, diagonal, or zero-length

**Test Steps:**
1. `KnightMoveRule.validate(game, move)` -> expect return `false`
   - check: result is false
   - check: game state is unchanged

### `01_knight_move_rule-02`

**Branch / Loop Choices:**
- `alt`: the move displacement is L-shaped with two squares along one axis and one square along the other

**Test Steps:**
1. `KnightMoveRule.validate(game, move)` -> expect return `true`
   - check: result is true
   - check: game state is unchanged

### `01_knight_move_rule-03`

**Branch / Loop Choices:**
- `alt`: the move, source, or destination is null

**Test Steps:**
1. `KnightMoveRule.validate(game, move)` -> expect return `false`
   - check: result is false

## 02_knight_block_rule — Knight leg-square blocking validation

- Actor: `TestClient`
- Participants: `KnightBlockRule`, `JesonMor`, `Move`, `Place`

### `02_knight_block_rule-01`

**Branch / Loop Choices:**
- `alt`: the move is L-shaped but the orthogonally adjacent leg square along the two-square axis is occupied by a piece

**Test Steps:**
1. `KnightBlockRule.validate(game, move)` -> expect return `false`
   - check: result is false
   - check: game state is unchanged

### `02_knight_block_rule-02`

**Branch / Loop Choices:**
- `alt`: the move is L-shaped and the orthogonally adjacent leg square along the two-square axis is empty

**Test Steps:**
1. `KnightBlockRule.validate(game, move)` -> expect return `true`
   - check: result is true
   - check: game state is unchanged

### `02_knight_block_rule-03`

**Branch / Loop Choices:**
- `alt`: the move is not L-shaped or the coordinates are null or outside the board

**Test Steps:**
1. `KnightBlockRule.validate(game, move)` -> expect return `false`
   - check: result is false

## 03_knight_available_moves — Knight legal move generation from a source square

- Actor: `TestClient`
- Participants: `Knight`, `JesonMor`, `Archer`, `Move`, `Place`

### `03_knight_available_moves-01`

**Branch / Loop Choices:**
- `alt`: source is inside the board and contains this Knight, with one candidate destination occupied by a friendly piece

**Test Steps:**
1. `Knight.getAvailableMoves(game, source)` -> expect return `all legal Knight moves from source excluding the friendly-occupied destination`
   - check: every returned move has source equal to the specified source square
   - check: every returned move has an L-shaped displacement within the board
   - check: every returned move has an empty leg square and does not target a friendly piece
   - check: no returned move targets the square occupied by the friendly piece
   - check: the returned list contains seven legal moves
   - check: game state is unchanged

### `03_knight_available_moves-02`

**Branch / Loop Choices:**
- `alt`: source is outside the board or does not contain this Knight

**Test Steps:**
1. `Knight.getAvailableMoves(game, source)` -> expect return `empty list`
   - check: result is empty
   - check: game state is unchanged

## 04_archer_move_rule — Archer clear-path and exactly-one-screen validation

- Actor: `TestClient`
- Participants: `ArcherMoveRule`, `JesonMor`, `Move`, `Place`

### `04_archer_move_rule-01`

**Branch / Loop Choices:**
- `alt`: source and destination are orthogonally aligned, destination contains a piece, and exactly one piece lies strictly between them

**Test Steps:**
1. `ArcherMoveRule.validate(game, move)` -> expect return `true`
   - check: result is true
   - check: game state is unchanged

### `04_archer_move_rule-02`

**Branch / Loop Choices:**
- `alt`: source and destination are orthogonally aligned, destination contains a piece, and two pieces lie strictly between them

**Test Steps:**
1. `ArcherMoveRule.validate(game, move)` -> expect return `false`
   - check: result is false
   - check: game state is unchanged

### `04_archer_move_rule-03`

**Branch / Loop Choices:**
- `alt`: source and destination are orthogonally aligned, destination contains a piece, and zero pieces lie strictly between them

**Test Steps:**
1. `ArcherMoveRule.validate(game, move)` -> expect return `false`
   - check: result is false
   - check: game state is unchanged

### `04_archer_move_rule-04`

**Branch / Loop Choices:**
- `alt`: source and destination are not orthogonally aligned or a place is outside the board

**Test Steps:**
1. `ArcherMoveRule.validate(game, move)` -> expect return `false`
   - check: result is false

### `04_archer_move_rule-05`

**Branch / Loop Choices:**
- `alt`: source and destination are orthogonally aligned, destination is empty, and every intervening square is empty

**Test Steps:**
1. `ArcherMoveRule.validate(game, move)` -> expect return `true`
   - check: result is true
   - check: game state is unchanged

## 05_archer_available_moves — Archer legal move generation with clear paths and capture screen

- Actor: `TestClient`
- Participants: `Archer`, `JesonMor`, `Knight`, `Move`, `Place`

### `05_archer_available_moves-01`

**Branch / Loop Choices:**
- `alt`: protection is active and a candidate destination beyond a screen would be a capture

**Test Steps:**
1. `Archer.getAvailableMoves(game, source)` -> expect return `legal Archer moves excluding all captures`
   - check: no returned move targets an occupied square
   - check: non-capturing moves along clear paths remain available
   - check: game state is unchanged

### `05_archer_available_moves-02`

**Branch / Loop Choices:**
- `alt`: source contains this Archer, paths are clear, and one screen lies between source and an enemy piece

**Test Steps:**
1. `Archer.getAvailableMoves(game, source)` -> expect return `all legal Archer moves from source`
   - check: every returned move has source equal to the specified source square
   - check: every returned move is orthogonally aligned with source
   - check: the capture of the enemy piece over the single screen is included
   - check: an occupied destination with no screen between source and destination is excluded
   - check: every non-capturing move has a completely clear path
   - check: the returned list contains no duplicate moves
   - check: game state is unchanged

### `05_archer_available_moves-03`

**Branch / Loop Choices:**
- `alt`: source is outside the board or does not contain this Archer

**Test Steps:**
1. `Archer.getAvailableMoves(game, source)` -> expect return `empty list`
   - check: result is empty
   - check: game state is unchanged

## 06_vacant_rule — Destination ownership validation for VacantRule

- Actor: `TestClient`
- Participants: `VacantRule`, `JesonMor`, `Knight`, `Archer`, `Move`, `Place`

### `06_vacant_rule-01`

**Branch / Loop Choices:**
- `alt`: destination contains a friendly piece

**Test Steps:**
1. `VacantRule.validate(game, move)` -> expect return `false`
   - check: result is false
   - check: game state is unchanged

### `06_vacant_rule-02`

**Branch / Loop Choices:**
- `alt`: source is empty or input coordinates are out of board

**Test Steps:**
1. `VacantRule.validate(game, move)` -> expect return `false`
   - check: result is false

### `06_vacant_rule-03`

**Branch / Loop Choices:**
- `alt`: source contains a piece and destination is empty

**Test Steps:**
1. `VacantRule.validate(game, move)` -> expect return `true`
   - check: result is true
   - check: game state is unchanged

### `06_vacant_rule-04`

**Branch / Loop Choices:**
- `alt`: source contains a piece and destination contains an opponent piece

**Test Steps:**
1. `VacantRule.validate(game, move)` -> expect return `true`
   - check: result is true
   - check: game state is unchanged

## 07_occupied_rule — Source occupancy validation for OccupiedRule

- Actor: `TestClient`
- Participants: `OccupiedRule`, `JesonMor`, `Knight`, `Move`, `Place`

### `07_occupied_rule-01`

**Branch / Loop Choices:**
- `alt`: the source square is empty

**Test Steps:**
1. `OccupiedRule.validate(game, move)` -> expect return `false`
   - check: result is false
   - check: game state is unchanged

### `07_occupied_rule-02`

**Branch / Loop Choices:**
- `alt`: the source square contains a piece

**Test Steps:**
1. `OccupiedRule.validate(game, move)` -> expect return `true`
   - check: result is true
   - check: game state is unchanged

### `07_occupied_rule-03`

**Branch / Loop Choices:**
- `alt`: game or move is null

**Test Steps:**
1. `OccupiedRule.validate(game, move)` -> expect return `false`
   - check: result is false

## 08_out_of_boundary_rule — Board boundary validation for OutOfBoundaryRule

- Actor: `TestClient`
- Participants: `OutOfBoundaryRule`, `JesonMor`, `Move`, `Place`

### `08_out_of_boundary_rule-01`

**Branch / Loop Choices:**
- `alt`: source or destination has a negative coordinate

**Test Steps:**
1. `OutOfBoundaryRule.validate(game, move)` -> expect return `false`
   - check: result is false
   - check: game state is unchanged

### `08_out_of_boundary_rule-02`

**Branch / Loop Choices:**
- `alt`: both source and destination coordinates lie within zero to size minus one

**Test Steps:**
1. `OutOfBoundaryRule.validate(game, move)` -> expect return `true`
   - check: result is true
   - check: game state is unchanged

### `08_out_of_boundary_rule-03`

**Branch / Loop Choices:**
- `alt`: source or destination has a coordinate greater than or equal to the board size

**Test Steps:**
1. `OutOfBoundaryRule.validate(game, move)` -> expect return `false`
   - check: result is false
   - check: game state is unchanged

## 09_nil_move_rule — Zero-length move validation for NilMoveRule

- Actor: `TestClient`
- Participants: `NilMoveRule`, `JesonMor`, `Move`, `Place`

### `09_nil_move_rule-01`

**Branch / Loop Choices:**
- `alt`: source and destination have different coordinates

**Test Steps:**
1. `NilMoveRule.validate(game, move)` -> expect return `true`
   - check: result is true
   - check: game state is unchanged

### `09_nil_move_rule-02`

**Branch / Loop Choices:**
- `alt`: source and destination have identical coordinates

**Test Steps:**
1. `NilMoveRule.validate(game, move)` -> expect return `false`
   - check: result is false
   - check: game state is unchanged

## 10_protection_rule — Opening protection phase capture restriction

- Actor: `TestClient`
- Participants: `FirstNMovesProtectionRule`, `JesonMor`, `Knight`, `Archer`, `Move`, `Place`

### `10_protection_rule-01`

**Branch / Loop Choices:**
- `alt`: numMoves equals numProtectedMoves and destination contains an opponent piece

**Test Steps:**
1. `FirstNMovesProtectionRule.validate(game, move)` -> expect return `true`
   - check: result is true
   - check: game state is unchanged

### `10_protection_rule-02`

**Branch / Loop Choices:**
- `alt`: numMoves is greater than numProtectedMoves and destination contains an opponent piece

**Test Steps:**
1. `FirstNMovesProtectionRule.validate(game, move)` -> expect return `true`
   - check: result is true
   - check: game state is unchanged

### `10_protection_rule-03`

**Branch / Loop Choices:**
- `alt`: numMoves is less than numProtectedMoves and destination is empty

**Test Steps:**
1. `FirstNMovesProtectionRule.validate(game, move)` -> expect return `true`
   - check: result is true
   - check: game state is unchanged

### `10_protection_rule-04`

**Branch / Loop Choices:**
- `alt`: numMoves is less than numProtectedMoves and destination contains an opponent piece

**Test Steps:**
1. `FirstNMovesProtectionRule.validate(game, move)` -> expect return `false`
   - check: result is false
   - check: game state is unchanged

## 11_piece_available_moves_contract — Piece contract for legal move generation from a source square

- Actor: `TestClient`
- Participants: `Piece`, `Knight`, `JesonMor`, `Move`, `Place`

### `11_piece_available_moves_contract-01`

**Branch / Loop Choices:**
- `alt`: source is inside the board and contains this piece, and at least one legal move exists

**Test Steps:**
1. `Piece.getAvailableMoves(game, source)` -> expect return `non-empty list of legal moves for this piece from source`
   - check: result is not empty
   - check: every returned move starts at source
   - check: every returned move satisfies the piece-specific movement rules
   - check: game state is unchanged

### `11_piece_available_moves_contract-02`

**Branch / Loop Choices:**
- `alt`: source is outside the board or does not contain this piece

**Test Steps:**
1. `Piece.getAvailableMoves(game, source)` -> expect return `empty list`
   - check: result is empty
   - check: game state is unchanged

## 12_piece_labels — Display labels for concrete piece types

- Actor: `TestClient`
- Participants: `Piece`, `Knight`, `Archer`

### `12_piece_labels-01`

**Test Steps:**
1. `Piece.getLabel()` -> expect return `'K'`
   - check: result is the Knight label 'K'
2. `Piece.getLabel()` -> expect return `'A'`
   - check: result is the Archer label 'A'

## 13_update_score — Player score increment by Manhattan move distance

- Actor: `TestClient`
- Participants: `JesonMor`, `Player`, `Knight`, `Move`, `Place`

### `13_update_score-01`

**Branch / Loop Choices:**
- `alt`: the move changes position by a positive Manhattan distance

**Test Steps:**
1. `JesonMor.updateScore(player, piece, move)`
   - check: player score equals the previous score plus the absolute x difference plus the absolute y difference
   - check: board contents are unchanged
   - check: numMoves and current player are unchanged

### `13_update_score-02`

**Branch / Loop Choices:**
- `alt`: the move source and destination are identical with zero Manhattan distance

**Test Steps:**
1. `JesonMor.updateScore(player, piece, move)`
   - check: player score is unchanged
   - check: board contents are unchanged
   - check: numMoves and current player are unchanged

## 14_move_piece — Move execution with board, move count, score, and display updates

- Actor: `TestClient`
- Participants: `JesonMor`, `Knight`, `Archer`, `Player`, `Move`, `Place`

### `14_move_piece-01`

**Branch / Loop Choices:**
- `alt`: destination is an empty square

**Test Steps:**
1. `JesonMor.movePiece(move)`
   - check: the moving piece is located at destination
   - check: the source square is empty
   - check: numMoves increased by exactly one
   - check: current player score increased by the Manhattan distance of the move
   - check: current player is unchanged
   - check: rendered display output contains the updated total moves and board

### `14_move_piece-02`

**Branch / Loop Choices:**
- `alt`: destination contains an opponent piece

**Test Steps:**
1. `JesonMor.movePiece(move)`
   - check: the moving piece is located at destination
   - check: the captured opponent piece is removed from the board
   - check: the source square is empty
   - check: numMoves increased by exactly one
   - check: current player score increased by the Manhattan distance of the move
   - check: current player is unchanged

## 15_get_winner — Post-move win condition evaluation with protection phase

- Actor: `TestClient`
- Participants: `JesonMor`, `Player`, `Knight`, `Move`, `Place`

### `15_get_winner-01`

**Branch / Loop Choices:**
- `alt`: protection is over and the opponent has no pieces remaining on the board

**Test Steps:**
1. `JesonMor.getWinner(lastPlayer, lastPiece, lastMove)` -> expect return `lastPlayer`
   - check: result equals lastPlayer
   - check: game state is unchanged

### `15_get_winner-02`

**Branch / Loop Choices:**
- `alt`: protection is over and neither win condition is satisfied

**Test Steps:**
1. `JesonMor.getWinner(lastPlayer, lastPiece, lastMove)` -> expect return `null`
   - check: result is null
   - check: game state is unchanged

### `15_get_winner-03`

**Branch / Loop Choices:**
- `alt`: numMoves is less than numMovesProtection so protection is active

**Test Steps:**
1. `JesonMor.getWinner(lastPlayer, lastPiece, lastMove)` -> expect return `null`
   - check: result is null
   - check: game state is unchanged

### `15_get_winner-04`

**Branch / Loop Choices:**
- `alt`: protection is over and a Knight moved from the central square to a non-central square

**Test Steps:**
1. `JesonMor.getWinner(lastPlayer, lastPiece, lastMove)` -> expect return `lastPlayer`
   - check: result equals lastPlayer
   - check: game state is unchanged

## 16_get_available_moves_player — Aggregation of all legal moves for a player

- Actor: `TestClient`
- Participants: `JesonMor`, `Player`, `Knight`, `Archer`, `Move`, `Place`

### `16_get_available_moves_player-01`

**Branch / Loop Choices:**
- `alt`: the player has pieces on the board but none has a legal move

**Test Steps:**
1. `JesonMor.getAvailableMoves(player)` -> expect return `empty list`
   - check: result is empty
   - check: game state is unchanged

### `16_get_available_moves_player-02`

**Branch / Loop Choices:**
- `alt`: the player has pieces on the board with at least one legal move

**Test Steps:**
1. `JesonMor.getAvailableMoves(player)` -> expect return `non-empty list of all legal moves for that player's pieces`
   - check: every returned move source contains a piece belonging to player
   - check: every returned move is valid for the piece at its source
   - check: moves from all of the player's movable pieces are aggregated
   - check: game state is unchanged

### `16_get_available_moves_player-03`

**Branch / Loop Choices:**
- `alt`: the player has no pieces remaining on the board

**Test Steps:**
1. `JesonMor.getAvailableMoves(player)` -> expect return `empty list`
   - check: result is empty
   - check: game state is unchanged

## 17_start — Game turn loop, deadlock resolution, and protection-aware win detection

- Actor: `TestClient`
- Participants: `JesonMor`, `Player`, `Knight`, `Archer`, `Move`, `Place`

### `17_start-01`

**Branch / Loop Choices:**
- `alt`: a legal move is available and a Knight leaves the central square once protection is inactive

**Test Steps:**
1. `JesonMor.start()` -> expect return `winning player`
   - check: result equals the player who made the winning move
   - check: numMoves equals the number of executed moves
   - check: the game loop stops immediately after the winning move

### `17_start-02`

**Branch / Loop Choices:**
- `alt`: moves made during protection do not trigger a win and a later move after protection triggers a win condition

**Test Steps:**
1. `JesonMor.start()` -> expect return `winning player`
   - check: no winner is declared while numMoves is less than numMovesProtection
   - check: captures are not executed during the protection phase
   - check: result equals the player who satisfies a win condition after protection ends

### `17_start-03`

**Branch / Loop Choices:**
- `alt`: the current player has no available legal move at the start of a turn and both scores are tied

**Test Steps:**
1. `JesonMor.start()` -> expect return `currentPlayer`
   - check: result equals the current player
   - check: the game ends immediately during the protection phase
   - check: no move is executed before deadlock resolution

### `17_start-04`

**Branch / Loop Choices:**
- `alt`: the current player has no available legal move at the start of a turn and the other player has a higher score

**Test Steps:**
1. `JesonMor.start()` -> expect return `player with the higher score`
   - check: result equals the player with the higher score
   - check: no move is executed before deadlock resolution

## 18_console_player_retry — Console move input parsing with retry on invalid input

- Actor: `TestClient`
- Participants: `ConsolePlayer`, `JesonMor`, `Move`, `Place`

### `18_console_player_retry-01`

**Branch / Loop Choices:**
- `alt`: the first input line is a syntactically valid, in-bounds move belonging to availableMoves

**Test Steps:**
1. `ConsolePlayer.nextMove(game, availableMoves)` -> expect return `Move parsed from the first input line`
   - check: returned move equals the parsed legal move
   - check: returned move belongs to availableMoves
   - check: game state is unchanged

### `18_console_player_retry-02`

**Branch / Loop Choices:**
- `alt`: one or more malformed, out-of-bounds, or non-available input lines are entered before a valid legal move

**Test Steps:**
1. `ConsolePlayer.nextMove(game, availableMoves)` -> expect return `Move parsed from the final valid input line`
   - check: an error message is printed for each invalid input line
   - check: the method prompts again until a valid move is entered
   - check: returned move equals the parsed final legal move
   - check: returned move belongs to availableMoves
   - check: game state is unchanged

## 19_random_player_selection — Random player selection from available legal moves

- Actor: `TestClient`
- Participants: `RandomPlayer`, `JesonMor`, `Move`, `Place`

### `19_random_player_selection-01`

**Branch / Loop Choices:**
- `alt`: availableMoves contains exactly one legal move

**Test Steps:**
1. `RandomPlayer.nextMove(game, availableMoves)` -> expect return `the single Move in availableMoves`
   - check: returned move equals the only element of availableMoves
   - check: availableMoves content is unchanged
   - check: game state is unchanged

### `19_random_player_selection-02`

**Branch / Loop Choices:**
- `alt`: availableMoves contains multiple legal moves

**Test Steps:**
1. `RandomPlayer.nextMove(game, availableMoves)` -> expect return `one Move selected from availableMoves`
   - check: result is not null
   - check: availableMoves contains the returned move
   - check: availableMoves content is unchanged
   - check: game state is unchanged

## 20_turn_loop — Repeated turn loop using public game operations

- Actor: `TestClient`
- Participants: `JesonMor`, `RandomPlayer`, `Player`, `Knight`, `Move`, `Place`

### `20_turn_loop-01`

**Branch / Loop Choices:**
- `loop` (iterations=0): while no winner exists each iteration selects and executes one legal turn for the current player

_No external operations executed on this path._

**Notes:**
- No external operations executed on this path (e.g., outer loop skipped); verify initial state if applicable.

### `20_turn_loop-02`

**Branch / Loop Choices:**
- `loop` (iterations=1): while no winner exists each iteration selects and executes one legal turn for the current player

**Test Steps:**
1. `JesonMor.getAvailableMoves(player)` -> expect return `non-empty list of legal moves for player`
   - check: every returned move source contains a piece belonging to player
2. `RandomPlayer.nextMove(game, availableMoves)` -> expect return `one move selected from availableMoves`
   - check: selected move belongs to availableMoves
3. `JesonMor.movePiece(move)`
   - check: numMoves increased by exactly one
   - check: player score increased by the Manhattan distance of the move
4. `JesonMor.getWinner(player, piece, move)` -> expect return `null when protection is active and no post-protection win condition holds`
   - check: result is null while protection is active

