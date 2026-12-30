# GraphWalker Test Plan

- Engine: `GraphWalker 4.3.3`
- Generator: `quick_random(edge_coverage(100)) + a_star(reached_vertex(v_start))`
- Seed: `42`

## Summary

| Scenario | Vertices | Edges | Edge Coverage | Test Cases | Time (ms) |
| --- | ---: | ---: | ---: | ---: | ---: |
| `01_position_offset_unbounded` | 8 | 9 | 100% (9/9) | 2 | 730 |
| `02_position_offset_bounded_by_delta` | 9 | 11 | 100% (11/11) | 3 | 26 |
| `03_position_offset_bounded_by_object` | 7 | 8 | 100% (8/8) | 2 | 29 |
| `04_entity_owner_setter` | 9 | 11 | 100% (11/11) | 3 | 25 |
| `05_entitycell_setentity` | 9 | 11 | 100% (11/11) | 3 | 28 |
| `06_stopcell_setentity` | 10 | 12 | 100% (12/12) | 3 | 18 |
| `07_gameboard_row_and_column` | 4 | 4 | 100% (4/4) | 1 | 19 |
| `08_gameboard_cell_lookup` | 11 | 13 | 100% (13/13) | 3 | 23 |
| `09_gameboard_entitycell_and_gems` | 10 | 12 | 100% (12/12) | 3 | 19 |
| `10_gamestate_win_check` | 7 | 8 | 100% (8/8) | 2 | 16 |
| `11_gamestate_lose_check` | 9 | 11 | 100% (11/11) | 3 | 12 |
| `12_gamestate_score` | 7 | 8 | 100% (8/8) | 2 | 16 |
| `13_gamestate_lives_and_unlimited` | 16 | 17 | 100% (17/17) | 2 | 17 |
| `14_gamestate_move_and_death_counters` | 6 | 7 | 100% (7/7) | 2 | 16 |
| `15_gamestate_gems_and_board_view` | 4 | 4 | 100% (4/4) | 1 | 20 |
| `16_movestack_lifecycle` | 14 | 15 | 100% (15/15) | 2 | 17 |
| `18_board_controller_make_move` | 11 | 14 | 100% (14/14) | 4 | 13 |
| `19_board_controller_undo_move` | 9 | 10 | 100% (10/10) | 2 | 11 |
| `20_gamecontroller_process_move` | 11 | 14 | 100% (14/14) | 4 | 10 |
| `21_gamecontroller_process_undo` | 11 | 13 | 100% (13/13) | 3 | 9 |
| **Total** | | | | **50** | |

## 01_position_offset_unbounded — Position unbounded offset computations

- Actor: `TestClient`
- Participants: `Position`, `PositionOffset`

### `01_position_offset_unbounded-01`

**Branch / Loop Choices:**
- `alt`: row and column deltas are positive

**Test Steps:**
1. `Position.offsetBy1(1, 2)` -> expect return `new Position`
   - check: returned Position has row 3 and col 5
   - check: original Position remains row 2 and col 3
2. `Position.offsetBy2(offset)` -> expect return `new Position`
   - check: returned Position has row 3 and col 2
   - check: offset remains dRow 1 and dCol -1
   - check: original Position remains row 2 and col 3

### `01_position_offset_unbounded-02`

**Branch / Loop Choices:**
- `alt`: row and column deltas are negative

**Test Steps:**
1. `Position.offsetBy1(-5, -7)` -> expect return `new Position`
   - check: returned Position has row -3 and col -4
   - check: original Position remains row 2 and col 3
2. `Position.offsetBy2(offset)` -> expect return `new Position`
   - check: returned Position has row 3 and col 2
   - check: offset remains dRow 1 and dCol -1
   - check: original Position remains row 2 and col 3

## 02_position_offset_bounded_by_delta — Position bounded offset by row and column deltas

- Actor: `TestClient`
- Participants: `Position`

### `02_position_offset_bounded_by_delta-01`

**Branch / Loop Choices:**
- `alt`: shifted coordinates stay inside the board

**Test Steps:**
1. `Position.offsetByOrNull1(-2, -2, 3, 4)` -> expect return `in-bounds Position`
   - check: returns a non-null Position with row 0 and col 1
   - check: original Position remains row 2 and col 3

### `02_position_offset_bounded_by_delta-02`

**Branch / Loop Choices:**
- `alt`: shifted column is outside the board

**Test Steps:**
1. `Position.offsetByOrNull1(0, 1, 3, 4)` -> expect return `null`
   - check: returns null when column exceeds numCols minus one
   - check: original Position remains row 2 and col 3

### `02_position_offset_bounded_by_delta-03`

**Branch / Loop Choices:**
- `alt`: shifted row is negative

**Test Steps:**
1. `Position.offsetByOrNull1(-5, 0, 3, 4)` -> expect return `null`
   - check: returns null when row is below zero
   - check: original Position remains row 2 and col 3

## 03_position_offset_bounded_by_object — Position bounded offset by PositionOffset object

- Actor: `TestClient`
- Participants: `Position`, `PositionOffset`

### `03_position_offset_bounded_by_object-01`

**Branch / Loop Choices:**
- `alt`: offset result falls outside the board

**Test Steps:**
1. `Position.offsetByOrNull2(outOfBoundsOffset, 3, 4)` -> expect return `null`
   - check: returns null when shifted row is 3 for numRows 3
   - check: offset remains unchanged
   - check: original Position remains row 2 and col 3

### `03_position_offset_bounded_by_object-02`

**Branch / Loop Choices:**
- `alt`: offset result stays inside the board

**Test Steps:**
1. `Position.offsetByOrNull2(inBoundsOffset, 3, 4)` -> expect return `in-bounds Position`
   - check: returns a non-null Position with row 1 and col 1
   - check: offset remains unchanged
   - check: original Position remains row 2 and col 3

## 04_entity_owner_setter — Entity owner assignment and clearing

- Actor: `TestClient`
- Participants: `Entity`, `EntityCell`

### `04_entity_owner_setter-01`

**Branch / Loop Choices:**
- `alt`: entity currently has no owner

**Test Steps:**
1. `Entity.setowner(cellA)` -> expect return `null`
   - check: returns null as the previous owner
   - check: entity.getOwner() is cellA

### `04_entity_owner_setter-02`

**Branch / Loop Choices:**
- `alt`: entity is currently owned by cellA and owner is reassigned

**Test Steps:**
1. `Entity.setowner(cellB)` -> expect return `cellA`
   - check: returns cellA as the previous owner
   - check: entity.getOwner() is cellB

### `04_entity_owner_setter-03`

**Branch / Loop Choices:**
- `alt`: entity is currently owned by cellA and owner is cleared

**Test Steps:**
1. `Entity.setowner(null)` -> expect return `cellA`
   - check: returns cellA as the previous owner
   - check: entity.getOwner() is null

## 05_entitycell_setentity — EntityCell entity replacement and ownership maintenance

- Actor: `TestClient`
- Participants: `EntityCell`, `Entity`

### `05_entitycell_setentity-01`

**Branch / Loop Choices:**
- `alt`: cell holds oldEntity and receives a new unowned entity

**Test Steps:**
1. `EntityCell.setentity(newEntity)` -> expect return `oldEntity`
   - check: returns the previously held oldEntity
   - check: cell.getEntity() is newEntity
   - check: newEntity.getOwner() is cell
   - check: oldEntity.getOwner() is not cell

### `05_entitycell_setentity-02`

**Branch / Loop Choices:**
- `alt`: cell holds oldEntity and receives null

**Test Steps:**
1. `EntityCell.setentity(null)` -> expect return `oldEntity`
   - check: returns the previously held oldEntity
   - check: cell.getEntity() is null
   - check: oldEntity.getOwner() is not cell

### `05_entitycell_setentity-03`

**Branch / Loop Choices:**
- `alt`: cell holds oldEntity and receives the same entity

**Test Steps:**
1. `EntityCell.setentity(oldEntity)` -> expect return `oldEntity`
   - check: returns oldEntity
   - check: cell.getEntity() is oldEntity
   - check: oldEntity.getOwner() is cell

## 06_stopcell_setentity — StopCell setentity enforces Player-only contents

- Actor: `TestClient`
- Participants: `StopCell`, `Player`, `Gem`

### `06_stopcell_setentity-01`

**Branch / Loop Choices:**
- `alt`: stop cell holds a Player and receives null

**Test Steps:**
1. `StopCell.setentity(null)` -> expect return `player`
   - check: returns the previously held player
   - check: stopCell.getEntity() is null
   - check: player.getOwner() is not stopCell

### `06_stopcell_setentity-02`

**Branch / Loop Choices:**
- `alt`: stop cell is empty and receives a Player

**Test Steps:**
1. `StopCell.setentity(player)` -> expect return `null`
   - check: returns null as the previous entity
   - check: stopCell.getEntity() is player
   - check: player.getOwner() is stopCell

### `06_stopcell_setentity-03`

**Branch / Loop Choices:**
- `alt`: stop cell receives a non-Player entity

**Test Steps:**
1. `StopCell.setentity(gem)`
   - check: throws IllegalArgumentException
   - check: stopCell.getEntity() remains null

## 07_gameboard_row_and_column — GameBoard row and column projection

- Actor: `TestClient`
- Participants: `GameBoard`

### `07_gameboard_row_and_column-01`

**Test Steps:**
1. `GameBoard.getRow(0)` -> expect return `EList of cells`
   - check: returned list size equals numCols 4
   - check: elements are cells at row 0 columns 0 through 3 in order
   - check: board remains unchanged
2. `GameBoard.getCol(1)` -> expect return `EList of cells`
   - check: returned list size equals numRows 3
   - check: elements are cells at rows 0 through 2 column 1 in order
   - check: board remains unchanged

## 08_gameboard_cell_lookup — GameBoard cell and EntityCell lookup by coordinates and Position

- Actor: `TestClient`
- Participants: `GameBoard`, `Position`

### `08_gameboard_cell_lookup-01`

**Branch / Loop Choices:**
- `alt`: target cell is a Wall

**Test Steps:**
1. `GameBoard.getCell1(1, 1)` -> expect return `Cell`
   - check: returns the cell located at row 1 col 1
2. `GameBoard.getCell2(position11)` -> expect return `Cell`
   - check: returns the same cell as getCell1(1, 1)
3. `GameBoard.getEntityCell2(0, 0)` -> expect return `null`
   - check: returns null for a non-EntityCell Wall
   - check: board remains unchanged

### `08_gameboard_cell_lookup-02`

**Branch / Loop Choices:**
- `alt`: target cell is an EntityCell inside the board

**Test Steps:**
1. `GameBoard.getCell1(1, 1)` -> expect return `Cell`
   - check: returns the cell located at row 1 col 1
2. `GameBoard.getCell2(position11)` -> expect return `Cell`
   - check: returns the same cell as getCell1(1, 1)
3. `GameBoard.getEntityCell2(1, 1)` -> expect return `EntityCell`
   - check: returns the EntityCell at row 1 col 1
   - check: returned instance equals getCell1(1, 1)

### `08_gameboard_cell_lookup-03`

**Branch / Loop Choices:**
- `alt`: coordinates are outside the board

**Test Steps:**
1. `GameBoard.getCell1(1, 1)` -> expect return `Cell`
   - check: returns the cell located at row 1 col 1
2. `GameBoard.getCell2(position11)` -> expect return `Cell`
   - check: returns the same cell as getCell1(1, 1)
3. `GameBoard.getEntityCell2(-1, 5)` -> expect return `null`
   - check: returns null for out-of-range coordinates
   - check: board remains unchanged

## 09_gameboard_entitycell_and_gems — GameBoard EntityCell lookup by Position and gem counting

- Actor: `TestClient`
- Participants: `GameBoard`, `Position`

### `09_gameboard_entitycell_and_gems-01`

**Branch / Loop Choices:**
- `alt`: Position points to a Wall

**Test Steps:**
1. `GameBoard.getNumGems()` -> expect return `2`
   - check: returns the number of Gem entities currently on the board
2. `GameBoard.getEntityCell1(position00)` -> expect return `null`
   - check: returns null for a non-EntityCell Wall

### `09_gameboard_entitycell_and_gems-02`

**Branch / Loop Choices:**
- `alt`: Position points to an EntityCell inside the board

**Test Steps:**
1. `GameBoard.getNumGems()` -> expect return `2`
   - check: returns the number of Gem entities currently on the board
2. `GameBoard.getEntityCell1(position01)` -> expect return `EntityCell`
   - check: returns the EntityCell at row 0 col 1

### `09_gameboard_entitycell_and_gems-03`

**Branch / Loop Choices:**
- `alt`: Position is outside the board

**Test Steps:**
1. `GameBoard.getNumGems()` -> expect return `2`
   - check: returns the number of Gem entities currently on the board
2. `GameBoard.getEntityCell1(positionOutOfBounds)` -> expect return `null`
   - check: returns null when row and col are outside board bounds

## 10_gamestate_win_check — GameState hasWon gem completion check

- Actor: `TestClient`
- Participants: `GameState`

### `10_gamestate_win_check-01`

**Branch / Loop Choices:**
- `alt`: board still contains at least one Gem

**Test Steps:**
1. `GameState.hasWon()` -> expect return `false`
   - check: returns false when GameBoard.getNumGems() is greater than zero
   - check: state remains unchanged

### `10_gamestate_win_check-02`

**Branch / Loop Choices:**
- `alt`: board has no Gems remaining

**Test Steps:**
1. `GameState.hasWon()` -> expect return `true`
   - check: returns true when GameBoard.getNumGems() is zero
   - check: state remains unchanged

## 11_gamestate_lose_check — GameState hasLost finite and unlimited lives checks

- Actor: `TestClient`
- Participants: `GameState`

### `11_gamestate_lose_check-01`

**Branch / Loop Choices:**
- `alt`: finite lives have reached zero

**Test Steps:**
1. `GameState.hasLost()` -> expect return `true`
   - check: returns true when raw numLives is 0
   - check: state remains unchanged

### `11_gamestate_lose_check-02`

**Branch / Loop Choices:**
- `alt`: finite lives remain positive

**Test Steps:**
1. `GameState.hasLost()` -> expect return `false`
   - check: returns false when raw numLives is 3
   - check: state remains unchanged

### `11_gamestate_lose_check-03`

**Branch / Loop Choices:**
- `alt`: lives are unlimited with negative raw numLives

**Test Steps:**
1. `GameState.hasLost()` -> expect return `false`
   - check: returns false when raw numLives is -1
   - check: state remains unchanged

## 12_gamestate_score — GameState score computation with penalties

- Actor: `TestClient`
- Participants: `GameState`

### `12_gamestate_score-01`

**Branch / Loop Choices:**
- `alt`: state has one collected gem, three moves, two undos and one death

**Test Steps:**
1. `GameState.getScore()` -> expect return `11`
   - check: returns 12 plus 10 minus 3 minus 4 minus 4 equal to 11
   - check: state remains unchanged

### `12_gamestate_score-02`

**Branch / Loop Choices:**
- `alt`: fresh game state with no moves, deaths, undos or collected gems

**Test Steps:**
1. `GameState.getScore()` -> expect return `12`
   - check: returns 12 for a 3 by 4 board with no penalties
   - check: state remains unchanged

## 13_gamestate_lives_and_unlimited — GameState lives updates in finite and unlimited modes

- Actor: `TestClient`
- Participants: `GameState`

### `13_gamestate_lives_and_unlimited-01`

**Branch / Loop Choices:**
- `alt`: raw numLives is positive finite mode

**Test Steps:**
1. `GameState.increaseNumLives(2)` -> expect return `5`
   - check: raw numLives becomes 5
2. `GameState.hasUnlimitedLives()` -> expect return `false`
   - check: returns false in finite mode
3. `GameState.getnumLives()` -> expect return `5`
   - check: returns the finite life count 5
4. `GameState.decreaseNumLives(2)` -> expect return `3`
   - check: raw numLives becomes 3
5. `GameState.decrementNumLives()` -> expect return `2`
   - check: raw numLives becomes 2
6. `GameState.decreaseNumLives(10)` -> expect return `0`
   - check: raw numLives is clamped at 0 and never becomes negative

### `13_gamestate_lives_and_unlimited-02`

**Branch / Loop Choices:**
- `alt`: raw numLives is negative unlimited mode

**Test Steps:**
1. `GameState.increaseNumLives(2)` -> expect return `-1`
   - check: raw numLives remains -1
2. `GameState.decreaseNumLives(2)` -> expect return `-1`
   - check: raw numLives remains -1
3. `GameState.decrementNumLives()` -> expect return `-1`
   - check: raw numLives remains -1
4. `GameState.hasUnlimitedLives()` -> expect return `true`
   - check: returns true in unlimited mode
5. `GameState.getnumLives()` -> expect return `2147483647`
   - check: returns Integer.MAX_VALUE for unlimited lives

## 14_gamestate_move_and_death_counters — GameState move counter loop and death counter increment

- Actor: `TestClient`
- Participants: `GameState`

### `14_gamestate_move_and_death_counters-01`

**Branch / Loop Choices:**
- `loop` (iterations=0): perform one additional move increment

**Test Steps:**
1. `GameState.incrementNumDeaths()` -> expect return `1`
   - check: GameState.getNumDeaths() becomes 1
   - check: numMoves is unchanged by death increment

### `14_gamestate_move_and_death_counters-02`

**Branch / Loop Choices:**
- `loop` (iterations=1): perform one additional move increment

**Test Steps:**
1. `GameState.incrementNumMoves()` -> expect return `incremented move count`
   - check: returned value equals previous numMoves plus one
   - check: GameState.getNumMoves() equals the returned value
2. `GameState.incrementNumDeaths()` -> expect return `1`
   - check: GameState.getNumDeaths() becomes 1
   - check: numMoves is unchanged by death increment

## 15_gamestate_gems_and_board_view — GameState gem count and board view accessor

- Actor: `TestClient`
- Participants: `GameState`, `GameBoardView`

### `15_gamestate_gems_and_board_view-01`

**Test Steps:**
1. `GameState.getNumGems()` -> expect return `2`
   - check: returns the current Gem count from GameBoard.getNumGems()
2. `GameState.getGameBoardView()` -> expect return `GameBoardView`
   - check: returns a non-null GameBoardView
   - check: view.getGameBoard() is the same instance as gameState.getGameBoard()
   - check: GameState remains unchanged

## 16_movestack_lifecycle — MoveStack push, peek, pop and emptiness checks

- Actor: `TestClient`
- Participants: `MoveStack`, `Alive`

### `16_movestack_lifecycle-01`

**Branch / Loop Choices:**
- `alt`: stack is initially empty

**Test Steps:**
1. `MoveStack.isEmpty()` -> expect return `true`
   - check: returns true for an empty stack
   - check: popCount remains 0
2. `MoveStack.push(move1)`
   - check: stack size becomes 1
   - check: popCount remains 0
3. `MoveStack.peek()` -> expect return `move1`
   - check: returns move1
   - check: stack size remains 1
   - check: popCount remains 0
4. `MoveStack.pop()` -> expect return `move1`
   - check: returns move1
   - check: stack size becomes 0
   - check: popCount becomes 1
5. `MoveStack.isEmpty()` -> expect return `true`
   - check: returns true after the only move is removed

### `16_movestack_lifecycle-02`

**Branch / Loop Choices:**
- `alt`: stack already contains one alive move

**Test Steps:**
1. `MoveStack.push(move2)`
   - check: stack size becomes 2
   - check: top element is move2
   - check: popCount remains unchanged
2. `MoveStack.peek()` -> expect return `move2`
   - check: returns move2
   - check: stack size remains 2
3. `MoveStack.pop()` -> expect return `move2`
   - check: returns move2
   - check: stack size becomes 1
   - check: remaining top element is move1
   - check: popCount increases by one
4. `MoveStack.isEmpty()` -> expect return `false`
   - check: returns false while one move remains

## 18_board_controller_make_move — GameBoardController inertial slide outcomes

- Actor: `TestClient`
- Participants: `GameBoardController`, `GameBoard`, `Direction`

### `18_board_controller_make_move-01`

**Branch / Loop Choices:**
- `alt`: player is immediately blocked by a Wall

**Test Steps:**
1. `GameBoardController.makeMove(UP)` -> expect return `Invalid result`
   - check: result is an Invalid instance
   - check: result.getNewPosition() equals the player original position
   - check: player remains at the original cell
   - check: board contents remain unchanged

### `18_board_controller_make_move-02`

**Branch / Loop Choices:**
- `alt`: player slides and collects a Gem before stopping

**Test Steps:**
1. `GameBoardController.makeMove(RIGHT)` -> expect return `Alive result`
   - check: result is an Alive instance
   - check: result.getOrigPosition() equals the player original position
   - check: result.getNewPosition() equals the stopping position
   - check: result.getCollectedGems() contains the gem position
   - check: result.getCollectedExtraLives() is empty
   - check: the gem is removed from its cell
   - check: player is moved to newPosition

### `18_board_controller_make_move-03`

**Branch / Loop Choices:**
- `alt`: player hits a Mine during the slide

**Test Steps:**
1. `GameBoardController.makeMove(RIGHT)` -> expect return `Dead result`
   - check: result is a Dead instance
   - check: result.getNewPosition() equals the player original position
   - check: result.getOrigPosition() equals the player original position
   - check: result.getMinePosition() equals the mine position
   - check: gem passed before the mine remains on the board
   - check: player remains at the original cell

### `18_board_controller_make_move-04`

**Branch / Loop Choices:**
- `alt`: player slides and collects an ExtraLife then stops on a StopCell

**Test Steps:**
1. `GameBoardController.makeMove(DOWN)` -> expect return `Alive result`
   - check: result is an Alive instance
   - check: result.getCollectedExtraLives() contains the extra life position
   - check: result.getCollectedGems() is empty
   - check: the extra life entity is removed from its cell
   - check: result.getNewPosition() equals the StopCell position
   - check: player is moved to the StopCell

## 19_board_controller_undo_move — GameBoardController undo restores player and collected entities

- Actor: `TestClient`
- Participants: `GameBoardController`, `GameBoard`, `Direction`

### `19_board_controller_undo_move-01`

**Branch / Loop Choices:**
- `alt`: alive move collected a Gem

**Test Steps:**
1. `GameBoardController.makeMove(RIGHT)` -> expect return `Alive result`
   - check: result is an Alive instance
   - check: result.getCollectedGems() contains the gem position
2. `GameBoardController.undoMove(aliveResult)`
   - check: player returns to aliveResult.getOrigPosition()
   - check: the previous player cell is vacated
   - check: the collected gem is restored at its recorded position
   - check: no other cells change

### `19_board_controller_undo_move-02`

**Branch / Loop Choices:**
- `alt`: alive move collected an ExtraLife and stopped on a StopCell

**Test Steps:**
1. `GameBoardController.makeMove(DOWN)` -> expect return `Alive result`
   - check: result is an Alive instance
   - check: result.getCollectedExtraLives() contains the extra life position
2. `GameBoardController.undoMove(aliveResult)`
   - check: player returns to aliveResult.getOrigPosition()
   - check: the StopCell is empty again
   - check: the collected extra life is restored at its recorded position
   - check: no other cells change

## 20_gamecontroller_process_move — GameController processMove updates counters lives and move stack

- Actor: `TestClient`
- Participants: `GameController`, `GameState`, `GameBoard`, `Direction`

### `20_gamecontroller_process_move-01`

**Branch / Loop Choices:**
- `alt`: move is Invalid because player is immediately blocked

**Test Steps:**
1. `GameController.processMove(UP)` -> expect return `Invalid result`
   - check: result is an Invalid instance
   - check: result.getNewPosition() equals the player original position
   - check: numMoves is unchanged
   - check: numDeaths is unchanged
   - check: raw numLives is unchanged
   - check: moveStack remains empty
   - check: player remains at the original cell

### `20_gamecontroller_process_move-02`

**Branch / Loop Choices:**
- `alt`: alive move in finite lives mode collects an ExtraLife

**Test Steps:**
1. `GameController.processMove(RIGHT)` -> expect return `Alive result`
   - check: result is an Alive instance
   - check: numMoves is incremented by 1
   - check: raw numLives is increased by the collected extra life count
   - check: moveStack contains the returned Alive result
   - check: the extra life is removed from the board
   - check: player is moved to the final position

### `20_gamecontroller_process_move-03`

**Branch / Loop Choices:**
- `alt`: dead move in finite lives mode hits a Mine

**Test Steps:**
1. `GameController.processMove(RIGHT)` -> expect return `Dead result`
   - check: result is a Dead instance
   - check: result.getMinePosition() equals the mine position
   - check: numMoves is incremented by 1
   - check: numDeaths is incremented by 1
   - check: raw numLives is decreased by 1
   - check: moveStack remains empty
   - check: board contents remain unchanged

### `20_gamecontroller_process_move-04`

**Branch / Loop Choices:**
- `alt`: alive move in unlimited lives mode collects an ExtraLife

**Test Steps:**
1. `GameController.processMove(RIGHT)` -> expect return `Alive result`
   - check: result is an Alive instance
   - check: numMoves is incremented by 1
   - check: raw numLives remains negative and unchanged
   - check: moveStack contains the returned Alive result
   - check: the extra life is removed from the board

## 21_gamecontroller_process_undo — GameController processUndo restores latest alive move or reports none

- Actor: `TestClient`
- Participants: `GameController`, `GameState`, `MoveStack`, `Direction`

### `21_gamecontroller_process_undo-01`

**Branch / Loop Choices:**
- `alt`: move stack has an alive move that collected a Gem in finite lives mode

**Test Steps:**
1. `GameController.processMove(RIGHT)` -> expect return `Alive result`
   - check: result is an Alive instance
   - check: the gem is removed from the board
   - check: moveStack becomes non-empty
2. `GameController.processUndo()` -> expect return `true`
   - check: returns true
   - check: player is restored to the move origPosition
   - check: the collected gem is restored on the board
   - check: moveStack popCount becomes 1
   - check: numMoves is unchanged by undo

### `21_gamecontroller_process_undo-02`

**Branch / Loop Choices:**
- `alt`: move stack has an alive move that collected an ExtraLife in finite lives mode

**Test Steps:**
1. `GameController.processMove(RIGHT)` -> expect return `Alive result`
   - check: result is an Alive instance
   - check: the extra life is removed and raw numLives increased
2. `GameController.processUndo()` -> expect return `true`
   - check: returns true
   - check: player is restored to the move origPosition
   - check: the extra life is restored on the board
   - check: raw numLives is reduced by the collected extra life count
   - check: moveStack popCount becomes 1

### `21_gamecontroller_process_undo-03`

**Branch / Loop Choices:**
- `alt`: move stack is empty

**Test Steps:**
1. `GameController.processUndo()` -> expect return `false`
   - check: returns false
   - check: board and counters remain unchanged
   - check: moveStack popCount remains 0

