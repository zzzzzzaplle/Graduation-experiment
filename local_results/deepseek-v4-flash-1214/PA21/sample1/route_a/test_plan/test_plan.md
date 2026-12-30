# GraphWalker Test Plan

- Engine: `GraphWalker 4.3.3`
- Generator: `quick_random(edge_coverage(100)) + a_star(reached_vertex(v_start))`
- Seed: `42`

## Summary

| Scenario | Vertices | Edges | Edge Coverage | Test Cases | Time (ms) |
| --- | ---: | ---: | ---: | ---: | ---: |
| `01_position_offset_unchecked` | 4 | 4 | 100% (4/4) | 1 | 746 |
| `02_position_offset_or_null_by_delta` | 7 | 8 | 100% (8/8) | 2 | 21 |
| `03_position_offset_or_null_by_offset` | 7 | 8 | 100% (8/8) | 2 | 21 |
| `04_entity_owner_links` | 10 | 11 | 100% (11/11) | 2 | 17 |
| `05_entity_cell_set_entity` | 11 | 13 | 100% (13/13) | 3 | 16 |
| `06_stop_cell_set_entity` | 11 | 13 | 100% (13/13) | 3 | 14 |
| `07_game_board_row_col_cells` | 9 | 10 | 100% (10/10) | 2 | 14 |
| `08_game_board_get_entity_cell_by_coordinates` | 7 | 8 | 100% (8/8) | 2 | 11 |
| `09_game_board_get_entity_cell_by_position` | 7 | 8 | 100% (8/8) | 2 | 12 |
| `10_game_board_gem_count_and_state_view` | 11 | 12 | 100% (12/12) | 2 | 10 |
| `11_game_state_has_won` | 7 | 8 | 100% (8/8) | 2 | 11 |
| `12_game_state_has_lost` | 9 | 11 | 100% (11/11) | 3 | 11 |
| `13_game_state_score_formula` | 7 | 8 | 100% (8/8) | 2 | 13 |
| `14_game_state_unlimited_lives` | 7 | 7 | 100% (7/7) | 1 | 8 |
| `15_game_state_finite_lives` | 16 | 21 | 100% (21/21) | 6 | 14 |
| `16_game_state_counters` | 9 | 10 | 100% (10/10) | 2 | 13 |
| `17_move_stack_operations` | 13 | 14 | 100% (14/14) | 2 | 10 |
| `18_board_controller_make_move` | 11 | 14 | 100% (14/14) | 4 | 13 |
| `19_board_controller_undo_move` | 9 | 10 | 100% (10/10) | 2 | 6 |
| `20_game_controller_process_move` | 9 | 11 | 100% (11/11) | 3 | 8 |
| `21_game_controller_process_undo` | 8 | 9 | 100% (9/9) | 2 | 5 |
| **Total** | | | | **50** | |

## 01_position_offset_unchecked — Position offsets without boundary checking

- Actor: `TestClient`
- Participants: `Position`, `PositionOffset`

### `01_position_offset_unchecked-01`

**Test Steps:**
1. `Position.offsetBy1(2, 3)` -> expect return `Position(row=7,col=8)`
   - check: returned Position has row 7 and col 8
   - check: original Position remains row 5 and col 5
2. `Position.offsetBy2(offset)` -> expect return `Position(row=6,col=9)`
   - check: returned Position has row 6 and col 9
   - check: original Position and offset remain unchanged

## 02_position_offset_or_null_by_delta — Position offset by row and column deltas with board boundary checking

- Actor: `TestClient`
- Participants: `Position`

### `02_position_offset_or_null_by_delta-01`

**Branch / Loop Choices:**
- `alt`: a displaced coordinate falls outside the board

**Test Steps:**
1. `Position.offsetByOrNull1(5, 0, 10, 10)` -> expect return `null`
   - check: returned Position is null
   - check: original Position remains row 5 and col 5

### `02_position_offset_or_null_by_delta-02`

**Branch / Loop Choices:**
- `alt`: displaced coordinates remain inside the board

**Test Steps:**
1. `Position.offsetByOrNull1(1, 1, 10, 10)` -> expect return `Position(row=6,col=6)`
   - check: returned Position is non-null with row 6 and col 6
   - check: original Position remains row 5 and col 5

## 03_position_offset_or_null_by_offset — Position offset by a PositionOffset with board boundary checking

- Actor: `TestClient`
- Participants: `Position`, `PositionOffset`

### `03_position_offset_or_null_by_offset-01`

**Branch / Loop Choices:**
- `alt`: a displaced coordinate falls outside the board

**Test Steps:**
1. `Position.offsetByOrNull2(offset, 5, 10)` -> expect return `null`
   - check: returned Position is null
   - check: original Position and offset remain unchanged

### `03_position_offset_or_null_by_offset-02`

**Branch / Loop Choices:**
- `alt`: displaced coordinates remain inside the board

**Test Steps:**
1. `Position.offsetByOrNull2(offset, 10, 10)` -> expect return `Position(row=6,col=6)`
   - check: returned Position is non-null with row 6 and col 6
   - check: original Position and offset remain unchanged

## 04_entity_owner_links — Entity owner assignment maintains the bidirectional cell association

- Actor: `TestClient`
- Participants: `Entity`, `EntityCell`, `StopCell`, `Gem`, `Player`

### `04_entity_owner_links-01`

**Branch / Loop Choices:**
- `alt`: a Gem is attached to an empty EntityCell

**Test Steps:**
1. `Gem.setowner(entityCell)` -> expect return `null`
   - check: gem owner is entityCell
   - check: entityCell entity is the gem
2. `Gem.setowner(otherCell)` -> expect return `entityCell`
   - check: gem owner is now otherCell
   - check: otherCell entity is the gem
   - check: previous entityCell no longer holds the gem
3. `Gem.setowner(null)` -> expect return `otherCell`
   - check: gem owner is null
   - check: otherCell entity is null
4. `Gem.setowner(entityCell)` -> expect return `null`
   - check: gem owner is the EntityCell
   - check: entityCell entity is the gem

### `04_entity_owner_links-02`

**Branch / Loop Choices:**
- `alt`: a Player is attached to an empty StopCell

**Test Steps:**
1. `Gem.setowner(entityCell)` -> expect return `null`
   - check: gem owner is entityCell
   - check: entityCell entity is the gem
2. `Gem.setowner(otherCell)` -> expect return `entityCell`
   - check: gem owner is now otherCell
   - check: otherCell entity is the gem
   - check: previous entityCell no longer holds the gem
3. `Gem.setowner(null)` -> expect return `otherCell`
   - check: gem owner is null
   - check: otherCell entity is null
4. `Player.setowner(stopCell)` -> expect return `null`
   - check: player owner is the StopCell
   - check: stopCell entity is the player

## 05_entity_cell_set_entity — EntityCell entity assignment, replacement, and clearing

- Actor: `TestClient`
- Participants: `EntityCell`, `Gem`, `ExtraLife`

### `05_entity_cell_set_entity-01`

**Branch / Loop Choices:**
- `alt`: an empty EntityCell receives a Gem

**Test Steps:**
1. `EntityCell.setentity(gem)` -> expect return `null`
   - check: cell entity is the gem
   - check: gem owner is the cell

### `05_entity_cell_set_entity-02`

**Branch / Loop Choices:**
- `alt`: an occupied EntityCell is cleared with null

**Test Steps:**
1. `EntityCell.setentity(gem)` -> expect return `null`
   - check: cell entity is the gem
2. `EntityCell.setentity(null)` -> expect return `gem`
   - check: cell entity is null
   - check: gem owner is null

### `05_entity_cell_set_entity-03`

**Branch / Loop Choices:**
- `alt`: a Gem in an EntityCell is replaced by an ExtraLife

**Test Steps:**
1. `EntityCell.setentity(gem)` -> expect return `null`
   - check: cell entity is the gem
2. `EntityCell.setentity(extraLife)` -> expect return `gem`
   - check: cell entity is the extraLife
   - check: extraLife owner is the cell
   - check: gem owner is null

## 06_stop_cell_set_entity — StopCell entity assignment only holds a Player or stays empty

- Actor: `TestClient`
- Participants: `StopCell`, `Player`

### `06_stop_cell_set_entity-01`

**Branch / Loop Choices:**
- `alt`: an empty StopCell receives a Player

**Test Steps:**
1. `StopCell.setentity(player)` -> expect return `null`
   - check: stopCell entity is the player
   - check: player owner is the stopCell

### `06_stop_cell_set_entity-02`

**Branch / Loop Choices:**
- `alt`: the Player in a StopCell is replaced by another Player

**Test Steps:**
1. `StopCell.setentity(player)` -> expect return `null`
   - check: stopCell entity is the first player
2. `StopCell.setentity(secondPlayer)` -> expect return `player`
   - check: stopCell entity is the second player
   - check: secondPlayer owner is the stopCell
   - check: first player owner is null

### `06_stop_cell_set_entity-03`

**Branch / Loop Choices:**
- `alt`: an occupied StopCell is cleared with null

**Test Steps:**
1. `StopCell.setentity(player)` -> expect return `null`
   - check: stopCell entity is the player
2. `StopCell.setentity(null)` -> expect return `player`
   - check: stopCell entity is null
   - check: player owner is null

## 07_game_board_row_col_cells — GameBoard row, column, and cell accessors

- Actor: `TestClient`
- Participants: `GameBoard`, `Cell`, `Position`

### `07_game_board_row_col_cells-01`

**Branch / Loop Choices:**
- `alt`: querying an interior cell by row and column

**Test Steps:**
1. `GameBoard.getRow(1)` -> expect return `EList<Cell> of length 3`
   - check: returned list contains the three Cells in row 1 ordered by increasing column
   - check: board remains unchanged
2. `GameBoard.getCol(2)` -> expect return `EList<Cell> of length 3`
   - check: returned list contains the three Cells in column 2 ordered by increasing row
   - check: board remains unchanged
3. `GameBoard.getCell1(1, 1)` -> expect return `Cell at row 1 column 1`
   - check: returned Cell is the one stored at row 1 column 1

### `07_game_board_row_col_cells-02`

**Branch / Loop Choices:**
- `alt`: querying a boundary cell by Position

**Test Steps:**
1. `GameBoard.getRow(1)` -> expect return `EList<Cell> of length 3`
   - check: returned list contains the three Cells in row 1 ordered by increasing column
   - check: board remains unchanged
2. `GameBoard.getCol(2)` -> expect return `EList<Cell> of length 3`
   - check: returned list contains the three Cells in column 2 ordered by increasing row
   - check: board remains unchanged
3. `GameBoard.getCell2(position)` -> expect return `Cell at row 0 column 0`
   - check: returned Cell is the one stored at the supplied Position row 0 column 0

## 08_game_board_get_entity_cell_by_coordinates — GameBoard entity cell lookup by row and column

- Actor: `TestClient`
- Participants: `GameBoard`, `EntityCell`, `Cell`

### `08_game_board_get_entity_cell_by_coordinates-01`

**Branch / Loop Choices:**
- `alt`: target coordinate holds a Wall

**Test Steps:**
1. `GameBoard.getEntityCell2(0, 2)` -> expect return `null`
   - check: returned value is null
   - check: no exception is thrown

### `08_game_board_get_entity_cell_by_coordinates-02`

**Branch / Loop Choices:**
- `alt`: target coordinate holds an EntityCell

**Test Steps:**
1. `GameBoard.getEntityCell2(0, 1)` -> expect return `EntityCell containing a Gem`
   - check: returned EntityCell is the cell at row 0 column 1
   - check: returned cell entity is a Gem

## 09_game_board_get_entity_cell_by_position — GameBoard entity cell lookup by Position

- Actor: `TestClient`
- Participants: `GameBoard`, `EntityCell`, `Position`

### `09_game_board_get_entity_cell_by_position-01`

**Branch / Loop Choices:**
- `alt`: target Position holds a Wall

**Test Steps:**
1. `GameBoard.getEntityCell1(position)` -> expect return `null`
   - check: returned value is null
   - check: no exception is thrown

### `09_game_board_get_entity_cell_by_position-02`

**Branch / Loop Choices:**
- `alt`: target Position holds an EntityCell

**Test Steps:**
1. `GameBoard.getEntityCell1(position)` -> expect return `EntityCell at the supplied Position`
   - check: returned EntityCell is the cell at the supplied Position
   - check: returned cell entity is a Gem

## 10_game_board_gem_count_and_state_view — Gem counting and GameBoardView creation through GameState

- Actor: `TestClient`
- Participants: `GameBoard`, `GameState`, `GameBoardView`

### `10_game_board_gem_count_and_state_view-01`

**Branch / Loop Choices:**
- `alt`: board contains no Gems

**Test Steps:**
1. `GameBoard.getNumGems()` -> expect return `0`
   - check: returned count is 0
   - check: board remains unchanged
2. `GameState.getNumGems()` -> expect return `0`
   - check: returned value equals gameBoard.getNumGems()
3. `GameState.getGameBoardView()` -> expect return `GameBoardView`
   - check: returned view is non-null
   - check: returned view refers to the same GameBoard instance

### `10_game_board_gem_count_and_state_view-02`

**Branch / Loop Choices:**
- `alt`: board contains Gems

**Test Steps:**
1. `GameBoard.getNumGems()` -> expect return `2`
   - check: returned count equals the two Gem entities on the board
   - check: board remains unchanged
2. `GameState.getNumGems()` -> expect return `2`
   - check: returned value equals gameBoard.getNumGems()
3. `GameState.getGameBoardView()` -> expect return `GameBoardView`
   - check: returned view is non-null
   - check: returned view refers to the same GameBoard instance

## 11_game_state_has_won — Win check based on remaining Gems

- Actor: `TestClient`
- Participants: `GameState`

### `11_game_state_has_won-01`

**Branch / Loop Choices:**
- `alt`: at least one Gem remains on the board

**Test Steps:**
1. `GameState.hasWon()` -> expect return `false`
   - check: hasWon returns false when the board contains at least one Gem

### `11_game_state_has_won-02`

**Branch / Loop Choices:**
- `alt`: all Gems have been collected from the board

**Test Steps:**
1. `GameState.hasWon()` -> expect return `true`
   - check: hasWon returns true when the board contains zero Gems

## 12_game_state_has_lost — Loss check for finite and unlimited lives

- Actor: `TestClient`
- Participants: `GameState`

### `12_game_state_has_lost-01`

**Branch / Loop Choices:**
- `alt`: finite lives remain positive

**Test Steps:**
1. `GameState.hasLost()` -> expect return `false`
   - check: hasLost returns false when finite numLives is greater than zero

### `12_game_state_has_lost-02`

**Branch / Loop Choices:**
- `alt`: finite lives have reached zero

**Test Steps:**
1. `GameState.hasLost()` -> expect return `true`
   - check: hasLost returns true when finite numLives equals zero

### `12_game_state_has_lost-03`

**Branch / Loop Choices:**
- `alt`: lives are unlimited

**Test Steps:**
1. `GameState.hasLost()` -> expect return `false`
   - check: hasLost returns false when numLives is negative

## 13_game_state_score_formula — Score calculation using the required penalty formula

- Actor: `TestClient`
- Participants: `GameState`

### `13_game_state_score_formula-01`

**Branch / Loop Choices:**
- `alt`: penalties exceed positive terms and yield a negative score

**Test Steps:**
1. `GameState.getScore()` -> expect return `-32`
   - check: score equals 4 + (0 * 10) - (10 * 1) - (3 * 2) - (5 * 4)
   - check: state is not modified

### `13_game_state_score_formula-02`

**Branch / Loop Choices:**
- `alt`: collected Gems yield a positive score

**Test Steps:**
1. `GameState.getScore()` -> expect return `27`
   - check: score equals 16 + (2 * 10) - (3 * 1) - (1 * 2) - (1 * 4)
   - check: state is not modified

## 14_game_state_unlimited_lives — Unlimited lives mode ignores life adjustments

- Actor: `TestClient`
- Participants: `GameState`

### `14_game_state_unlimited_lives-01`

**Test Steps:**
1. `GameState.hasUnlimitedLives()` -> expect return `true`
   - check: hasUnlimitedLives returns true because numLives is negative
2. `GameState.getnumLives()` -> expect return `Integer.MAX_VALUE`
   - check: getnumLives returns 2147483647 in unlimited mode
   - check: raw numLives remains negative
3. `GameState.increaseNumLives(2)` -> expect return `-1`
   - check: raw numLives remains -1 after increase
   - check: unlimited lives mode is unchanged
4. `GameState.decreaseNumLives(2)` -> expect return `-1`
   - check: raw numLives remains -1 after decrease
   - check: unlimited lives mode is unchanged
5. `GameState.decrementNumLives()` -> expect return `-1`
   - check: raw numLives remains -1 after decrement
   - check: unlimited lives mode is unchanged

## 15_game_state_finite_lives — Finite lives display, increases, decreases, and zero floor

- Actor: `TestClient`
- Participants: `GameState`

### `15_game_state_finite_lives-01`

**Branch / Loop Choices:**
- `alt`: finite lives are displayed and are not unlimited

**Test Steps:**
1. `GameState.hasUnlimitedLives()` -> expect return `false`
   - check: hasUnlimitedLives returns false for non-negative numLives
2. `GameState.getnumLives()` -> expect return `2`
   - check: getnumLives returns the finite numLives value 2

### `15_game_state_finite_lives-02`

**Branch / Loop Choices:**
- `alt`: finite lives are decreased within bounds

**Test Steps:**
1. `GameState.decreaseNumLives(2)` -> expect return `1`
   - check: raw numLives becomes 1 when initial numLives is 3

### `15_game_state_finite_lives-03`

**Branch / Loop Choices:**
- `alt`: finite lives are decremented at zero

**Test Steps:**
1. `GameState.decrementNumLives()` -> expect return `0`
   - check: raw numLives stays 0 and never becomes negative

### `15_game_state_finite_lives-04`

**Branch / Loop Choices:**
- `alt`: finite lives are decremented above zero

**Test Steps:**
1. `GameState.decrementNumLives()` -> expect return `1`
   - check: raw numLives becomes 1 when initial numLives is 2

### `15_game_state_finite_lives-05`

**Branch / Loop Choices:**
- `alt`: finite lives are decreased below zero

**Test Steps:**
1. `GameState.decreaseNumLives(10)` -> expect return `0`
   - check: raw numLives is clamped to 0 and never becomes negative

### `15_game_state_finite_lives-06`

**Branch / Loop Choices:**
- `alt`: finite lives are increased by a delta

**Test Steps:**
1. `GameState.increaseNumLives(3)` -> expect return `5`
   - check: raw numLives becomes 5 when initial numLives is 2

## 16_game_state_counters — Move and death counter increments

- Actor: `TestClient`
- Participants: `GameState`

### `16_game_state_counters-01`

**Branch / Loop Choices:**
- `alt`: counters start at zero

**Test Steps:**
1. `GameState.incrementNumMoves()` -> expect return `1`
   - check: numMoves is 1 after incrementing from 0
2. `GameState.incrementNumDeaths()` -> expect return `1`
   - check: numDeaths is 1 after incrementing from 0
   - check: numMoves remains 1

### `16_game_state_counters-02`

**Branch / Loop Choices:**
- `alt`: counters already have non-zero values

**Test Steps:**
1. `GameState.incrementNumMoves()` -> expect return `4`
   - check: numMoves is 4 after incrementing from 3
2. `GameState.incrementNumDeaths()` -> expect return `3`
   - check: numDeaths is 3 after incrementing from 2
   - check: numMoves remains 4

## 17_move_stack_operations — MoveStack push, peek, pop, and emptiness behavior

- Actor: `TestClient`
- Participants: `MoveStack`, `Alive`

### `17_move_stack_operations-01`

**Branch / Loop Choices:**
- `alt`: operating on a MoveStack that already has one move

**Test Steps:**
1. `MoveStack.push(firstMove)` -> expect return `void`
   - check: moves list size becomes 1
2. `MoveStack.push(secondMove)` -> expect return `void`
   - check: moves list size becomes 2
   - check: peek returns secondMove
   - check: popCount remains 0
3. `MoveStack.peek()` -> expect return `secondMove`
   - check: moves list size remains 2
   - check: popCount remains 0
4. `MoveStack.pop()` -> expect return `secondMove`
   - check: popCount becomes 1
   - check: moves list size becomes 1
   - check: peek returns firstMove

### `17_move_stack_operations-02`

**Branch / Loop Choices:**
- `alt`: operating on an empty MoveStack

**Test Steps:**
1. `MoveStack.isEmpty()` -> expect return `true`
   - check: isEmpty returns true for a new MoveStack
2. `MoveStack.push(aliveMove)` -> expect return `void`
   - check: moves list size becomes 1
   - check: top element is aliveMove
   - check: popCount remains 0
3. `MoveStack.peek()` -> expect return `aliveMove`
   - check: peek returns aliveMove
   - check: moves list size remains 1
   - check: popCount remains 0
4. `MoveStack.pop()` -> expect return `aliveMove`
   - check: popCount becomes 1
   - check: moves list becomes empty
   - check: isEmpty returns true

## 18_board_controller_make_move — Inertial sliding outcomes for Alive, Invalid, and Dead moves

- Actor: `TestClient`
- Participants: `GameBoardController`, `GameBoard`, `Direction`, `MoveResult`

### `18_board_controller_make_move-01`

**Branch / Loop Choices:**
- `alt`: player slides to the board boundary and collects a Gem

**Test Steps:**
1. `GameBoardController.makeMove(RIGHT)` -> expect return `Alive`
   - check: result newPosition is the final boundary cell
   - check: collectedGems contains the Gem position
   - check: Gem entity was removed from its cell
   - check: player is located at the final position

### `18_board_controller_make_move-02`

**Branch / Loop Choices:**
- `alt`: first step is immediately blocked by a Wall

**Test Steps:**
1. `GameBoardController.makeMove(LEFT)` -> expect return `Invalid`
   - check: result newPosition equals the original player position
   - check: player remains at the original position
   - check: board cells and entities remain unchanged

### `18_board_controller_make_move-03`

**Branch / Loop Choices:**
- `alt`: player slides and stops on an empty StopCell

**Test Steps:**
1. `GameBoardController.makeMove(UP)` -> expect return `Alive`
   - check: result newPosition equals the StopCell position
   - check: player is located at the StopCell position
   - check: collectedGems is empty

### `18_board_controller_make_move-04`

**Branch / Loop Choices:**
- `alt`: player hits a Mine during the slide

**Test Steps:**
1. `GameBoardController.makeMove(DOWN)` -> expect return `Dead`
   - check: result newPosition equals the original player position
   - check: result minePosition equals the Mine cell position
   - check: player remains at the original position
   - check: Gem passed before the Mine is neither collected nor removed

## 19_board_controller_undo_move — Undoing an Alive move restores player position and collected items

- Actor: `TestClient`
- Participants: `GameBoardController`, `GameBoard`, `MoveResult`

### `19_board_controller_undo_move-01`

**Branch / Loop Choices:**
- `alt`: the undone move collected a Gem

**Test Steps:**
1. `GameBoardController.makeMove(RIGHT)` -> expect return `Alive`
   - check: collectedGems contains the Gem position
   - check: player is at the move final position
2. `GameBoardController.undoMove(prevMove)` -> expect return `void`
   - check: player is restored to prevMove origPosition
   - check: the former final cell no longer contains the player
   - check: the collected Gem is restored at its recorded position
   - check: gameBoard.player still refers to the same Player

### `19_board_controller_undo_move-02`

**Branch / Loop Choices:**
- `alt`: the undone move collected an ExtraLife

**Test Steps:**
1. `GameBoardController.makeMove(RIGHT)` -> expect return `Alive`
   - check: collectedExtraLives contains the ExtraLife position
   - check: player is at the move final position
2. `GameBoardController.undoMove(prevMove)` -> expect return `void`
   - check: player is restored to prevMove origPosition
   - check: the collected ExtraLife is restored at its recorded position
   - check: the former final cell no longer contains the player

## 20_game_controller_process_move — Move processing updates counters, lives, and MoveStack by move outcome

- Actor: `TestClient`
- Participants: `GameController`, `GameState`, `Direction`, `MoveResult`

### `20_game_controller_process_move-01`

**Branch / Loop Choices:**
- `alt`: move result is Alive and collects an ExtraLife in finite-lives mode

**Test Steps:**
1. `GameController.processMove(RIGHT)` -> expect return `Alive`
   - check: numMoves is incremented by one
   - check: moveStack contains the returned Alive result at its top
   - check: finite numLives is increased by one for the collected ExtraLife
   - check: collected ExtraLife is removed from the board

### `20_game_controller_process_move-02`

**Branch / Loop Choices:**
- `alt`: move result is Dead by hitting a Mine

**Test Steps:**
1. `GameController.processMove(DOWN)` -> expect return `Dead`
   - check: numMoves is incremented by one
   - check: numDeaths is incremented by one
   - check: finite numLives is decremented by one
   - check: moveStack remains empty

### `20_game_controller_process_move-03`

**Branch / Loop Choices:**
- `alt`: move result is Invalid due to an immediate obstacle

**Test Steps:**
1. `GameController.processMove(LEFT)` -> expect return `Invalid`
   - check: numMoves is unchanged
   - check: numDeaths is unchanged
   - check: numLives is unchanged
   - check: moveStack remains empty

## 21_game_controller_process_undo — Undo processing pops the latest Alive move or reports none available

- Actor: `TestClient`
- Participants: `GameController`, `GameState`, `MoveStack`, `Direction`

### `21_game_controller_process_undo-01`

**Branch / Loop Choices:**
- `alt`: no Alive move is available on the MoveStack

**Test Steps:**
1. `GameController.processUndo()` -> expect return `false`
   - check: moveStack popCount remains unchanged
   - check: player position and board remain unchanged
   - check: numMoves and numLives remain unchanged

### `21_game_controller_process_undo-02`

**Branch / Loop Choices:**
- `alt`: an Alive move is available on the MoveStack

**Test Steps:**
1. `GameController.processMove(RIGHT)` -> expect return `Alive`
   - check: moveStack contains one Alive result
   - check: numMoves is incremented by one
   - check: player moved and collected items were removed
2. `GameController.processUndo()` -> expect return `true`
   - check: moveStack is now empty
   - check: moveStack popCount is incremented by one
   - check: numMoves is unchanged by the undo
   - check: player position is restored to the original position
   - check: collected Gems and ExtraLives are restored
   - check: finite ExtraLife lives gain is reversed

