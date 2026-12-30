# GraphWalker Test Plan

- Engine: `GraphWalker 4.3.3`
- Generator: `quick_random(edge_coverage(100)) + a_star(reached_vertex(v_start))`
- Seed: `42`

## Summary

| Scenario | Vertices | Edges | Edge Coverage | Test Cases | Time (ms) |
| --- | ---: | ---: | ---: | ---: | ---: |
| `01_piece_labels` | 4 | 4 | 100% (4/4) | 1 | 870 |
| `02_nil_move_rule` | 7 | 8 | 100% (8/8) | 2 | 22 |
| `03_out_of_boundary_rule` | 9 | 11 | 100% (11/11) | 3 | 22 |
| `04_occupied_rule` | 7 | 8 | 100% (8/8) | 2 | 15 |
| `05_vacant_rule` | 9 | 11 | 100% (11/11) | 3 | 14 |
| `06_first_n_moves_protection_rule` | 9 | 11 | 100% (11/11) | 3 | 15 |
| `07_knight_move_rule` | 9 | 11 | 100% (11/11) | 3 | 11 |
| `08_knight_block_rule` | 9 | 11 | 100% (11/11) | 3 | 12 |
| `09_archer_move_rule` | 15 | 20 | 100% (20/20) | 6 | 18 |
| `10_knight_available_moves` | 7 | 8 | 100% (8/8) | 2 | 10 |
| `11_archer_available_moves` | 7 | 8 | 100% (8/8) | 2 | 9 |
| `12_player_available_moves_aggregation` | 7 | 8 | 100% (8/8) | 2 | 9 |
| `13_update_score` | 7 | 8 | 100% (8/8) | 2 | 12 |
| `14_move_piece` | 7 | 8 | 100% (8/8) | 2 | 8 |
| `15_winner_evaluation` | 11 | 14 | 100% (14/14) | 4 | 12 |
| `16_random_player_next_move` | 7 | 8 | 100% (8/8) | 2 | 8 |
| `17_console_player_next_move` | 7 | 8 | 100% (8/8) | 2 | 7 |
| `18_start_deadlock` | 9 | 11 | 100% (11/11) | 3 | 12 |
| `19_start_game_loop` | 7 | 8 | 100% (8/8) | 2 | 7 |
| **Total** | | | | **49** | |

## 01_piece_labels — Knight and Archer expose their display labels

- Actor: `TestClient`
- Participants: `Knight`, `Archer`

### `01_piece_labels-01`

**Test Steps:**
1. `Knight.getLabel()` -> expect return `'K'`
   - check: returned label is the character K
2. `Archer.getLabel()` -> expect return `'A'`
   - check: returned label is the character A

## 02_nil_move_rule — NilMoveRule rejects moves whose source equals destination

- Actor: `TestClient`
- Participants: `NilMoveRule`, `JesonMor`, `Move`

### `02_nil_move_rule-01`

**Branch / Loop Choices:**
- `alt`: move.source and move.destination have the same x and y coordinates

**Test Steps:**
1. `NilMoveRule.validate(game, move)` -> expect return `false`
   - check: validate returns false when source equals destination

### `02_nil_move_rule-02`

**Branch / Loop Choices:**
- `alt`: move.source and move.destination are different squares

**Test Steps:**
1. `NilMoveRule.validate(game, move)` -> expect return `true`
   - check: validate returns true for a non-null move between distinct squares

## 03_out_of_boundary_rule — OutOfBoundaryRule requires both source and destination inside the board

- Actor: `TestClient`
- Participants: `OutOfBoundaryRule`, `JesonMor`, `Move`

### `03_out_of_boundary_rule-01`

**Branch / Loop Choices:**
- `alt`: both source and destination coordinates lie in [0, size-1]

**Test Steps:**
1. `OutOfBoundaryRule.validate(game, move)` -> expect return `true`
   - check: validate returns true when both places are inside the board

### `03_out_of_boundary_rule-02`

**Branch / Loop Choices:**
- `alt`: destination has a negative coordinate or a coordinate greater than or equal to size

**Test Steps:**
1. `OutOfBoundaryRule.validate(game, move)` -> expect return `false`
   - check: validate returns false when the destination is outside the board

### `03_out_of_boundary_rule-03`

**Branch / Loop Choices:**
- `alt`: source has a negative coordinate or a coordinate greater than or equal to size

**Test Steps:**
1. `OutOfBoundaryRule.validate(game, move)` -> expect return `false`
   - check: validate returns false when the source is outside the board

## 04_occupied_rule — OccupiedRule requires the source square to contain a piece

- Actor: `TestClient`
- Participants: `OccupiedRule`, `JesonMor`, `Move`

### `04_occupied_rule-01`

**Branch / Loop Choices:**
- `alt`: the source square is empty

**Test Steps:**
1. `OccupiedRule.validate(game, move)` -> expect return `false`
   - check: validate returns false when the source square is empty

### `04_occupied_rule-02`

**Branch / Loop Choices:**
- `alt`: the source square contains a piece

**Test Steps:**
1. `OccupiedRule.validate(game, move)` -> expect return `true`
   - check: validate returns true when the source square is occupied

## 05_vacant_rule — VacantRule forbids moving onto a friendly piece but allows empty or opponent squares

- Actor: `TestClient`
- Participants: `VacantRule`, `JesonMor`, `Move`

### `05_vacant_rule-01`

**Branch / Loop Choices:**
- `alt`: the destination square is empty

**Test Steps:**
1. `VacantRule.validate(game, move)` -> expect return `true`
   - check: validate returns true for an empty destination

### `05_vacant_rule-02`

**Branch / Loop Choices:**
- `alt`: the destination square contains a piece belonging to the opponent

**Test Steps:**
1. `VacantRule.validate(game, move)` -> expect return `true`
   - check: validate returns true for a destination occupied by an opponent piece

### `05_vacant_rule-03`

**Branch / Loop Choices:**
- `alt`: the destination square contains a piece belonging to the same player as the moving piece

**Test Steps:**
1. `VacantRule.validate(game, move)` -> expect return `false`
   - check: validate returns false for a destination occupied by a friendly piece

## 06_first_n_moves_protection_rule — FirstNMovesProtectionRule blocks captures while game.numMoves is below the protection length

- Actor: `TestClient`
- Participants: `FirstNMovesProtectionRule`, `JesonMor`, `Move`

### `06_first_n_moves_protection_rule-01`

**Branch / Loop Choices:**
- `alt`: protection is active (game.numMoves < rule.numProtectedMoves) and the destination holds a piece

**Test Steps:**
1. `FirstNMovesProtectionRule.validate(game, move)` -> expect return `false`
   - check: validate returns false because capture is forbidden during protection

### `06_first_n_moves_protection_rule-02`

**Branch / Loop Choices:**
- `alt`: protection is inactive (game.numMoves >= rule.numProtectedMoves) and the destination holds an opponent piece

**Test Steps:**
1. `FirstNMovesProtectionRule.validate(game, move)` -> expect return `true`
   - check: validate returns true because protection has ended

### `06_first_n_moves_protection_rule-03`

**Branch / Loop Choices:**
- `alt`: protection is active and the destination square is empty

**Test Steps:**
1. `FirstNMovesProtectionRule.validate(game, move)` -> expect return `true`
   - check: validate returns true because a non-capturing move is allowed during protection

## 07_knight_move_rule — KnightMoveRule validates only the L-shaped geometry

- Actor: `TestClient`
- Participants: `KnightMoveRule`, `Move`

### `07_knight_move_rule-01`

**Branch / Loop Choices:**
- `alt`: coordinate difference is two along one axis and one along the other axis

**Test Steps:**
1. `KnightMoveRule.validate(game, move)` -> expect return `true`
   - check: validate returns true for an L-shaped displacement

### `07_knight_move_rule-02`

**Branch / Loop Choices:**
- `alt`: coordinate difference is two along one axis and zero along the other axis

**Test Steps:**
1. `KnightMoveRule.validate(game, move)` -> expect return `false`
   - check: validate returns false for a straight two-square displacement

### `07_knight_move_rule-03`

**Branch / Loop Choices:**
- `alt`: coordinate difference is one along each axis

**Test Steps:**
1. `KnightMoveRule.validate(game, move)` -> expect return `false`
   - check: validate returns false for a diagonal one-by-one displacement

## 08_knight_block_rule — KnightBlockRule checks the adjacent leg square only for L-shaped moves

- Actor: `TestClient`
- Participants: `KnightBlockRule`, `JesonMor`, `Move`

### `08_knight_block_rule-01`

**Branch / Loop Choices:**
- `alt`: move is L-shaped with a two-square axis and the orthogonally adjacent leg square along that axis contains a piece

**Test Steps:**
1. `KnightBlockRule.validate(game, move)` -> expect return `false`
   - check: validate returns false when the knight leg square is occupied

### `08_knight_block_rule-02`

**Branch / Loop Choices:**
- `alt`: move is L-shaped with the orthogonally adjacent leg square along the two-square axis empty

**Test Steps:**
1. `KnightBlockRule.validate(game, move)` -> expect return `true`
   - check: validate returns true when the knight leg square is empty

### `08_knight_block_rule-03`

**Branch / Loop Choices:**
- `alt`: move is not L-shaped

**Test Steps:**
1. `KnightBlockRule.validate(game, move)` -> expect return `true`
   - check: validate returns true because the blocking rule is not applicable to non-L moves

## 09_archer_move_rule — ArcherMoveRule enforces orthogonal clear paths for non-captures and exactly one screen for captures

- Actor: `TestClient`
- Participants: `ArcherMoveRule`, `JesonMor`, `Move`

### `09_archer_move_rule-01`

**Branch / Loop Choices:**
- `alt`: move is orthogonal, destination is empty, and all squares strictly between source and destination are empty

**Test Steps:**
1. `ArcherMoveRule.validate(game, move)` -> expect return `true`
   - check: validate returns true for an orthogonal non-capturing move with a clear path

### `09_archer_move_rule-02`

**Branch / Loop Choices:**
- `alt`: move is orthogonal, destination holds a piece, and no piece lies strictly between source and destination

**Test Steps:**
1. `ArcherMoveRule.validate(game, move)` -> expect return `false`
   - check: validate returns false for a capturing move with zero screen pieces

### `09_archer_move_rule-03`

**Branch / Loop Choices:**
- `alt`: move is orthogonal, destination is empty, and at least one square strictly between source and destination holds a piece

**Test Steps:**
1. `ArcherMoveRule.validate(game, move)` -> expect return `false`
   - check: validate returns false for a non-capturing move with a blocked path

### `09_archer_move_rule-04`

**Branch / Loop Choices:**
- `alt`: source and destination are not on the same row or column

**Test Steps:**
1. `ArcherMoveRule.validate(game, move)` -> expect return `false`
   - check: validate returns false for a diagonal non-orthogonal move

### `09_archer_move_rule-05`

**Branch / Loop Choices:**
- `alt`: move is orthogonal, destination holds a piece, and exactly one piece lies strictly between source and destination

**Test Steps:**
1. `ArcherMoveRule.validate(game, move)` -> expect return `true`
   - check: validate returns true for a capturing move with exactly one screen piece

### `09_archer_move_rule-06`

**Branch / Loop Choices:**
- `alt`: move is orthogonal, destination holds a piece, and two or more pieces lie strictly between source and destination

**Test Steps:**
1. `ArcherMoveRule.validate(game, move)` -> expect return `false`
   - check: validate returns false for a capturing move with more than one screen piece

## 10_knight_available_moves — Knight.getAvailableMoves filters candidate L moves by all global and knight rules

- Actor: `TestClient`
- Participants: `Knight`, `JesonMor`

### `10_knight_available_moves-01`

**Branch / Loop Choices:**
- `alt`: every L destination is off-board, blocked by the leg square, or occupied by a friendly piece

**Test Steps:**
1. `Knight.getAvailableMoves(game, source)` -> expect return `empty list`
   - check: returned list is empty

### `10_knight_available_moves-02`

**Branch / Loop Choices:**
- `alt`: knight has at least one unblocked in-board L destination that is empty or holds an opponent piece

**Test Steps:**
1. `Knight.getAvailableMoves(game, source)` -> expect return `non-empty list of legal Move objects`
   - check: every returned move has source equal to the given source place
   - check: every returned destination is inside the board and is an L-shaped displacement from source
   - check: no returned move lands on a friendly piece
   - check: no returned move is blocked by a piece on the adjacent leg square
   - check: no returned move captures during the protection phase

## 11_archer_available_moves — Archer.getAvailableMoves enumerates clear orthogonal moves and one-screen captures

- Actor: `TestClient`
- Participants: `Archer`, `JesonMor`

### `11_archer_available_moves-01`

**Branch / Loop Choices:**
- `alt`: archer has no legal orthogonal move because directions are blocked by friendly pieces or capture lacks a single screen

**Test Steps:**
1. `Archer.getAvailableMoves(game, source)` -> expect return `empty list`
   - check: returned list is empty

### `11_archer_available_moves-02`

**Branch / Loop Choices:**
- `alt`: archer has open orthogonal directions or exactly-one-screen capture targets

**Test Steps:**
1. `Archer.getAvailableMoves(game, source)` -> expect return `non-empty list of legal Move objects`
   - check: every returned move has source equal to the given source place
   - check: every returned destination lies on the same row or column as source and inside the board
   - check: non-capturing returned moves have a completely clear intervening path
   - check: capturing returned moves have exactly one intervening piece as a screen
   - check: no returned move lands on a friendly piece or captures during the protection phase

## 12_player_available_moves_aggregation — JesonMor.getAvailableMoves aggregates all moves from the player's pieces without extra filtering

- Actor: `TestClient`
- Participants: `JesonMor`, `Player`

### `12_player_available_moves_aggregation-01`

**Branch / Loop Choices:**
- `alt`: the player owns no pieces or none of the player's pieces has a legal move

**Test Steps:**
1. `JesonMor.getAvailableMoves(player)` -> expect return `empty list`
   - check: returned list is empty

### `12_player_available_moves_aggregation-02`

**Branch / Loop Choices:**
- `alt`: the player owns at least one piece with legal moves

**Test Steps:**
1. `JesonMor.getAvailableMoves(player)` -> expect return `non-empty list of legal Move objects`
   - check: every returned move source square contains a piece belonging to player
   - check: the result contains every move returned by the player's pieces

## 13_update_score — JesonMor.updateScore adds the Manhattan distance of the move to the mover's score

- Actor: `TestClient`
- Participants: `JesonMor`, `Player`, `Piece`, `Move`

### `13_update_score-01`

**Branch / Loop Choices:**
- `alt`: the move is an orthogonal move of distance 4 along one axis (Manhattan distance 4)

**Test Steps:**
1. `JesonMor.updateScore(player, piece, move)` -> expect return `void`
   - check: player.getScore() increased by 4
   - check: the other player's score is unchanged

### `13_update_score-02`

**Branch / Loop Choices:**
- `alt`: the move is a knight move with coordinate delta two along one axis and one along the other (Manhattan distance 3)

**Test Steps:**
1. `JesonMor.updateScore(player, piece, move)` -> expect return `void`
   - check: player.getScore() increased by 3
   - check: the other player's score is unchanged

## 14_move_piece — JesonMor.movePiece moves the source piece to destination and clears the source square

- Actor: `TestClient`
- Participants: `JesonMor`, `Move`, `Piece`

### `14_move_piece-01`

**Branch / Loop Choices:**
- `alt`: the destination square holds an opponent piece (capturing move)

**Test Steps:**
1. `JesonMor.movePiece(move)` -> expect return `void`
   - check: getPiece(move.getSource()) is null after the move
   - check: getPiece(move.getDestination()) is the piece that was on source before the move
   - check: the captured piece is no longer on the board
   - check: numMoves and player scores are unchanged by movePiece

### `14_move_piece-02`

**Branch / Loop Choices:**
- `alt`: the destination square is empty (non-capturing move)

**Test Steps:**
1. `JesonMor.movePiece(move)` -> expect return `void`
   - check: getPiece(move.getSource()) is null after the move
   - check: getPiece(move.getDestination()) is the piece that was on source before the move
   - check: all other board squares are unchanged
   - check: numMoves and player scores are unchanged by movePiece

## 15_winner_evaluation — JesonMor.getWinner evaluates protection, knight-off-center and elimination win conditions

- Actor: `TestClient`
- Participants: `JesonMor`, `Player`, `Piece`, `Move`

### `15_winner_evaluation-01`

**Branch / Loop Choices:**
- `alt`: protection is active (game.numMoves < configuration.numMovesProtection)

**Test Steps:**
1. `JesonMor.getWinner(lastPlayer, lastPiece, lastMove)` -> expect return `null`
   - check: getWinner returns null because post-move win conditions cannot trigger during protection

### `15_winner_evaluation-02`

**Branch / Loop Choices:**
- `alt`: protection is inactive, lastPiece is a Knight, lastMove.source equals the central place and lastMove.destination differs from it

**Test Steps:**
1. `JesonMor.getWinner(lastPlayer, lastPiece, lastMove)` -> expect return `lastPlayer`
   - check: getWinner returns lastPlayer because a Knight moved off the central square

### `15_winner_evaluation-03`

**Branch / Loop Choices:**
- `alt`: protection is inactive, lastMove is not a Knight leaving the central square, and the opponent still has at least one piece

**Test Steps:**
1. `JesonMor.getWinner(lastPlayer, lastPiece, lastMove)` -> expect return `null`
   - check: getWinner returns null because no post-move win condition holds

### `15_winner_evaluation-04`

**Branch / Loop Choices:**
- `alt`: protection is inactive and the opponent of lastPlayer has no pieces remaining on the board

**Test Steps:**
1. `JesonMor.getWinner(lastPlayer, lastPiece, lastMove)` -> expect return `lastPlayer`
   - check: getWinner returns lastPlayer because the opponent has no pieces remaining

## 16_random_player_next_move — RandomPlayer.nextMove selects one of the supplied legal moves

- Actor: `TestClient`
- Participants: `RandomPlayer`, `Move`

### `16_random_player_next_move-01`

**Branch / Loop Choices:**
- `alt`: availableMoves contains two or more legal moves

**Test Steps:**
1. `RandomPlayer.nextMove(game, availableMoves)` -> expect return `one of the moves in availableMoves`
   - check: returned move is contained in availableMoves

### `16_random_player_next_move-02`

**Branch / Loop Choices:**
- `alt`: availableMoves contains exactly one legal move

**Test Steps:**
1. `RandomPlayer.nextMove(game, availableMoves)` -> expect return `the single move in availableMoves`
   - check: returned move equals the only element of availableMoves

## 17_console_player_next_move — ConsolePlayer.nextMove parses source->destination input and retries until a legal available move is entered

- Actor: `TestClient`
- Participants: `ConsolePlayer`, `Move`

### `17_console_player_next_move-01`

**Branch / Loop Choices:**
- `alt`: malformed, out-of-bounds, or illegal inputs precede a valid available move on standard input

**Test Steps:**
1. `ConsolePlayer.nextMove(game, availableMoves)` -> expect return `the move parsed from the eventual valid input line`
   - check: returned move is contained in availableMoves
   - check: an error message was printed for each rejected input before prompting again

### `17_console_player_next_move-02`

**Branch / Loop Choices:**
- `alt`: the first input line is a syntactically valid in-bounds move present in availableMoves

**Test Steps:**
1. `ConsolePlayer.nextMove(game, availableMoves)` -> expect return `the move parsed from the first input line`
   - check: returned move has the zero-based source and destination coordinates parsed from the input
   - check: returned move is contained in availableMoves

## 18_start_deadlock — JesonMor.start ends immediately on deadlock and chooses the winner by score, current player on ties

- Actor: `TestClient`
- Participants: `JesonMor`, `Player`

### `18_start_deadlock-01`

**Branch / Loop Choices:**
- `alt`: the current player has no available moves and has a higher score than the opponent, even during protection

**Test Steps:**
1. `JesonMor.start()` -> expect return `the current player`
   - check: returned winner is the player with the higher score
   - check: numMoves remains unchanged because no move is executed

### `18_start_deadlock-02`

**Branch / Loop Choices:**
- `alt`: the current player has no available moves and the opponent has a higher score

**Test Steps:**
1. `JesonMor.start()` -> expect return `the opponent player`
   - check: returned winner is the opponent with the higher score
   - check: numMoves remains unchanged because no move is executed

### `18_start_deadlock-03`

**Branch / Loop Choices:**
- `alt`: the current player has no available moves and both players have equal scores

**Test Steps:**
1. `JesonMor.start()` -> expect return `the current player`
   - check: returned winner is the current player on a score tie
   - check: numMoves remains unchanged because no move is executed

## 19_start_game_loop — JesonMor.start loops over turns, updates board, numMoves and scores, refreshes output and returns the winner

- Actor: `TestClient`
- Participants: `JesonMor`, `Player`

### `19_start_game_loop-01`

**Branch / Loop Choices:**
- `alt`: the game ends by deadlock after at least one executed turn and no post-move winner has triggered

**Test Steps:**
1. `JesonMor.start()` -> expect return `the player with the higher score or the current player on a tie`
   - check: game.numMoves is greater than zero
   - check: returned winner is the player with the higher score, or the deadlocked current player when scores are tied

### `19_start_game_loop-02`

**Branch / Loop Choices:**
- `alt`: the game reaches a post-move win condition after one or more executed turns

**Test Steps:**
1. `JesonMor.start()` -> expect return `the winning player`
   - check: returned winner is one of the configured players
   - check: game.numMoves equals the number of executed moves and is at least configuration.numMovesProtection
   - check: the sum of both players' scores equals the total Manhattan distance of all executed moves

