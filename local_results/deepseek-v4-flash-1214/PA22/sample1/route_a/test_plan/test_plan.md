# GraphWalker Test Plan

- Engine: `GraphWalker 4.3.3`
- Generator: `quick_random(edge_coverage(100)) + a_star(reached_vertex(v_start))`
- Seed: `42`

## Summary

| Scenario | Vertices | Edges | Edge Coverage | Test Cases | Time (ms) |
| --- | ---: | ---: | ---: | ---: | ---: |
| `01_up_next_position` | 7 | 8 | 100% (8/8) | 2 | 625 |
| `02_down_next_position` | 7 | 8 | 100% (8/8) | 2 | 22 |
| `03_left_next_position` | 7 | 8 | 100% (8/8) | 2 | 21 |
| `04_right_next_position` | 7 | 8 | 100% (8/8) | 2 | 17 |
| `05_gamemap_put_entity` | 8 | 9 | 100% (9/9) | 2 | 14 |
| `06_gamemap_get_player_ids` | 10 | 12 | 100% (12/12) | 3 | 14 |
| `07_gamestate_move` | 7 | 8 | 100% (8/8) | 2 | 12 |
| `08_gamestate_checkpoint` | 10 | 11 | 100% (11/11) | 2 | 12 |
| `09_gamestate_undo` | 16 | 18 | 100% (18/18) | 3 | 13 |
| `10_gamestate_iswin` | 7 | 8 | 100% (8/8) | 2 | 12 |
| `11_gamestate_get_player_position_by_id` | 7 | 8 | 100% (8/8) | 2 | 13 |
| `12_gamestate_get_all_player_positions` | 9 | 11 | 100% (11/11) | 3 | 10 |
| `13_gamestate_get_entity` | 9 | 11 | 100% (11/11) | 3 | 13 |
| `14_process_action_move` | 11 | 14 | 100% (14/14) | 4 | 10 |
| `15_process_action_push` | 9 | 11 | 100% (11/11) | 3 | 10 |
| `16_process_action_undo` | 9 | 11 | 100% (11/11) | 3 | 11 |
| `17_process_action_exit` | 7 | 8 | 100% (8/8) | 2 | 6 |
| `18_process_action_invalid_input` | 7 | 8 | 100% (8/8) | 2 | 12 |
| `19_should_stop` | 10 | 12 | 100% (12/12) | 3 | 5 |
| `20_fetch_action_player0_commands` | 13 | 17 | 100% (17/17) | 5 | 7 |
| `21_fetch_action_player1_commands` | 13 | 17 | 100% (17/17) | 5 | 6 |
| `22_fetch_action_exit_and_invalid` | 9 | 11 | 100% (11/11) | 3 | 6 |
| `23_render_board` | 9 | 11 | 100% (11/11) | 3 | 5 |
| `24_terminal_game_run` | 13 | 17 | 100% (17/17) | 5 | 9 |
| **Total** | | | | **68** | |

## 01_up_next_position — Up.nextPosition computes one cell upward for interior and top-row positions

- Actor: `TestClient`
- Participants: `Up`, `Position`

### `01_up_next_position-01`

**Branch / Loop Choices:**
- `alt`: current position is on the top row, e.g. (2,0)

**Test Steps:**
1. `Up.nextPosition(currentPosition)` -> expect return `new Position(2,-1)`
   - check: returned position has x=2 and y=-1
   - check: original position remains x=2 and y=0

### `01_up_next_position-02`

**Branch / Loop Choices:**
- `alt`: current position is not on the top row, e.g. (2,2)

**Test Steps:**
1. `Up.nextPosition(currentPosition)` -> expect return `new Position(2,1)`
   - check: returned position has x=2 and y=1
   - check: original position remains x=2 and y=2

## 02_down_next_position — Down.nextPosition computes one cell downward for interior and bottom-row positions

- Actor: `TestClient`
- Participants: `Down`, `Position`

### `02_down_next_position-01`

**Branch / Loop Choices:**
- `alt`: current position is on the bottom row, e.g. (2,3)

**Test Steps:**
1. `Down.nextPosition(currentPosition)` -> expect return `new Position(2,4)`
   - check: returned position has x=2 and y=4
   - check: original position remains x=2 and y=3

### `02_down_next_position-02`

**Branch / Loop Choices:**
- `alt`: current position is not on the bottom row, e.g. (2,1)

**Test Steps:**
1. `Down.nextPosition(currentPosition)` -> expect return `new Position(2,2)`
   - check: returned position has x=2 and y=2
   - check: original position remains x=2 and y=1

## 03_left_next_position — Left.nextPosition computes one cell to the left for interior and first-column positions

- Actor: `TestClient`
- Participants: `Left`, `Position`

### `03_left_next_position-01`

**Branch / Loop Choices:**
- `alt`: current position is in the first column, e.g. (0,2)

**Test Steps:**
1. `Left.nextPosition(currentPosition)` -> expect return `new Position(-1,2)`
   - check: returned position has x=-1 and y=2
   - check: original position remains x=0 and y=2

### `03_left_next_position-02`

**Branch / Loop Choices:**
- `alt`: current position is not in the first column, e.g. (2,2)

**Test Steps:**
1. `Left.nextPosition(currentPosition)` -> expect return `new Position(1,2)`
   - check: returned position has x=1 and y=2
   - check: original position remains x=2 and y=2

## 04_right_next_position — Right.nextPosition computes one cell to the right for interior and last-column positions

- Actor: `TestClient`
- Participants: `Right`, `Position`

### `04_right_next_position-01`

**Branch / Loop Choices:**
- `alt`: current position is in the last column, e.g. (3,2)

**Test Steps:**
1. `Right.nextPosition(currentPosition)` -> expect return `new Position(4,2)`
   - check: returned position has x=4 and y=2
   - check: original position remains x=3 and y=2

### `04_right_next_position-02`

**Branch / Loop Choices:**
- `alt`: current position is not in the last column, e.g. (2,2)

**Test Steps:**
1. `Right.nextPosition(currentPosition)` -> expect return `new Position(3,2)`
   - check: returned position has x=3 and y=2
   - check: original position remains x=2 and y=2

## 05_gamemap_put_entity — GameMap.putEntity associates a non-null entity with a position and removes the mapping for null

- Actor: `TestClient`
- Participants: `GameMap`, `Position`, `Player`, `Entity`

### `05_gamemap_put_entity-01`

**Branch / Loop Choices:**
- `alt`: entity argument is non-null for an in-bounds target position

**Test Steps:**
1. `GameMap.putEntity(position, player)`
   - check: map associates the position with the given Player
   - check: existing mappings for other positions remain unchanged

### `05_gamemap_put_entity-02`

**Branch / Loop Choices:**
- `alt`: entity argument is null for a position that currently has a mapping

**Test Steps:**
1. `GameMap.putEntity(position, player)`
   - check: map associates the position with the given Player
2. `GameMap.putEntity(position, null)`
   - check: map has no mapping for the position after removal
   - check: existing mappings for other positions remain unchanged

## 06_gamemap_get_player_ids — GameMap.getPlayerIds returns distinct player IDs and is empty when no player exists

- Actor: `TestClient`
- Participants: `GameMap`, `Position`, `Player`

### `06_gamemap_get_player_ids-01`

**Branch / Loop Choices:**
- `alt`: a second Player with an already existing ID 0 is placed in the map

**Test Steps:**
1. `GameMap.putEntity(position, duplicatePlayer)`
   - check: map now contains a Player with ID 0 at the new position
2. `GameMap.getPlayerIds()` -> expect return `EList containing 0 and 1`
   - check: returned list has size 2
   - check: player ID 0 appears only once
   - check: returned list contains player IDs 0 and 1

### `06_gamemap_get_player_ids-02`

**Branch / Loop Choices:**
- `alt`: map contains two Players with distinct IDs 0 and 1

**Test Steps:**
1. `GameMap.getPlayerIds()` -> expect return `EList containing 0 and 1`
   - check: returned list has size 2
   - check: returned list contains player IDs 0 and 1
   - check: returned list contains no duplicate IDs

### `06_gamemap_get_player_ids-03`

**Branch / Loop Choices:**
- `alt`: map contains no Players

**Test Steps:**
1. `GameMap.getPlayerIds()` -> expect return `empty EList`
   - check: returned list is empty

## 07_gamestate_move — GameState.move moves a Player or Box into an Empty position and records the transition

- Actor: `TestClient`
- Participants: `GameState`, `Position`, `Player`, `Box`, `Empty`

### `07_gamestate_move-01`

**Branch / Loop Choices:**
- `alt`: from position contains a Box owned by player 0 and to position contains Empty

**Test Steps:**
1. `GameState.move(from, to)`
   - check: entity at to position is the same Box with playerId 0
   - check: entity at from position is an Empty
   - check: currentTransition records a move from from to to
   - check: destinations and undoQuota are unchanged

### `07_gamestate_move-02`

**Branch / Loop Choices:**
- `alt`: from position contains Player 0 and to position contains Empty

**Test Steps:**
1. `GameState.move(from, to)`
   - check: entity at to position is the same Player with id 0
   - check: entity at from position is an Empty
   - check: currentTransition records a move from from to to
   - check: destinations and undoQuota are unchanged

## 08_gamestate_checkpoint — GameState.checkpoint commits the current transition to history and starts a new empty transition

- Actor: `TestClient`
- Participants: `GameState`, `Position`, `Player`, `Box`, `GameStateTransition`

### `08_gamestate_checkpoint-01`

**Branch / Loop Choices:**
- `alt`: currentTransition contains exactly one plain move

**Test Steps:**
1. `GameState.move(playerFrom, emptyPosition)`
   - check: player is now at emptyPosition
2. `GameState.checkpoint()`
   - check: history contains exactly one additional checkpoint recording playerFrom to emptyPosition
   - check: currentTransition contains no recorded moves after checkpoint
   - check: entity positions and undoQuota are unchanged

### `08_gamestate_checkpoint-02`

**Branch / Loop Choices:**
- `alt`: currentTransition contains the two moves of a box push

**Test Steps:**
1. `GameState.move(boxFrom, boxTo)`
   - check: box is now at boxTo
2. `GameState.move(playerFrom, playerTo)`
   - check: player is now at playerTo
3. `GameState.checkpoint()`
   - check: history contains exactly one additional checkpoint
   - check: checkpoint at the top of history maps boxFrom to boxTo and playerFrom to playerTo
   - check: currentTransition contains no recorded moves after checkpoint
   - check: entity positions and undoQuota are unchanged

## 09_gamestate_undo — GameState.undo reverts the current transition and most recent checkpoint with quota-aware decrement

- Actor: `TestClient`
- Participants: `GameState`, `Position`, `Player`, `Box`, `GameStateTransition`

### `09_gamestate_undo-01`

**Branch / Loop Choices:**
- `alt`: undoQuota is positive and history contains a checkpoint

**Test Steps:**
1. `GameState.move(boxFrom, boxTo)`
   - check: box has moved to boxTo
2. `GameState.move(playerFrom, playerTo)`
   - check: player has moved to playerTo
3. `GameState.checkpoint()`
   - check: history contains one checkpoint
4. `GameState.undo()`
   - check: box is restored to boxFrom and player is restored to playerFrom
   - check: the checkpoint is removed from history
   - check: currentTransition contains no recorded moves
   - check: undoQuota is decremented by one

### `09_gamestate_undo-02`

**Branch / Loop Choices:**
- `alt`: undoQuota is unlimited (-1) and history contains a checkpoint

**Test Steps:**
1. `GameState.move(boxFrom, boxTo)`
   - check: box has moved to boxTo
2. `GameState.move(playerFrom, playerTo)`
   - check: player has moved to playerTo
3. `GameState.checkpoint()`
   - check: history contains one checkpoint
4. `GameState.undo()`
   - check: box is restored to boxFrom and player is restored to playerFrom
   - check: the checkpoint is removed from history
   - check: currentTransition contains no recorded moves
   - check: undoQuota remains -1

### `09_gamestate_undo-03`

**Branch / Loop Choices:**
- `alt`: undoQuota is positive and history contains no checkpoint

**Test Steps:**
1. `GameState.move(playerFrom, emptyPosition)`
   - check: player has moved to emptyPosition
2. `GameState.undo()`
   - check: player is restored to playerFrom
   - check: history remains empty
   - check: currentTransition contains no recorded moves
   - check: undoQuota is unchanged

## 10_gamestate_iswin — GameState.isWin reports whether every destination is occupied by a Box

- Actor: `TestClient`
- Participants: `GameState`, `Position`, `Box`, `Destination`

### `10_gamestate_iswin-01`

**Branch / Loop Choices:**
- `alt`: at least one destination position is not occupied by a Box

**Test Steps:**
1. `GameState.isWin()` -> expect return `false`
   - check: returns false

### `10_gamestate_iswin-02`

**Branch / Loop Choices:**
- `alt`: every destination position is occupied by a Box

**Test Steps:**
1. `GameState.isWin()` -> expect return `true`
   - check: returns true

## 11_gamestate_get_player_position_by_id — GameState.getPlayerPositionById returns the matching player position or null when absent

- Actor: `TestClient`
- Participants: `GameState`, `Position`, `Player`

### `11_gamestate_get_player_position_by_id-01`

**Branch / Loop Choices:**
- `alt`: no Player has the requested id

**Test Steps:**
1. `GameState.getPlayerPositionById(5)` -> expect return `null`
   - check: returns null
   - check: state entities are unchanged

### `11_gamestate_get_player_position_by_id-02`

**Branch / Loop Choices:**
- `alt`: a Player with the requested id exists on the board

**Test Steps:**
1. `GameState.getPlayerPositionById(0)` -> expect return `Position(1,1)`
   - check: returned position has x=1 and y=1
   - check: state entities are unchanged

## 12_gamestate_get_all_player_positions — GameState.getAllPlayerPositions returns every current player position

- Actor: `TestClient`
- Participants: `GameState`, `Position`, `Player`

### `12_gamestate_get_all_player_positions-01`

**Branch / Loop Choices:**
- `alt`: board contains two Players with distinct positions (1,1) and (2,2)

**Test Steps:**
1. `GameState.getAllPlayerPositions()` -> expect return `EList of two Positions`
   - check: returned list has size 2
   - check: returned list contains positions (1,1) and (2,2)

### `12_gamestate_get_all_player_positions-02`

**Branch / Loop Choices:**
- `alt`: board contains exactly one Player

**Test Steps:**
1. `GameState.getAllPlayerPositions()` -> expect return `EList of one Position`
   - check: returned list has size 1
   - check: returned list contains the single player position

### `12_gamestate_get_all_player_positions-03`

**Branch / Loop Choices:**
- `alt`: board contains no Players

**Test Steps:**
1. `GameState.getAllPlayerPositions()` -> expect return `empty EList`
   - check: returned list is empty

## 13_gamestate_get_entity — GameState.getEntity returns the stored entity or null for absent, null, and out-of-bounds positions

- Actor: `TestClient`
- Participants: `GameState`, `Position`, `Entity`

### `13_gamestate_get_entity-01`

**Branch / Loop Choices:**
- `alt`: position is inside the board and currently holds an entity

**Test Steps:**
1. `GameState.getEntity(position)` -> expect return `the stored Entity`
   - check: returns the exact entity stored at the position
   - check: board state is unchanged

### `13_gamestate_get_entity-02`

**Branch / Loop Choices:**
- `alt`: position is inside the board but has no mapping

**Test Steps:**
1. `GameState.getEntity(position)` -> expect return `null`
   - check: returns null

### `13_gamestate_get_entity-03`

**Branch / Loop Choices:**
- `alt`: position is null or lies outside the board bounds

**Test Steps:**
1. `GameState.getEntity(position)` -> expect return `null`
   - check: returns null for a null position
   - check: returns null for negative coordinates
   - check: returns null for coordinates at or beyond boardWidth or boardHeight

## 14_process_action_move — AbstractSokobanGame.processAction handles valid and blocked player moves

- Actor: `TestClient`
- Participants: `TerminalSokobanGame`, `GameState`, `Move`, `Right`, `ActionResult`

### `14_process_action_move-01`

**Branch / Loop Choices:**
- `alt`: initiating player exists and the target cell is Empty

**Test Steps:**
1. `TerminalSokobanGame.processAction(moveRight)` -> expect return `Success`
   - check: returned ActionResult is a Success
   - check: returned ActionResult.action is the input move action
   - check: initiating player has moved one cell to the right
   - check: currentTransition records the player move
   - check: history has no new checkpoint

### `14_process_action_move-02`

**Branch / Loop Choices:**
- `alt`: target cell contains a Wall

**Test Steps:**
1. `TerminalSokobanGame.processAction(moveRight)` -> expect return `Failed`
   - check: returned ActionResult is a Failed with a non-empty reason
   - check: returned ActionResult.action is the input move action
   - check: player position is unchanged
   - check: currentTransition and history are unchanged

### `14_process_action_move-03`

**Branch / Loop Choices:**
- `alt`: move action initiator is an id with no Player on the board

**Test Steps:**
1. `TerminalSokobanGame.processAction(moveRightFromMissingPlayer)` -> expect return `Failed`
   - check: returned ActionResult is a Failed with a non-empty reason
   - check: returned ActionResult.action is the input move action
   - check: board entities are unchanged
   - check: currentTransition and history are unchanged

### `14_process_action_move-04`

**Branch / Loop Choices:**
- `alt`: target cell contains another Player

**Test Steps:**
1. `TerminalSokobanGame.processAction(moveRight)` -> expect return `Failed`
   - check: returned ActionResult is a Failed with a non-empty reason
   - check: player position is unchanged
   - check: other player position is unchanged
   - check: currentTransition and history are unchanged

## 15_process_action_push — AbstractSokobanGame.processAction handles valid and blocked box pushes

- Actor: `TestClient`
- Participants: `TerminalSokobanGame`, `GameState`, `Move`, `Right`, `Box`, `ActionResult`

### `15_process_action_push-01`

**Branch / Loop Choices:**
- `alt`: initiating player is adjacent to its own Box and the cell behind the Box is Empty

**Test Steps:**
1. `TerminalSokobanGame.processAction(moveRight)` -> expect return `Success`
   - check: returned ActionResult is a Success
   - check: returned ActionResult.action is the input move action
   - check: Box moved to the cell behind its previous position
   - check: Player moved into the Box's previous position
   - check: history gained exactly one checkpoint
   - check: currentTransition contains no recorded moves

### `15_process_action_push-02`

**Branch / Loop Choices:**
- `alt`: cell behind the adjacent own Box is a Wall or occupied by another entity

**Test Steps:**
1. `TerminalSokobanGame.processAction(moveRight)` -> expect return `Failed`
   - check: returned ActionResult is a Failed with a non-empty reason
   - check: Player and Box positions are unchanged
   - check: history and currentTransition are unchanged

### `15_process_action_push-03`

**Branch / Loop Choices:**
- `alt`: adjacent Box belongs to a different player

**Test Steps:**
1. `TerminalSokobanGame.processAction(moveRight)` -> expect return `Failed`
   - check: returned ActionResult is a Failed with a non-empty reason
   - check: Player and Box positions are unchanged
   - check: history and currentTransition are unchanged

## 16_process_action_undo — AbstractSokobanGame.processAction enforces undo quota and delegates valid undos to GameState

- Actor: `TestClient`
- Participants: `TerminalSokobanGame`, `GameState`, `Undo`, `ActionResult`

### `16_process_action_undo-01`

**Branch / Loop Choices:**
- `alt`: undoQuota is 0

**Test Steps:**
1. `TerminalSokobanGame.processAction(undo)` -> expect return `Failed`
   - check: returned ActionResult is a Failed with a non-empty reason
   - check: returned ActionResult.action is the input undo action
   - check: undoQuota remains 0
   - check: entities, history, and currentTransition are unchanged

### `16_process_action_undo-02`

**Branch / Loop Choices:**
- `alt`: undoQuota is positive and a checkpoint exists in history

**Test Steps:**
1. `TerminalSokobanGame.processAction(undo)` -> expect return `Success`
   - check: returned ActionResult is a Success
   - check: returned ActionResult.action is the input undo action
   - check: Box and Player are restored to their pre-push positions
   - check: history lost one checkpoint
   - check: undoQuota is decremented by one

### `16_process_action_undo-03`

**Branch / Loop Choices:**
- `alt`: undoQuota is positive and history contains no checkpoint but an uncommitted plain move exists

**Test Steps:**
1. `TerminalSokobanGame.processAction(undo)` -> expect return `Success`
   - check: returned ActionResult is a Success
   - check: uncommitted plain move is reverted
   - check: history remains empty
   - check: undoQuota is unchanged

## 17_process_action_exit — AbstractSokobanGame.processAction accepts Exit and marks the game to stop

- Actor: `TestClient`
- Participants: `TerminalSokobanGame`, `GameState`, `Exit`, `ActionResult`

### `17_process_action_exit-01`

**Branch / Loop Choices:**
- `alt`: Exit is processed while the board is already in a winning state

**Test Steps:**
1. `TerminalSokobanGame.processAction(exit)` -> expect return `Success`
   - check: returned ActionResult is a Success
   - check: returned ActionResult.action is the input exit action
   - check: isExitSpecified becomes true
   - check: shouldStop returns true
   - check: board entities and history are unchanged

### `17_process_action_exit-02`

**Branch / Loop Choices:**
- `alt`: Exit is processed while the game is not yet won

**Test Steps:**
1. `TerminalSokobanGame.processAction(exit)` -> expect return `Success`
   - check: returned ActionResult is a Success
   - check: returned ActionResult.action is the input exit action
   - check: isExitSpecified becomes true
   - check: shouldStop returns true
   - check: board entities and history are unchanged

## 18_process_action_invalid_input — AbstractSokobanGame.processAction fails InvalidInput without modifying state

- Actor: `TestClient`
- Participants: `TerminalSokobanGame`, `GameState`, `InvalidInput`, `ActionResult`

### `18_process_action_invalid_input-01`

**Branch / Loop Choices:**
- `alt`: InvalidInput action carries an empty message

**Test Steps:**
1. `TerminalSokobanGame.processAction(invalidInputWithEmptyMessage)` -> expect return `Failed`
   - check: returned ActionResult is a Failed with a non-empty reason
   - check: returned ActionResult.action is the input InvalidInput action
   - check: isExitSpecified remains false
   - check: board entities, history, and currentTransition are unchanged

### `18_process_action_invalid_input-02`

**Branch / Loop Choices:**
- `alt`: InvalidInput action carries a non-empty message

**Test Steps:**
1. `TerminalSokobanGame.processAction(invalidInputWithMessage)` -> expect return `Failed`
   - check: returned ActionResult is a Failed with a non-empty reason
   - check: returned ActionResult.action is the input InvalidInput action
   - check: isExitSpecified remains false
   - check: board entities, history, and currentTransition are unchanged

## 19_should_stop — AbstractSokobanGame.shouldStop returns true after Exit or on win and false otherwise

- Actor: `TestClient`
- Participants: `TerminalSokobanGame`, `GameState`, `Exit`

### `19_should_stop-01`

**Branch / Loop Choices:**
- `alt`: the current state is winning because every destination holds a Box

**Test Steps:**
1. `TerminalSokobanGame.shouldStop()` -> expect return `true`
   - check: returns true when state.isWin returns true

### `19_should_stop-02`

**Branch / Loop Choices:**
- `alt`: an Exit action has been processed

**Test Steps:**
1. `TerminalSokobanGame.processAction(exit)` -> expect return `Success`
   - check: returned ActionResult is a Success
   - check: isExitSpecified is true
2. `TerminalSokobanGame.shouldStop()` -> expect return `true`
   - check: returns true after exit

### `19_should_stop-03`

**Branch / Loop Choices:**
- `alt`: no Exit has been processed and the state is not winning

**Test Steps:**
1. `TerminalSokobanGame.shouldStop()` -> expect return `false`
   - check: returns false when neither exit nor win condition holds

## 20_fetch_action_player0_commands — TerminalInputEngine.fetchAction maps case-insensitive Player 0 commands to actions

- Actor: `TestClient`
- Participants: `TerminalInputEngine`, `Action`

### `20_fetch_action_player0_commands-01`

**Branch / Loop Choices:**
- `alt`: next input line is lowercase 'w'

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Up action with initiator 0`
   - check: returns an Up action
   - check: action initiator is 0

### `20_fetch_action_player0_commands-02`

**Branch / Loop Choices:**
- `alt`: next input line is uppercase 'D'

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Right action with initiator 0`
   - check: returns a Right action
   - check: action initiator is 0

### `20_fetch_action_player0_commands-03`

**Branch / Loop Choices:**
- `alt`: next input line is lowercase 's'

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Down action with initiator 0`
   - check: returns a Down action
   - check: action initiator is 0

### `20_fetch_action_player0_commands-04`

**Branch / Loop Choices:**
- `alt`: next input line is uppercase 'A'

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Left action with initiator 0`
   - check: returns a Left action
   - check: action initiator is 0

### `20_fetch_action_player0_commands-05`

**Branch / Loop Choices:**
- `alt`: next input line is lowercase 'r'

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Undo action with initiator 0`
   - check: returns an Undo action
   - check: action initiator is 0

## 21_fetch_action_player1_commands — TerminalInputEngine.fetchAction maps case-insensitive Player 1 commands to actions

- Actor: `TestClient`
- Participants: `TerminalInputEngine`, `Action`

### `21_fetch_action_player1_commands-01`

**Branch / Loop Choices:**
- `alt`: next input line is uppercase 'K'

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Up action with initiator 1`
   - check: returns an Up action
   - check: action initiator is 1

### `21_fetch_action_player1_commands-02`

**Branch / Loop Choices:**
- `alt`: next input line is lowercase 'l'

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Right action with initiator 1`
   - check: returns a Right action
   - check: action initiator is 1

### `21_fetch_action_player1_commands-03`

**Branch / Loop Choices:**
- `alt`: next input line is uppercase 'J'

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Down action with initiator 1`
   - check: returns a Down action
   - check: action initiator is 1

### `21_fetch_action_player1_commands-04`

**Branch / Loop Choices:**
- `alt`: next input line is lowercase 'h'

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Left action with initiator 1`
   - check: returns a Left action
   - check: action initiator is 1

### `21_fetch_action_player1_commands-05`

**Branch / Loop Choices:**
- `alt`: next input line is lowercase 'u'

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Undo action with initiator 1`
   - check: returns an Undo action
   - check: action initiator is 1

## 22_fetch_action_exit_and_invalid — TerminalInputEngine.fetchAction maps exit commands to Exit and unknown input to InvalidInput

- Actor: `TestClient`
- Participants: `TerminalInputEngine`, `Action`

### `22_fetch_action_exit_and_invalid-01`

**Branch / Loop Choices:**
- `alt`: next input line is 'exit'

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Exit action`
   - check: returns an Exit action
   - check: one input line was consumed

### `22_fetch_action_exit_and_invalid-02`

**Branch / Loop Choices:**
- `alt`: next input line is uppercase 'EXIT'

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Exit action`
   - check: returns an Exit action
   - check: one input line was consumed

### `22_fetch_action_exit_and_invalid-03`

**Branch / Loop Choices:**
- `alt`: next input line is an unrecognized command such as 'x'

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `InvalidInput action with initiator -1`
   - check: returns an InvalidInput action
   - check: action initiator is -1
   - check: message is non-empty

## 23_render_board — TerminalRenderingEngine.render writes exactly boardHeight rows of boardWidth map symbols

- Actor: `TestClient`
- Participants: `TerminalRenderingEngine`, `GameState`, `Position`, `Entity`

### `23_render_board-01`

**Branch / Loop Choices:**
- `alt`: state is 3x3 with a Wall, Player 0, Box 0, Empty cells, a destination, and absent null positions

**Test Steps:**
1. `TerminalRenderingEngine.render(state)`
   - check: output contains exactly 3 lines
   - check: each line has exactly 3 characters
   - check: first row is '#A ' with wall, uppercase player letter, and space for the absent position
   - check: second row is 'a.@' with lowercase box letter, empty dot, and unoccupied destination '@'
   - check: third row is '@# ' with destination, wall, and space for the absent position

### `23_render_board-02`

**Branch / Loop Choices:**
- `alt`: state is 1x1 with a Box owned by player 0 occupying the only destination

**Test Steps:**
1. `TerminalRenderingEngine.render(state)`
   - check: output contains exactly 1 line
   - check: line has exactly 1 character
   - check: line is 'a' showing the lowercase box letter

### `23_render_board-03`

**Branch / Loop Choices:**
- `alt`: state is 1x1 with an unoccupied destination

**Test Steps:**
1. `TerminalRenderingEngine.render(state)`
   - check: output contains exactly 1 line
   - check: line has exactly 1 character
   - check: line is '@' showing the destination symbol

## 24_terminal_game_run — TerminalSokobanGame.run renders boards, processes scripted actions, prints feedback, and terminates

- Actor: `TestClient`
- Participants: `TerminalSokobanGame`, `TerminalInputEngine`, `TerminalRenderingEngine`, `GameState`

### `24_terminal_game_run-01`

**Branch / Loop Choices:**
- `alt`: scripted input starts with an Exit command

**Test Steps:**
1. `TerminalSokobanGame.run()`
   - check: output contains the rendered initial board
   - check: output contains the exit feedback message 'Game exits.'
   - check: isExitSpecified is true
   - check: shouldStop returns true

### `24_terminal_game_run-02`

**Branch / Loop Choices:**
- `alt`: scripted input contains a push command that places the final Box on all destinations

**Test Steps:**
1. `TerminalSokobanGame.run()`
   - check: state.isWin returns true
   - check: output contains the win feedback message 'You win.'
   - check: shouldStop returns true
   - check: loop terminates without requiring an Exit command

### `24_terminal_game_run-03`

**Branch / Loop Choices:**
- `alt`: scripted input contains a valid plain move command followed by Exit

**Test Steps:**
1. `TerminalSokobanGame.run()`
   - check: initiating player position changed according to the move command
   - check: output contains the initial board and the updated board after the move
   - check: output contains the exit feedback message 'Game exits.'

### `24_terminal_game_run-04`

**Branch / Loop Choices:**
- `alt`: scripted input contains an invalid command followed by Exit

**Test Steps:**
1. `TerminalSokobanGame.run()`
   - check: output contains the initial rendered board
   - check: output contains the invalid input feedback message 'Invalid Input.'
   - check: output contains a re-rendered board after the invalid input
   - check: output contains the exit feedback message 'Game exits.'
   - check: isExitSpecified is true

### `24_terminal_game_run-05`

**Branch / Loop Choices:**
- `alt`: scripted input pushes a Box, then issues Undo, then Exit

**Test Steps:**
1. `TerminalSokobanGame.run()`
   - check: Box and Player are restored to their original pre-push positions
   - check: output contains the board rendered after the undo
   - check: output contains the exit feedback message 'Game exits.'

