# GraphWalker Test Plan

- Engine: `GraphWalker 4.3.3`
- Generator: `quick_random(edge_coverage(100)) + a_star(reached_vertex(v_start))`
- Seed: `42`

## Summary

| Scenario | Vertices | Edges | Edge Coverage | Test Cases | Time (ms) |
| --- | ---: | ---: | ---: | ---: | ---: |
| `01_position_offsets` | 20 | 22 | 100% (22/22) | 3 | 708 |
| `02_entity_owner_and_cells` | 13 | 14 | 100% (14/14) | 2 | 23 |
| `03_board_cell_access` | 24 | 26 | 100% (26/26) | 2 | 23 |
| `04_gamestate_unlimited_lives` | 9 | 9 | 100% (9/9) | 1 | 13 |
| `05_gamestate_finite_lives` | 20 | 22 | 100% (22/22) | 3 | 18 |
| `06_gamestate_score_and_counters` | 12 | 12 | 100% (12/12) | 1 | 12 |
| `07_gamestate_win_check` | 11 | 12 | 100% (12/12) | 2 | 11 |
| `08_move_stack_operations` | 11 | 12 | 100% (12/12) | 2 | 14 |
| `09_board_controller_make_move` | 19 | 22 | 100% (22/22) | 4 | 13 |
| `10_board_controller_undo_move` | 11 | 12 | 100% (12/12) | 2 | 10 |
| `11_game_controller_process_move` | 20 | 22 | 100% (22/22) | 3 | 12 |
| `12_game_controller_extra_life` | 23 | 24 | 100% (24/24) | 2 | 14 |
| `13_game_controller_process_undo` | 37 | 39 | 100% (39/39) | 3 | 15 |
| **Total** | | | | **30** | |

## 01_position_offsets — Position offset arithmetic and bounds-checked offsets

- Actor: `TestClient`
- Participants: `Position`, `PositionOffset`

### `01_position_offsets-01`

**Branch / Loop Choices:**
- `alt`: offsetByOrNull1 result is within board bounds 4 rows by 5 columns
- `alt`: offsetByOrNull2 result is outside board bounds 4 rows by 5 columns

**Test Steps:**
1. `Position.setRow(2)`
   - check: position row is 2
2. `Position.setCol(3)`
   - check: position col is 3
3. `Position.offsetBy1(1, -2)` -> expect return `new Position at row 3, col 1`
   - check: original Position remains row 2, col 3
   - check: returned Position is a different instance from the original
4. `Position.offsetBy2(offset with dRow -1 and dCol 2)` -> expect return `new Position at row 1, col 5`
   - check: original Position remains row 2, col 3
5. `Position.offsetByOrNull1(1, 1, 4, 5)` -> expect return `non-null Position at row 3, col 4`
   - check: original Position remains row 2, col 3
6. `Position.offsetByOrNull2(offset with dRow 3 and dCol 1, 4, 5)` -> expect return `null`
   - check: original Position remains row 2, col 3

### `01_position_offsets-02`

**Branch / Loop Choices:**
- `alt`: offsetByOrNull1 result is within board bounds 4 rows by 5 columns
- `alt`: offsetByOrNull2 result is within board bounds 4 rows by 5 columns

**Test Steps:**
1. `Position.setRow(2)`
   - check: position row is 2
2. `Position.setCol(3)`
   - check: position col is 3
3. `Position.offsetBy1(1, -2)` -> expect return `new Position at row 3, col 1`
   - check: original Position remains row 2, col 3
   - check: returned Position is a different instance from the original
4. `Position.offsetBy2(offset with dRow -1 and dCol 2)` -> expect return `new Position at row 1, col 5`
   - check: original Position remains row 2, col 3
5. `Position.offsetByOrNull1(1, 1, 4, 5)` -> expect return `non-null Position at row 3, col 4`
   - check: original Position remains row 2, col 3
6. `Position.offsetByOrNull2(offset with dRow 1 and dCol 1, 4, 5)` -> expect return `non-null Position at row 3, col 4`
   - check: original Position remains row 2, col 3

### `01_position_offsets-03`

**Branch / Loop Choices:**
- `alt`: offsetByOrNull1 result is outside board bounds 4 rows by 5 columns
- `alt`: offsetByOrNull2 result is within board bounds 4 rows by 5 columns

**Test Steps:**
1. `Position.setRow(2)`
   - check: position row is 2
2. `Position.setCol(3)`
   - check: position col is 3
3. `Position.offsetBy1(1, -2)` -> expect return `new Position at row 3, col 1`
   - check: original Position remains row 2, col 3
   - check: returned Position is a different instance from the original
4. `Position.offsetBy2(offset with dRow -1 and dCol 2)` -> expect return `new Position at row 1, col 5`
   - check: original Position remains row 2, col 3
5. `Position.offsetByOrNull1(-3, 0, 4, 5)` -> expect return `null`
   - check: original Position remains row 2, col 3
6. `Position.offsetByOrNull2(offset with dRow 1 and dCol 1, 4, 5)` -> expect return `non-null Position at row 3, col 4`
   - check: original Position remains row 2, col 3

## 02_entity_owner_and_cells — Entity ownership and EntityCell/StopCell entity replacement rules

- Actor: `TestClient`
- Participants: `Entity`, `EntityCell`, `StopCell`, `Gem`, `Mine`, `Player`

### `02_entity_owner_and_cells-01`

**Branch / Loop Choices:**
- `alt`: StopCell.setentity receives a Player entity

**Test Steps:**
1. `Entity.setowner(entityCellA)` -> expect return `null, the previous owner`
   - check: getOwner() equals entityCellA
2. `Entity.setowner(entityCellB)` -> expect return `entityCellA, the previous owner`
   - check: getOwner() equals entityCellB
3. `EntityCell.setentity(gemEntity)` -> expect return `null, the previously stored entity`
   - check: getEntity() equals gemEntity
   - check: gemEntity.getOwner() equals this EntityCell
4. `EntityCell.setentity(playerEntity)` -> expect return `gemEntity, the previously stored entity`
   - check: getEntity() equals playerEntity
   - check: playerEntity.getOwner() equals this EntityCell
   - check: gemEntity.getOwner() is null
5. `StopCell.setentity(playerEntity)` -> expect return `null, the previously stored entity`
   - check: getEntity() equals playerEntity
   - check: playerEntity.getOwner() equals this StopCell

### `02_entity_owner_and_cells-02`

**Branch / Loop Choices:**
- `alt`: StopCell.setentity receives a non-Player entity such as a Mine

**Test Steps:**
1. `Entity.setowner(entityCellA)` -> expect return `null, the previous owner`
   - check: getOwner() equals entityCellA
2. `Entity.setowner(entityCellB)` -> expect return `entityCellA, the previous owner`
   - check: getOwner() equals entityCellB
3. `EntityCell.setentity(gemEntity)` -> expect return `null, the previously stored entity`
   - check: getEntity() equals gemEntity
   - check: gemEntity.getOwner() equals this EntityCell
4. `EntityCell.setentity(playerEntity)` -> expect return `gemEntity, the previously stored entity`
   - check: getEntity() equals playerEntity
   - check: playerEntity.getOwner() equals this EntityCell
   - check: gemEntity.getOwner() is null
5. `StopCell.setentity(mineEntity)` -> expect return `IllegalArgumentException is thrown`
   - check: StopCell.getEntity() remains null
   - check: mineEntity.getOwner() remains null

## 03_board_cell_access — GameBoard cell, row, column, EntityCell and Gem count accessors

- Actor: `TestClient`
- Participants: `GameBoard`, `Position`, `Cell`, `EntityCell`

### `03_board_cell_access-01`

**Branch / Loop Choices:**
- `alt`: target cell at row 0 col 2 is a Wall and therefore not an EntityCell
- `alt`: position with row 0 and col 1 refers to an EntityCell

**Test Steps:**
1. `GameBoard.setNumRows(2)`
   - check: getNumRows() is 2
2. `GameBoard.setNumCols(3)`
   - check: getNumCols() is 3
3. `GameBoard.setBoard(2 by 3 board with Gem at row 0 col 1, Wall at row 0 col 2 and one Gem at row 1 col 0)`
   - check: getBoard() has 2 rows and 3 columns per row
4. `GameBoard.getCell1(0, 1)` -> expect return `Cell at row 0, col 1`
   - check: returned Cell position has row 0 and col 1
   - check: board contents are unchanged
5. `GameBoard.getCell2(position with row 0 and col 1)` -> expect return `the same Cell instance returned by getCell1(0, 1)`
   - check: board contents are unchanged
6. `GameBoard.getEntityCell2(0, 2)` -> expect return `null`
   - check: board contents are unchanged
7. `GameBoard.getEntityCell1(position with row 0 and col 1)` -> expect return `EntityCell at row 0, col 1`
   - check: returned EntityCell getEntity() is the Gem placed at row 0, col 1
8. `GameBoard.getRow(0)` -> expect return `EList of 3 Cells ordered by increasing column`
   - check: returned list size is 3
   - check: elements equal getCell1(0, 0), getCell1(0, 1) and getCell1(0, 2)
   - check: modifying the returned list does not modify the board
9. `GameBoard.getCol(1)` -> expect return `EList of 2 Cells ordered by increasing row`
   - check: returned list size is 2
   - check: elements equal getCell1(0, 1) and getCell1(1, 1)
   - check: modifying the returned list does not modify the board
10. `GameBoard.getNumGems()` -> expect return `2`
   - check: board contents are unchanged

### `03_board_cell_access-02`

**Branch / Loop Choices:**
- `alt`: target cell at row 0 col 1 is an EntityCell holding a Gem
- `alt`: position with row 0 and col 2 refers to a Wall

**Test Steps:**
1. `GameBoard.setNumRows(2)`
   - check: getNumRows() is 2
2. `GameBoard.setNumCols(3)`
   - check: getNumCols() is 3
3. `GameBoard.setBoard(2 by 3 board with Gem at row 0 col 1, Wall at row 0 col 2 and one Gem at row 1 col 0)`
   - check: getBoard() has 2 rows and 3 columns per row
4. `GameBoard.getCell1(0, 1)` -> expect return `Cell at row 0, col 1`
   - check: returned Cell position has row 0 and col 1
   - check: board contents are unchanged
5. `GameBoard.getCell2(position with row 0 and col 1)` -> expect return `the same Cell instance returned by getCell1(0, 1)`
   - check: board contents are unchanged
6. `GameBoard.getEntityCell2(0, 1)` -> expect return `EntityCell at row 0, col 1`
   - check: returned EntityCell getEntity() is the Gem placed at row 0, col 1
7. `GameBoard.getEntityCell1(position with row 0 and col 2)` -> expect return `null`
   - check: board contents are unchanged
8. `GameBoard.getRow(0)` -> expect return `EList of 3 Cells ordered by increasing column`
   - check: returned list size is 3
   - check: elements equal getCell1(0, 0), getCell1(0, 1) and getCell1(0, 2)
   - check: modifying the returned list does not modify the board
9. `GameBoard.getCol(1)` -> expect return `EList of 2 Cells ordered by increasing row`
   - check: returned list size is 2
   - check: elements equal getCell1(0, 1) and getCell1(1, 1)
   - check: modifying the returned list does not modify the board
10. `GameBoard.getNumGems()` -> expect return `2`
   - check: board contents are unchanged

## 04_gamestate_unlimited_lives — Unlimited lives mode queries and life adjustments preserve negative marker

- Actor: `TestClient`
- Participants: `GameState`

### `04_gamestate_unlimited_lives-01`

**Test Steps:**
1. `GameState.setNumLives(-1)`
   - check: getNumLives() is -1
2. `GameState.hasUnlimitedLives()` -> expect return `true`
   - check: state is unchanged
3. `GameState.getnumLives()` -> expect return `Integer.MAX_VALUE`
   - check: hasUnlimitedLives() remains true
4. `GameState.hasLost()` -> expect return `false`
   - check: state is unchanged
5. `GameState.increaseNumLives(2)` -> expect return `-1, the stored raw numLives`
   - check: hasUnlimitedLives() remains true
   - check: getnumLives() is still Integer.MAX_VALUE
6. `GameState.decreaseNumLives(3)` -> expect return `-1, the stored raw numLives`
   - check: hasUnlimitedLives() remains true
   - check: getnumLives() is still Integer.MAX_VALUE
7. `GameState.decrementNumLives()` -> expect return `-1, the stored raw numLives`
   - check: hasUnlimitedLives() remains true
   - check: hasLost() is false

## 05_gamestate_finite_lives — Finite lives adjustments, clamping and loss detection

- Actor: `TestClient`
- Participants: `GameState`

### `05_gamestate_finite_lives-01`

**Branch / Loop Choices:**
- `alt`: decreaseNumLives delta exceeds available finite lives

**Test Steps:**
1. `GameState.setNumLives(2)`
   - check: getNumLives() is 2
   - check: hasUnlimitedLives() is false
2. `GameState.getnumLives()` -> expect return `2`
   - check: state is unchanged
3. `GameState.increaseNumLives(3)` -> expect return `5`
   - check: getNumLives() is 5
   - check: hasLost() is false
4. `GameState.decreaseNumLives(4)` -> expect return `1`
   - check: getNumLives() is 1
   - check: hasLost() is false
5. `GameState.decrementNumLives()` -> expect return `0`
   - check: getNumLives() is 0
   - check: hasLost() is true
   - check: hasUnlimitedLives() is false
6. `GameState.setNumLives(2)`
   - check: getNumLives() is 2
7. `GameState.decreaseNumLives(5)` -> expect return `0`
   - check: getNumLives() is 0
   - check: hasLost() is true
   - check: hasUnlimitedLives() is false

### `05_gamestate_finite_lives-02`

**Branch / Loop Choices:**
- `alt`: finite lives are already zero and decrementNumLives is applied

**Test Steps:**
1. `GameState.setNumLives(2)`
   - check: getNumLives() is 2
   - check: hasUnlimitedLives() is false
2. `GameState.getnumLives()` -> expect return `2`
   - check: state is unchanged
3. `GameState.increaseNumLives(3)` -> expect return `5`
   - check: getNumLives() is 5
   - check: hasLost() is false
4. `GameState.decreaseNumLives(4)` -> expect return `1`
   - check: getNumLives() is 1
   - check: hasLost() is false
5. `GameState.decrementNumLives()` -> expect return `0`
   - check: getNumLives() is 0
   - check: hasLost() is true
   - check: hasUnlimitedLives() is false
6. `GameState.setNumLives(0)`
   - check: getNumLives() is 0
7. `GameState.decrementNumLives()` -> expect return `0`
   - check: getNumLives() is 0
   - check: hasLost() is true

### `05_gamestate_finite_lives-03`

**Branch / Loop Choices:**
- `alt`: finite lives are above zero and decrementNumLives is applied

**Test Steps:**
1. `GameState.setNumLives(2)`
   - check: getNumLives() is 2
   - check: hasUnlimitedLives() is false
2. `GameState.getnumLives()` -> expect return `2`
   - check: state is unchanged
3. `GameState.increaseNumLives(3)` -> expect return `5`
   - check: getNumLives() is 5
   - check: hasLost() is false
4. `GameState.decreaseNumLives(4)` -> expect return `1`
   - check: getNumLives() is 1
   - check: hasLost() is false
5. `GameState.decrementNumLives()` -> expect return `0`
   - check: getNumLives() is 0
   - check: hasLost() is true
   - check: hasUnlimitedLives() is false
6. `GameState.setNumLives(3)`
   - check: getNumLives() is 3
7. `GameState.decrementNumLives()` -> expect return `2`
   - check: getNumLives() is 2
   - check: hasLost() is false

## 06_gamestate_score_and_counters — Move and death counters, score calculation and board view creation

- Actor: `TestClient`
- Participants: `GameState`, `GameBoard`, `MoveStack`, `GameBoardView`

### `06_gamestate_score_and_counters-01`

**Test Steps:**
1. `GameState.setGameBoard(3 by 3 board containing 1 remaining Gem)`
   - check: getGameBoard() is the configured board
   - check: getNumGems() is 1
2. `GameState.setInitialNumOfGems(2)`
   - check: getInitialNumOfGems() is 2
3. `GameState.setMoveStack(moveStack with popCount 1)`
   - check: getMoveStack() is the configured stack
   - check: getMoveStack().getPopCount() is 1
4. `GameState.setNumLives(3)`
   - check: getNumLives() is 3
5. `GameState.incrementNumMoves()` -> expect return `1`
   - check: getNumMoves() is 1
6. `GameState.incrementNumMoves()` -> expect return `2`
   - check: getNumMoves() is 2
7. `GameState.incrementNumDeaths()` -> expect return `1`
   - check: getNumDeaths() is 1
8. `GameState.getNumGems()` -> expect return `1`
   - check: board is unchanged
9. `GameState.getScore()` -> expect return `11, computed as 9 board size plus 10 for one collected Gem minus 2 moves minus 2 for one undo minus 4 for one death`
   - check: game state and board are unchanged
10. `GameState.getGameBoardView()` -> expect return `non-null GameBoardView bound to the same GameBoard`
   - check: returned view getGameBoard() equals getGameBoard()
   - check: GameState and GameBoard are unchanged

## 07_gamestate_win_check — Win detection when remaining Gems reach zero

- Actor: `TestClient`
- Participants: `GameState`, `GameBoard`

### `07_gamestate_win_check-01`

**Branch / Loop Choices:**
- `alt`: board contains no Gems

**Test Steps:**
1. `GameState.setGameBoard(2 by 2 board containing no Gems)`
   - check: getNumGems() is 0
2. `GameState.hasWon()` -> expect return `true`
   - check: state and board remain unchanged

### `07_gamestate_win_check-02`

**Branch / Loop Choices:**
- `alt`: board still contains at least one Gem

**Test Steps:**
1. `GameState.setGameBoard(2 by 2 board containing one Gem)`
   - check: getNumGems() is 1
2. `GameState.hasWon()` -> expect return `false`
   - check: state and board remain unchanged

## 08_move_stack_operations — MoveStack push, peek, pop and emptiness behavior

- Actor: `TestClient`
- Participants: `MoveStack`, `Alive`, `MoveResult`

### `08_move_stack_operations-01`

**Branch / Loop Choices:**
- `loop` (iterations=0): the move stack is not empty

**Test Steps:**
1. `MoveStack.isEmpty()` -> expect return `true`
   - check: getMoves() is empty
   - check: getPopCount() is 0
2. `MoveStack.push(aliveMove1)`
   - check: isEmpty() is false
   - check: getMoves().size() is 1
   - check: getMoves().get(0) equals aliveMove1
   - check: getPopCount() is 0
3. `MoveStack.push(aliveMove2)`
   - check: getMoves().size() is 2
   - check: getMoves().get(1) equals aliveMove2
   - check: getPopCount() is 0
4. `MoveStack.peek()` -> expect return `aliveMove2, the most recently pushed MoveResult`
   - check: getMoves().size() remains 2
   - check: getPopCount() remains 0
5. `MoveStack.pop()` -> expect return `aliveMove2, the removed top element`
   - check: getMoves().size() is 1
   - check: getPopCount() is 1
   - check: getMoves().get(0) equals aliveMove1

### `08_move_stack_operations-02`

**Branch / Loop Choices:**
- `loop` (iterations=1): the move stack is not empty

**Test Steps:**
1. `MoveStack.isEmpty()` -> expect return `true`
   - check: getMoves() is empty
   - check: getPopCount() is 0
2. `MoveStack.push(aliveMove1)`
   - check: isEmpty() is false
   - check: getMoves().size() is 1
   - check: getMoves().get(0) equals aliveMove1
   - check: getPopCount() is 0
3. `MoveStack.push(aliveMove2)`
   - check: getMoves().size() is 2
   - check: getMoves().get(1) equals aliveMove2
   - check: getPopCount() is 0
4. `MoveStack.peek()` -> expect return `aliveMove2, the most recently pushed MoveResult`
   - check: getMoves().size() remains 2
   - check: getPopCount() remains 0
5. `MoveStack.pop()` -> expect return `aliveMove2, the removed top element`
   - check: getMoves().size() is 1
   - check: getPopCount() is 1
   - check: getMoves().get(0) equals aliveMove1
6. `MoveStack.pop()` -> expect return `the most recently pushed remaining MoveResult`
   - check: getMoves().size() decreases by one
   - check: getPopCount() increases by one

## 09_board_controller_make_move — Board sliding outcomes: Invalid, Alive with item collection and Dead with rolled back board

- Actor: `TestClient`
- Participants: `GameBoardController`, `GameBoard`, `Direction`, `MoveResult`, `Alive`, `Dead`, `Invalid`

### `09_board_controller_make_move-01`

**Branch / Loop Choices:**
- `alt`: player slides RIGHT through a Gem at row 0 col 1 and hits a Mine at row 0 col 2

**Test Steps:**
1. `GameBoardController.setGameBoard(1 by 3 board with Player at row 0 col 0, Gem at row 0 col 1 and Mine at row 0 col 2)`
   - check: controller getGameBoard() is the configured board
2. `GameBoardController.makeMove(Direction.RIGHT)` -> expect return `a Dead MoveResult with origPosition row 0 col 0, newPosition row 0 col 0 and minePosition row 0 col 2`
   - check: player remains at row 0 col 0
   - check: the Gem remains at row 0 col 1
   - check: the Mine remains at row 0 col 2
   - check: board cells are otherwise unchanged

### `09_board_controller_make_move-02`

**Branch / Loop Choices:**
- `alt`: player at row 0 col 0 is immediately blocked by a Wall at row 0 col 1 when moving RIGHT

**Test Steps:**
1. `GameBoardController.setGameBoard(1 by 2 board with Player at row 0 col 0 and Wall at row 0 col 1)`
   - check: controller getGameBoard() is the configured board
2. `GameBoardController.makeMove(Direction.RIGHT)` -> expect return `an Invalid MoveResult with newPosition equal to the original player position row 0 col 0`
   - check: player remains at row 0 col 0
   - check: board cells are unchanged

### `09_board_controller_make_move-03`

**Branch / Loop Choices:**
- `alt`: player at row 0 col 0 slides RIGHT into a Gem at row 0 col 1 and stops at the boundary

**Test Steps:**
1. `GameBoardController.setGameBoard(1 by 2 board with Player at row 0 col 0 and Gem at row 0 col 1)`
   - check: controller getGameBoard() is the configured board
2. `GameBoardController.makeMove(Direction.RIGHT)` -> expect return `an Alive MoveResult with origPosition row 0 col 0, newPosition row 0 col 1 and collectedGems containing the position row 0 col 1`
   - check: player now occupies row 0 col 1
   - check: the Gem is removed from row 0 col 1
   - check: collectedExtraLives is empty

### `09_board_controller_make_move-04`

**Branch / Loop Choices:**
- `alt`: player slides RIGHT through an ExtraLife at row 0 col 1 and stops on a StopCell at row 0 col 2

**Test Steps:**
1. `GameBoardController.setGameBoard(1 by 3 board with Player at row 0 col 0, ExtraLife at row 0 col 1 and StopCell at row 0 col 2)`
   - check: controller getGameBoard() is the configured board
2. `GameBoardController.makeMove(Direction.RIGHT)` -> expect return `an Alive MoveResult with origPosition row 0 col 0, newPosition row 0 col 2 and collectedExtraLives containing the position row 0 col 1`
   - check: player now occupies the StopCell at row 0 col 2
   - check: the ExtraLife is removed from row 0 col 1
   - check: collectedGems is empty

## 10_board_controller_undo_move — Undoing an Alive board move restores player position and collected items

- Actor: `TestClient`
- Participants: `GameBoardController`, `GameBoard`, `Direction`, `Alive`, `MoveResult`

### `10_board_controller_undo_move-01`

**Branch / Loop Choices:**
- `alt`: Alive move collected no items

**Test Steps:**
1. `GameBoardController.setGameBoard(1 by 2 board with Player at row 0 col 0 and empty EntityCell at row 0 col 1)`
   - check: controller getGameBoard() is the configured board
2. `GameBoardController.makeMove(Direction.RIGHT)` -> expect return `Alive MoveResult with origPosition row 0 col 0 and newPosition row 0 col 1 and empty collected lists`
   - check: player is at row 0 col 1
3. `GameBoardController.undoMove(previousAliveMove)`
   - check: player is restored to row 0 col 0
   - check: row 0 col 1 has no entity

### `10_board_controller_undo_move-02`

**Branch / Loop Choices:**
- `alt`: Alive move collected a Gem and an ExtraLife

**Test Steps:**
1. `GameBoardController.setGameBoard(1 by 4 board with Player at row 0 col 0, Gem at row 0 col 1, ExtraLife at row 0 col 2 and empty EntityCell at row 0 col 3)`
   - check: controller getGameBoard() is the configured board
2. `GameBoardController.makeMove(Direction.RIGHT)` -> expect return `Alive MoveResult with origPosition row 0 col 0, newPosition row 0 col 3, collectedGems containing row 0 col 1 and collectedExtraLives containing row 0 col 2`
   - check: player is at row 0 col 3
   - check: row 0 col 1 has no entity
   - check: row 0 col 2 has no entity
3. `GameBoardController.undoMove(previousAliveMove)`
   - check: player is restored to row 0 col 0
   - check: a Gem is restored at row 0 col 1
   - check: an ExtraLife is restored at row 0 col 2
   - check: row 0 col 3 has no entity

## 11_game_controller_process_move — GameController move processing updates counters, lives and undo stack per MoveResult type

- Actor: `TestClient`
- Participants: `GameController`, `GameState`, `GameBoard`, `MoveStack`, `Direction`, `MoveResult`

### `11_game_controller_process_move-01`

**Branch / Loop Choices:**
- `alt`: moving LEFT is immediately blocked by the Wall at row 1 col 0

**Test Steps:**
1. `GameBoard.setNumRows(3)`
   - check: getNumRows() is 3
2. `GameBoard.setNumCols(3)`
   - check: getNumCols() is 3
3. `GameBoard.setBoard(3 by 3 board with Player at row 1 col 1, Gem at row 0 col 1, Mine at row 2 col 1 and Walls at row 0 col 0, row 0 col 2, row 1 col 0, row 1 col 2, row 2 col 0, row 2 col 2)`
   - check: a Gem exists at row 0 col 1
   - check: a Mine exists at row 2 col 1
   - check: the Player exists at row 1 col 1
4. `GameState.setGameBoard(configured GameBoard)`
   - check: getGameBoard() is the configured board
5. `GameState.setMoveStack(empty MoveStack)`
   - check: getMoveStack().isEmpty() is true
6. `GameState.setNumLives(3)`
   - check: getNumLives() is 3
7. `GameState.setInitialNumOfGems(1)`
   - check: getInitialNumOfGems() is 1
8. `GameController.setGameState(configured GameState)`
   - check: getGameState() is the configured state
9. `GameController.processMove(Direction.LEFT)` -> expect return `an Invalid MoveResult with newPosition row 1 col 1`
   - check: getNumMoves() is 0
   - check: getNumDeaths() is 0
   - check: getNumLives() is 3
   - check: getMoveStack().isEmpty() is true
   - check: getNumGems() is 1
   - check: player remains at row 1 col 1

### `11_game_controller_process_move-02`

**Branch / Loop Choices:**
- `alt`: moving DOWN slides into the Mine at row 2 col 1

**Test Steps:**
1. `GameBoard.setNumRows(3)`
   - check: getNumRows() is 3
2. `GameBoard.setNumCols(3)`
   - check: getNumCols() is 3
3. `GameBoard.setBoard(3 by 3 board with Player at row 1 col 1, Gem at row 0 col 1, Mine at row 2 col 1 and Walls at row 0 col 0, row 0 col 2, row 1 col 0, row 1 col 2, row 2 col 0, row 2 col 2)`
   - check: a Gem exists at row 0 col 1
   - check: a Mine exists at row 2 col 1
   - check: the Player exists at row 1 col 1
4. `GameState.setGameBoard(configured GameBoard)`
   - check: getGameBoard() is the configured board
5. `GameState.setMoveStack(empty MoveStack)`
   - check: getMoveStack().isEmpty() is true
6. `GameState.setNumLives(3)`
   - check: getNumLives() is 3
7. `GameState.setInitialNumOfGems(1)`
   - check: getInitialNumOfGems() is 1
8. `GameController.setGameState(configured GameState)`
   - check: getGameState() is the configured state
9. `GameController.processMove(Direction.DOWN)` -> expect return `a Dead MoveResult with minePosition row 2 col 1 and newPosition row 1 col 1`
   - check: getNumMoves() is 1
   - check: getNumDeaths() is 1
   - check: getNumLives() is 2
   - check: getMoveStack().isEmpty() is true
   - check: getNumGems() is 1
   - check: player remains at row 1 col 1

### `11_game_controller_process_move-03`

**Branch / Loop Choices:**
- `alt`: moving UP slides into the Gem at row 0 col 1 and stops at the board boundary before any Wall

**Test Steps:**
1. `GameBoard.setNumRows(3)`
   - check: getNumRows() is 3
2. `GameBoard.setNumCols(3)`
   - check: getNumCols() is 3
3. `GameBoard.setBoard(3 by 3 board with Player at row 1 col 1, Gem at row 0 col 1, Mine at row 2 col 1 and Walls at row 0 col 0, row 0 col 2, row 1 col 0, row 1 col 2, row 2 col 0, row 2 col 2)`
   - check: a Gem exists at row 0 col 1
   - check: a Mine exists at row 2 col 1
   - check: the Player exists at row 1 col 1
4. `GameState.setGameBoard(configured GameBoard)`
   - check: getGameBoard() is the configured board
5. `GameState.setMoveStack(empty MoveStack)`
   - check: getMoveStack().isEmpty() is true
6. `GameState.setNumLives(3)`
   - check: getNumLives() is 3
7. `GameState.setInitialNumOfGems(1)`
   - check: getInitialNumOfGems() is 1
8. `GameController.setGameState(configured GameState)`
   - check: getGameState() is the configured state
9. `GameController.processMove(Direction.UP)` -> expect return `an Alive MoveResult with newPosition row 0 col 1`
   - check: getNumMoves() is 1
   - check: getNumDeaths() is 0
   - check: getNumLives() is 3
   - check: getMoveStack().getMoves().size() is 1
   - check: getMoveStack().getMoves().get(0) is the returned Alive MoveResult
   - check: getMoveStack().getPopCount() is 0
   - check: getNumGems() is 0
   - check: player is at row 0 col 1

## 12_game_controller_extra_life — Collecting an ExtraLife on an Alive move adjusts finite lives but not unlimited lives

- Actor: `TestClient`
- Participants: `GameController`, `GameState`, `GameBoard`, `MoveStack`, `Direction`, `Alive`

### `12_game_controller_extra_life-01`

**Branch / Loop Choices:**
- `alt`: game is in finite-lives mode with numLives set to 2

**Test Steps:**
1. `GameBoard.setNumRows(1)`
   - check: getNumRows() is 1
2. `GameBoard.setNumCols(2)`
   - check: getNumCols() is 2
3. `GameBoard.setBoard(1 by 2 board with Player at row 0 col 0 and ExtraLife at row 0 col 1)`
   - check: a Player exists at row 0 col 0
   - check: an ExtraLife exists at row 0 col 1
4. `GameState.setGameBoard(configured GameBoard)`
   - check: getGameBoard() is the configured board
5. `GameState.setMoveStack(empty MoveStack)`
   - check: getMoveStack().isEmpty() is true
6. `GameState.setNumLives(2)`
   - check: getNumLives() is 2
   - check: hasUnlimitedLives() is false
7. `GameController.setGameState(configured GameState)`
   - check: getGameState() is the configured state
8. `GameController.processMove(Direction.RIGHT)` -> expect return `an Alive MoveResult with newPosition row 0 col 1 and collectedExtraLives containing row 0 col 1`
   - check: getNumMoves() is 1
   - check: getNumDeaths() is 0
   - check: getNumLives() is 3
   - check: getnumLives() is 3
   - check: hasUnlimitedLives() is false
   - check: the ExtraLife is removed from row 0 col 1
   - check: getMoveStack().getMoves().size() is 1

### `12_game_controller_extra_life-02`

**Branch / Loop Choices:**
- `alt`: game is in unlimited-lives mode with numLives set to -1

**Test Steps:**
1. `GameBoard.setNumRows(1)`
   - check: getNumRows() is 1
2. `GameBoard.setNumCols(2)`
   - check: getNumCols() is 2
3. `GameBoard.setBoard(1 by 2 board with Player at row 0 col 0 and ExtraLife at row 0 col 1)`
   - check: a Player exists at row 0 col 0
   - check: an ExtraLife exists at row 0 col 1
4. `GameState.setGameBoard(configured GameBoard)`
   - check: getGameBoard() is the configured board
5. `GameState.setMoveStack(empty MoveStack)`
   - check: getMoveStack().isEmpty() is true
6. `GameState.setNumLives(-1)`
   - check: getNumLives() is -1
   - check: hasUnlimitedLives() is true
7. `GameController.setGameState(configured GameState)`
   - check: getGameState() is the configured state
8. `GameController.processMove(Direction.RIGHT)` -> expect return `an Alive MoveResult with newPosition row 0 col 1 and collectedExtraLives containing row 0 col 1`
   - check: getNumMoves() is 1
   - check: getNumDeaths() is 0
   - check: getNumLives() is -1
   - check: hasUnlimitedLives() is true
   - check: getnumLives() is Integer.MAX_VALUE
   - check: the ExtraLife is removed from row 0 col 1
   - check: getMoveStack().getMoves().size() is 1

## 13_game_controller_process_undo — Undo restores board items and reverses life gains while preserving move count

- Actor: `TestClient`
- Participants: `GameController`, `GameState`, `GameBoard`, `MoveStack`, `Direction`, `Alive`

### `13_game_controller_process_undo-01`

**Branch / Loop Choices:**
- `alt`: one Alive move collected a Gem and an ExtraLife in finite-lives mode

**Test Steps:**
1. `GameBoard.setNumRows(1)`
   - check: getNumRows() is 1
2. `GameBoard.setNumCols(3)`
   - check: getNumCols() is 3
3. `GameBoard.setBoard(1 by 3 board with Player at row 0 col 0, Gem at row 0 col 1 and ExtraLife at row 0 col 2)`
   - check: a Player exists at row 0 col 0
   - check: a Gem exists at row 0 col 1
   - check: an ExtraLife exists at row 0 col 2
4. `GameState.setGameBoard(configured GameBoard)`
   - check: getGameBoard() is the configured board
5. `GameState.setMoveStack(empty MoveStack)`
   - check: getMoveStack().isEmpty() is true
6. `GameState.setNumLives(2)`
   - check: getNumLives() is 2
7. `GameController.setGameState(configured GameState)`
   - check: getGameState() is the configured state
8. `GameController.processMove(Direction.RIGHT)` -> expect return `Alive MoveResult with newPosition row 0 col 2, collectedGems containing row 0 col 1 and collectedExtraLives containing row 0 col 2`
   - check: getNumMoves() is 1
   - check: getNumLives() is 3
   - check: getMoveStack().getMoves().size() is 1
   - check: player is at row 0 col 2
   - check: row 0 col 1 has no entity
   - check: the ExtraLife is removed from row 0 col 2
9. `GameController.processUndo()` -> expect return `true`
   - check: getMoveStack().getPopCount() is 1
   - check: getMoveStack().isEmpty() is true
   - check: getNumMoves() is 1
   - check: getNumLives() is 2
   - check: getNumDeaths() is 0
   - check: player is restored to row 0 col 0
   - check: a Gem is restored at row 0 col 1
   - check: an ExtraLife is restored at row 0 col 2
10. `GameController.processUndo()` -> expect return `false`
   - check: getMoveStack().getPopCount() is 1
   - check: getNumMoves() is 1
   - check: getNumLives() is 2
   - check: player remains at row 0 col 0
   - check: the Gem remains at row 0 col 1
   - check: the ExtraLife remains at row 0 col 2

### `13_game_controller_process_undo-02`

**Branch / Loop Choices:**
- `alt`: one Alive move collected an ExtraLife in unlimited-lives mode

**Test Steps:**
1. `GameBoard.setNumRows(1)`
   - check: getNumRows() is 1
2. `GameBoard.setNumCols(2)`
   - check: getNumCols() is 2
3. `GameBoard.setBoard(1 by 2 board with Player at row 0 col 0 and ExtraLife at row 0 col 1)`
   - check: a Player exists at row 0 col 0
   - check: an ExtraLife exists at row 0 col 1
4. `GameState.setGameBoard(configured GameBoard)`
   - check: getGameBoard() is the configured board
5. `GameState.setMoveStack(empty MoveStack)`
   - check: getMoveStack().isEmpty() is true
6. `GameState.setNumLives(-1)`
   - check: getNumLives() is -1
   - check: hasUnlimitedLives() is true
7. `GameController.setGameState(configured GameState)`
   - check: getGameState() is the configured state
8. `GameController.processMove(Direction.RIGHT)` -> expect return `Alive MoveResult with newPosition row 0 col 1 and collectedExtraLives containing row 0 col 1`
   - check: getNumMoves() is 1
   - check: getNumLives() is -1
   - check: hasUnlimitedLives() is true
   - check: getMoveStack().getMoves().size() is 1
   - check: player is at row 0 col 1
9. `GameController.processUndo()` -> expect return `true`
   - check: getMoveStack().getPopCount() is 1
   - check: getMoveStack().isEmpty() is true
   - check: getNumMoves() is 1
   - check: getNumLives() is -1
   - check: hasUnlimitedLives() is true
   - check: getnumLives() is Integer.MAX_VALUE
   - check: player is restored to row 0 col 0
   - check: an ExtraLife is restored at row 0 col 1

### `13_game_controller_process_undo-03`

**Branch / Loop Choices:**
- `alt`: move stack is empty

**Test Steps:**
1. `GameBoard.setNumRows(1)`
   - check: getNumRows() is 1
2. `GameBoard.setNumCols(2)`
   - check: getNumCols() is 2
3. `GameBoard.setBoard(1 by 2 board with Player at row 0 col 0 and Gem at row 0 col 1)`
   - check: a Player exists at row 0 col 0
   - check: a Gem exists at row 0 col 1
4. `GameState.setGameBoard(configured GameBoard)`
   - check: getGameBoard() is the configured board
5. `GameState.setMoveStack(empty MoveStack)`
   - check: getMoveStack().isEmpty() is true
6. `GameState.setNumLives(3)`
   - check: getNumLives() is 3
7. `GameController.setGameState(configured GameState)`
   - check: getGameState() is the configured state
8. `GameController.processUndo()` -> expect return `false`
   - check: getMoveStack().getPopCount() is 0
   - check: getNumMoves() is 0
   - check: getNumLives() is 3
   - check: player remains at row 0 col 0
   - check: the Gem remains at row 0 col 1

