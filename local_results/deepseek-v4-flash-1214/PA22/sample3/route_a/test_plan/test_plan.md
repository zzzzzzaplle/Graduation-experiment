# GraphWalker Test Plan

- Engine: `GraphWalker 4.3.3`
- Generator: `quick_random(edge_coverage(100)) + a_star(reached_vertex(v_start))`
- Seed: `42`

## Summary

| Scenario | Vertices | Edges | Edge Coverage | Test Cases | Time (ms) |
| --- | ---: | ---: | ---: | ---: | ---: |
| `01_move_direction_next_position` | 15 | 18 | 100% (18/18) | 4 | 618 |
| `02_game_map_put_entity_and_player_ids` | 17 | 19 | 100% (19/19) | 3 | 22 |
| `03_game_state_move_and_queries` | 15 | 17 | 100% (17/17) | 3 | 24 |
| `04_checkpoint_and_undo` | 17 | 20 | 100% (20/20) | 4 | 25 |
| `05_win_condition` | 9 | 11 | 100% (11/11) | 3 | 14 |
| `06_process_action_invalid_and_exit` | 9 | 10 | 100% (10/10) | 2 | 13 |
| `07_should_stop_win_condition` | 7 | 8 | 100% (8/8) | 2 | 12 |
| `08_process_action_moves` | 14 | 18 | 100% (18/18) | 5 | 14 |
| `09_process_action_undo` | 11 | 13 | 100% (13/13) | 3 | 9 |
| `10_terminal_input_move_commands` | 19 | 26 | 100% (26/26) | 8 | 11 |
| `11_terminal_input_undo_exit_invalid` | 11 | 14 | 100% (14/14) | 4 | 11 |
| `12_terminal_rendering_engine` | 9 | 11 | 100% (11/11) | 3 | 10 |
| `13_terminal_sokoban_game_run` | 13 | 17 | 100% (17/17) | 5 | 11 |
| **Total** | | | | **49** | |

## 01_move_direction_next_position — Direction moves compute adjacent positions and boundary positions outside the board

- Actor: `TestClient`
- Participants: `Up`, `Down`, `Left`, `Right`, `Position`

### `01_move_direction_next_position-01`

**Branch / Loop Choices:**
- `alt`: currentPosition is on the top edge y=0 and Up is applied

**Test Steps:**
1. `Up.nextPosition(currentPosition)` -> expect return `a new Position`
   - check: returned position has x equal to currentPosition.getX() and y equal to currentPosition.getY() - 1
   - check: currentPosition coordinates are unchanged
2. `Down.nextPosition(currentPosition)` -> expect return `a new Position`
   - check: returned position has x equal to currentPosition.getX() and y equal to currentPosition.getY() + 1
   - check: currentPosition coordinates are unchanged
3. `Left.nextPosition(currentPosition)` -> expect return `a new Position`
   - check: returned position has x equal to currentPosition.getX() - 1 and y equal to currentPosition.getY()
   - check: currentPosition coordinates are unchanged
4. `Right.nextPosition(currentPosition)` -> expect return `a new Position`
   - check: returned position has x equal to currentPosition.getX() + 1 and y equal to currentPosition.getY()
   - check: currentPosition coordinates are unchanged
5. `Up.nextPosition(topEdgePosition)` -> expect return `a new Position outside the board`
   - check: returned position has y equal to -1 and the same x as topEdgePosition
   - check: topEdgePosition y is still 0

### `01_move_direction_next_position-02`

**Branch / Loop Choices:**
- `alt`: currentPosition is on the left edge x=0 and Left is applied

**Test Steps:**
1. `Up.nextPosition(currentPosition)` -> expect return `a new Position`
   - check: returned position has x equal to currentPosition.getX() and y equal to currentPosition.getY() - 1
   - check: currentPosition coordinates are unchanged
2. `Down.nextPosition(currentPosition)` -> expect return `a new Position`
   - check: returned position has x equal to currentPosition.getX() and y equal to currentPosition.getY() + 1
   - check: currentPosition coordinates are unchanged
3. `Left.nextPosition(currentPosition)` -> expect return `a new Position`
   - check: returned position has x equal to currentPosition.getX() - 1 and y equal to currentPosition.getY()
   - check: currentPosition coordinates are unchanged
4. `Right.nextPosition(currentPosition)` -> expect return `a new Position`
   - check: returned position has x equal to currentPosition.getX() + 1 and y equal to currentPosition.getY()
   - check: currentPosition coordinates are unchanged
5. `Left.nextPosition(leftEdgePosition)` -> expect return `a new Position outside the board`
   - check: returned position has x equal to -1 and the same y as leftEdgePosition
   - check: leftEdgePosition x is still 0

### `01_move_direction_next_position-03`

**Branch / Loop Choices:**
- `alt`: currentPosition is on the right edge x=width-1 and Right is applied

**Test Steps:**
1. `Up.nextPosition(currentPosition)` -> expect return `a new Position`
   - check: returned position has x equal to currentPosition.getX() and y equal to currentPosition.getY() - 1
   - check: currentPosition coordinates are unchanged
2. `Down.nextPosition(currentPosition)` -> expect return `a new Position`
   - check: returned position has x equal to currentPosition.getX() and y equal to currentPosition.getY() + 1
   - check: currentPosition coordinates are unchanged
3. `Left.nextPosition(currentPosition)` -> expect return `a new Position`
   - check: returned position has x equal to currentPosition.getX() - 1 and y equal to currentPosition.getY()
   - check: currentPosition coordinates are unchanged
4. `Right.nextPosition(currentPosition)` -> expect return `a new Position`
   - check: returned position has x equal to currentPosition.getX() + 1 and y equal to currentPosition.getY()
   - check: currentPosition coordinates are unchanged
5. `Right.nextPosition(rightEdgePosition)` -> expect return `a new Position outside the board`
   - check: returned position has x equal to rightEdgePosition.getX() + 1 and the same y
   - check: rightEdgePosition coordinates are unchanged

### `01_move_direction_next_position-04`

**Branch / Loop Choices:**
- `alt`: currentPosition is on the bottom edge y=height-1 and Down is applied

**Test Steps:**
1. `Up.nextPosition(currentPosition)` -> expect return `a new Position`
   - check: returned position has x equal to currentPosition.getX() and y equal to currentPosition.getY() - 1
   - check: currentPosition coordinates are unchanged
2. `Down.nextPosition(currentPosition)` -> expect return `a new Position`
   - check: returned position has x equal to currentPosition.getX() and y equal to currentPosition.getY() + 1
   - check: currentPosition coordinates are unchanged
3. `Left.nextPosition(currentPosition)` -> expect return `a new Position`
   - check: returned position has x equal to currentPosition.getX() - 1 and y equal to currentPosition.getY()
   - check: currentPosition coordinates are unchanged
4. `Right.nextPosition(currentPosition)` -> expect return `a new Position`
   - check: returned position has x equal to currentPosition.getX() + 1 and y equal to currentPosition.getY()
   - check: currentPosition coordinates are unchanged
5. `Down.nextPosition(bottomEdgePosition)` -> expect return `a new Position outside the board`
   - check: returned position has y equal to bottomEdgePosition.getY() + 1 and the same x
   - check: bottomEdgePosition coordinates are unchanged

## 02_game_map_put_entity_and_player_ids — GameMap stores and clears entities and reports unique player IDs

- Actor: `TestClient`
- Participants: `GameMap`, `Position`, `Player`, `Box`, `Empty`

### `02_game_map_put_entity_and_player_ids-01`

**Branch / Loop Choices:**
- `alt`: the map has no Player entities, only Box and Empty entities

**Test Steps:**
1. `GameMap.putEntity(boxPosition, boxEntity)`
   - check: getMap().get(boxPosition) equals boxEntity
2. `GameMap.putEntity(emptyPosition, emptyEntity)`
   - check: getMap().get(emptyPosition) equals emptyEntity
   - check: getMap().get(boxPosition) is unchanged
3. `GameMap.getPlayerIds()` -> expect return `an empty EList`
   - check: returned list is empty
   - check: map is not modified by the query

### `02_game_map_put_entity_and_player_ids-02`

**Branch / Loop Choices:**
- `alt`: two distinct players are placed at different map positions

**Test Steps:**
1. `GameMap.putEntity(positionA, playerWithId0)`
   - check: getMap().get(positionA) equals playerWithId0
2. `GameMap.putEntity(positionB, playerWithId1)`
   - check: getMap().get(positionB) equals playerWithId1
   - check: getMap().get(positionA) equals playerWithId0
3. `GameMap.getPlayerIds()` -> expect return `EList containing two unique IDs`
   - check: returned list has size 2
   - check: returned list contains 0 and 1
   - check: returned list contains no duplicates
4. `GameMap.putEntity(positionA, null)`
   - check: getMap().get(positionA) is null
   - check: getMap().get(positionB) equals playerWithId1
5. `GameMap.getPlayerIds()` -> expect return `EList containing only player 1`
   - check: returned list has size 1
   - check: returned list contains 1 and does not contain 0

### `02_game_map_put_entity_and_player_ids-03`

**Branch / Loop Choices:**
- `alt`: two Player entities share the same player ID

**Test Steps:**
1. `GameMap.putEntity(positionA, firstPlayerWithId0)`
   - check: getMap().get(positionA) equals firstPlayerWithId0
2. `GameMap.putEntity(positionB, secondPlayerWithId0)`
   - check: getMap().get(positionB) equals secondPlayerWithId0
3. `GameMap.getPlayerIds()` -> expect return `EList with one unique ID`
   - check: returned list has size 1
   - check: returned list contains 0 exactly once

## 03_game_state_move_and_queries — GameState moves players and boxes into empty cells and answers entity position queries

- Actor: `TestClient`
- Participants: `GameState`, `Position`, `Player`, `Box`, `Empty`

### `03_game_state_move_and_queries-01`

**Branch / Loop Choices:**
- `alt`: a Player moves from an occupied cell to an adjacent Empty cell

**Test Steps:**
1. `GameState.move(playerFrom, playerTo)`
   - check: getEntity(playerTo) is a Player with id 0
   - check: getEntity(playerFrom) is an Empty instance
   - check: currentTransition contains exactly one move from playerFrom to playerTo
   - check: undoQuota is unchanged
2. `GameState.getPlayerPositionById(0)` -> expect return `the new player position`
   - check: returned position equals playerTo
   - check: returned position coordinates match playerTo coordinates
3. `GameState.getAllPlayerPositions()` -> expect return `EList of player positions`
   - check: returned list has size 1
   - check: returned list contains playerTo and does not contain playerFrom
4. `GameState.getEntity(playerTo)` -> expect return `the Player entity`
   - check: returned entity is an instance of Player
   - check: returned entity id equals 0

### `03_game_state_move_and_queries-02`

**Branch / Loop Choices:**
- `alt`: a Box moves from an occupied cell to an adjacent Empty cell

**Test Steps:**
1. `GameState.move(boxFrom, boxTo)`
   - check: getEntity(boxTo) is a Box with the original owner player id
   - check: getEntity(boxFrom) is an Empty instance
   - check: currentTransition contains exactly one move from boxFrom to boxTo
   - check: all player positions remain unchanged
2. `GameState.getAllPlayerPositions()` -> expect return `EList containing unchanged player position`
   - check: returned list has size 1
   - check: returned list contains the original player position

### `03_game_state_move_and_queries-03`

**Branch / Loop Choices:**
- `alt`: queried player ID does not exist or is outside [0,25] and queried position is outside the board

**Test Steps:**
1. `GameState.getPlayerPositionById(missingId)`
   - check: returned position is null
2. `GameState.getPlayerPositionById(40)`
   - check: returned position is null
3. `GameState.getEntity(outOfBoundsPosition)`
   - check: returned entity is null
   - check: existing player position is unchanged

## 04_checkpoint_and_undo — GameState checkpoint records pending moves and undo restores positions with quota handling

- Actor: `TestClient`
- Participants: `GameState`, `Position`, `Player`, `Box`, `Empty`

### `04_checkpoint_and_undo-01`

**Branch / Loop Choices:**
- `alt`: a box push recorded two moves and undoQuota is a positive finite value

**Test Steps:**
1. `GameState.move(boxFrom, boxTo)`
   - check: getEntity(boxTo) is a Box
   - check: getEntity(boxFrom) is Empty
   - check: currentTransition contains the box move
2. `GameState.move(playerFrom, playerTo)`
   - check: getEntity(playerTo) is the Player
   - check: getEntity(playerFrom) is Empty
   - check: currentTransition contains both moves
3. `GameState.checkpoint()`
   - check: history has size 1
   - check: currentTransition has no moves
   - check: undoQuota is unchanged by checkpoint
4. `GameState.undo()`
   - check: getEntity(boxFrom) is the Box at its original position
   - check: getEntity(playerFrom) is the Player at its original position
   - check: getEntity(boxTo) is Empty
   - check: getEntity(playerTo) is Empty
   - check: history is empty
   - check: currentTransition has no moves
   - check: undoQuota decreased by 1

### `04_checkpoint_and_undo-02`

**Branch / Loop Choices:**
- `alt`: a checkpoint exists and undoQuota is unlimited (-1)

**Test Steps:**
1. `GameState.move(boxFrom, boxTo)`
   - check: getEntity(boxTo) is a Box
2. `GameState.move(playerFrom, playerTo)`
   - check: getEntity(playerTo) is the Player
3. `GameState.checkpoint()`
   - check: history has size 1
   - check: currentTransition has no moves
4. `GameState.undo()`
   - check: Box is restored to boxFrom
   - check: Player is restored to playerFrom
   - check: undoQuota is still -1
   - check: history is empty

### `04_checkpoint_and_undo-03`

**Branch / Loop Choices:**
- `alt`: a finite positive undoQuota is set but history has no checkpoint

**Test Steps:**
1. `GameState.undo()`
   - check: undoQuota is unchanged
   - check: history remains empty
   - check: currentTransition has no moves
   - check: all entity positions are unchanged

### `04_checkpoint_and_undo-04`

**Branch / Loop Choices:**
- `alt`: currentTransition has no recorded moves when checkpoint is called

**Test Steps:**
1. `GameState.checkpoint()`
   - check: history size is unchanged
   - check: currentTransition has no moves
   - check: undoQuota is unchanged
   - check: all entity positions are unchanged

## 05_win_condition — GameState win condition depends on every destination holding a Box

- Actor: `TestClient`
- Participants: `GameState`, `Position`, `Box`, `Empty`, `Player`

### `05_win_condition-01`

**Branch / Loop Choices:**
- `alt`: every destination position currently contains a Box

**Test Steps:**
1. `GameState.isWin()` -> expect return `true`
   - check: returned value is true
   - check: all destination positions still contain Box entities after the call

### `05_win_condition-02`

**Branch / Loop Choices:**
- `alt`: one destination is empty while another destination contains a Box

**Test Steps:**
1. `GameState.isWin()` -> expect return `false`
   - check: returned value is false
   - check: destination entities are unchanged after the call

### `05_win_condition-03`

**Branch / Loop Choices:**
- `alt`: a destination is occupied by a Player instead of a Box

**Test Steps:**
1. `GameState.isWin()` -> expect return `false`
   - check: returned value is false

## 06_process_action_invalid_and_exit — AbstractSokobanGame processes InvalidInput and Exit actions and updates stop state

- Actor: `TestClient`
- Participants: `AbstractSokobanGame`, `InvalidInput`, `Exit`, `Failed`, `Success`, `GameState`

### `06_process_action_invalid_and_exit-01`

**Branch / Loop Choices:**
- `alt`: action is InvalidInput with initiator -1 and a non-empty message

**Test Steps:**
1. `AbstractSokobanGame.processAction(invalidInputAction)` -> expect return `a Failed ActionResult`
   - check: result is an instance of Failed
   - check: Failed.getReason() is non-null and non-empty
   - check: result.getAction() equals invalidInputAction
   - check: isExitSpecified is still false
   - check: all entity positions, history size, and undoQuota are unchanged
2. `AbstractSokobanGame.shouldStop()` -> expect return `false`
   - check: returned value is false when the game is not won and no Exit was processed

### `06_process_action_invalid_and_exit-02`

**Branch / Loop Choices:**
- `alt`: action is Exit

**Test Steps:**
1. `AbstractSokobanGame.processAction(exitAction)` -> expect return `a Success ActionResult`
   - check: result is an instance of Success
   - check: result.getAction() equals exitAction
   - check: isExitSpecified is true
   - check: all entity positions and undoQuota are unchanged
2. `AbstractSokobanGame.shouldStop()` -> expect return `true`
   - check: returned value is true after Exit was processed

## 07_should_stop_win_condition — AbstractSokobanGame shouldStop returns true when game state is won

- Actor: `TestClient`
- Participants: `AbstractSokobanGame`, `GameState`, `Position`, `Box`

### `07_should_stop_win_condition-01`

**Branch / Loop Choices:**
- `alt`: at least one destination is not occupied by a Box and no Exit was processed

**Test Steps:**
1. `AbstractSokobanGame.shouldStop()` -> expect return `false`
   - check: returned value is false
   - check: isExitSpecified is false

### `07_should_stop_win_condition-02`

**Branch / Loop Choices:**
- `alt`: all destinations are occupied by Boxes and no Exit was processed

**Test Steps:**
1. `AbstractSokobanGame.shouldStop()` -> expect return `true`
   - check: returned value is true
   - check: isExitSpecified is still false

## 08_process_action_moves — AbstractSokobanGame validates plain moves, box pushes, and blocked move failures

- Actor: `TestClient`
- Participants: `AbstractSokobanGame`, `Up`, `Down`, `Left`, `Right`, `GameState`, `Player`, `Box`, `Empty`, `Wall`, `Failed`, `Success`

### `08_process_action_moves-01`

**Branch / Loop Choices:**
- `alt`: initiating player pushes an owned adjacent Box into an Empty cell

**Test Steps:**
1. `AbstractSokobanGame.processAction(rightAction)` -> expect return `a Success ActionResult`
   - check: result is an instance of Success
   - check: result.getAction() equals rightAction
   - check: the Box moved to the cell behind it
   - check: the player moved into the Box's previous cell
   - check: the player's original cell contains Empty
   - check: history size increased by 1 because pushing records a checkpoint
   - check: currentTransition has no pending moves after the checkpoint
   - check: the Box entity is preserved with the same owner player id
   - check: undoQuota is unchanged

### `08_process_action_moves-02`

**Branch / Loop Choices:**
- `alt`: initiating player moves into an adjacent Empty cell

**Test Steps:**
1. `Up.setInitiator(0)`
   - check: Up.getInitiator() equals 0
2. `AbstractSokobanGame.processAction(upAction)` -> expect return `a Success ActionResult`
   - check: result is an instance of Success
   - check: result.getAction() equals upAction
   - check: player position moved one cell up to the Empty cell
   - check: the player's previous position contains an Empty entity
   - check: history size is unchanged because a plain step does not checkpoint
   - check: currentTransition contains exactly one move from the previous player position to the new player position
   - check: undoQuota is unchanged

### `08_process_action_moves-03`

**Branch / Loop Choices:**
- `alt`: the target cell contains another Player or the space behind the pushed Box is not Empty

**Test Steps:**
1. `AbstractSokobanGame.processAction(blockedMoveAction)` -> expect return `a Failed ActionResult`
   - check: result is an instance of Failed
   - check: Failed.getReason() is non-null and non-empty
   - check: player and box positions are unchanged
   - check: history size is unchanged
   - check: currentTransition has no moves
   - check: undoQuota is unchanged

### `08_process_action_moves-04`

**Branch / Loop Choices:**
- `alt`: the target cell in the move direction is a Wall

**Test Steps:**
1. `AbstractSokobanGame.processAction(moveActionTowardWall)` -> expect return `a Failed ActionResult`
   - check: result is an instance of Failed
   - check: Failed.getReason() is non-null and non-empty
   - check: result.getAction() equals moveActionTowardWall
   - check: player position is unchanged
   - check: history size is unchanged
   - check: currentTransition has no moves
   - check: undoQuota is unchanged

### `08_process_action_moves-05`

**Branch / Loop Choices:**
- `alt`: the initiating player ID does not exist on the board

**Test Steps:**
1. `AbstractSokobanGame.processAction(moveActionFromMissingPlayer)` -> expect return `a Failed ActionResult`
   - check: result is an instance of Failed
   - check: Failed.getReason() is non-null and non-empty
   - check: all entity positions are unchanged
   - check: history size is unchanged
   - check: currentTransition has no moves
   - check: undoQuota is unchanged

## 09_process_action_undo — AbstractSokobanGame processAction handles Undo quotas and restores checkpointed positions

- Actor: `TestClient`
- Participants: `AbstractSokobanGame`, `Undo`, `GameState`, `Position`, `Player`, `Box`, `Failed`, `Success`

### `09_process_action_undo-01`

**Branch / Loop Choices:**
- `alt`: undoQuota is 0 when Undo is processed

**Test Steps:**
1. `AbstractSokobanGame.processAction(undoAction)` -> expect return `a Failed ActionResult`
   - check: result is an instance of Failed
   - check: Failed.getReason() is non-null and non-empty
   - check: result.getAction() equals undoAction
   - check: undoQuota remains 0
   - check: all entity positions are unchanged
   - check: history size is unchanged

### `09_process_action_undo-02`

**Branch / Loop Choices:**
- `alt`: undoQuota is unlimited (-1), a box push checkpoint exists, and Undo is processed

**Test Steps:**
1. `AbstractSokobanGame.processAction(pushAction)` -> expect return `a Success ActionResult`
   - check: result is an instance of Success
   - check: history size increased by 1
2. `AbstractSokobanGame.processAction(undoAction)` -> expect return `a Success ActionResult`
   - check: result is an instance of Success
   - check: Box and Player are restored to their pre-push positions
   - check: undoQuota remains -1

### `09_process_action_undo-03`

**Branch / Loop Choices:**
- `alt`: undoQuota is positive, a box push checkpoint exists, and Undo is processed

**Test Steps:**
1. `AbstractSokobanGame.processAction(pushAction)` -> expect return `a Success ActionResult`
   - check: result is an instance of Success
   - check: history size increased by 1
   - check: Box and Player moved to their pushed positions
2. `AbstractSokobanGame.processAction(undoAction)` -> expect return `a Success ActionResult`
   - check: result is an instance of Success
   - check: result.getAction() equals undoAction
   - check: Box and Player are restored to their pre-push positions
   - check: the target cells are Empty
   - check: history is empty after undo
   - check: undoQuota decreased by 1

## 10_terminal_input_move_commands — TerminalInputEngine maps case-insensitive movement command lines to Move actions for both players

- Actor: `TestClient`
- Participants: `TerminalInputEngine`, `Up`, `Down`, `Left`, `Right`

### `10_terminal_input_move_commands-01`

**Branch / Loop Choices:**
- `alt`: the next input line is K or k for player 1

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `an Up action`
   - check: returned action is an instance of Up
   - check: returned action initiator equals 1

### `10_terminal_input_move_commands-02`

**Branch / Loop Choices:**
- `alt`: the next input line is A or a for player 0

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `a Left action`
   - check: returned action is an instance of Left
   - check: returned action initiator equals 0

### `10_terminal_input_move_commands-03`

**Branch / Loop Choices:**
- `alt`: the next input line is J or j for player 1

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `a Down action`
   - check: returned action is an instance of Down
   - check: returned action initiator equals 1

### `10_terminal_input_move_commands-04`

**Branch / Loop Choices:**
- `alt`: the next input line is D or d for player 0

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `a Right action`
   - check: returned action is an instance of Right
   - check: returned action initiator equals 0

### `10_terminal_input_move_commands-05`

**Branch / Loop Choices:**
- `alt`: the next input line is W or w for player 0

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `an Up action`
   - check: returned action is an instance of Up
   - check: returned action initiator equals 0
   - check: exactly one input line was consumed

### `10_terminal_input_move_commands-06`

**Branch / Loop Choices:**
- `alt`: the next input line is S or s for player 0

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `a Down action`
   - check: returned action is an instance of Down
   - check: returned action initiator equals 0

### `10_terminal_input_move_commands-07`

**Branch / Loop Choices:**
- `alt`: the next input line is H or h for player 1

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `a Left action`
   - check: returned action is an instance of Left
   - check: returned action initiator equals 1

### `10_terminal_input_move_commands-08`

**Branch / Loop Choices:**
- `alt`: the next input line is L or l for player 1

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `a Right action`
   - check: returned action is an instance of Right
   - check: returned action initiator equals 1

## 11_terminal_input_undo_exit_invalid — TerminalInputEngine maps undo, exit, and invalid input lines to corresponding actions

- Actor: `TestClient`
- Participants: `TerminalInputEngine`, `Undo`, `Exit`, `InvalidInput`

### `11_terminal_input_undo_exit_invalid-01`

**Branch / Loop Choices:**
- `alt`: the next input line is R or r for player 0

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `an Undo action`
   - check: returned action is an instance of Undo
   - check: returned action initiator equals 0
   - check: terminalScanner consumed exactly one line

### `11_terminal_input_undo_exit_invalid-02`

**Branch / Loop Choices:**
- `alt`: the next input line is U or u for player 1

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `an Undo action`
   - check: returned action is an instance of Undo
   - check: returned action initiator equals 1

### `11_terminal_input_undo_exit_invalid-03`

**Branch / Loop Choices:**
- `alt`: the next input line is not a recognized command

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `an InvalidInput action`
   - check: returned action is an instance of InvalidInput
   - check: returned action initiator equals -1
   - check: InvalidInput.getMessage() equals StringResources.INVALID_INPUT_MESSAGE

### `11_terminal_input_undo_exit_invalid-04`

**Branch / Loop Choices:**
- `alt`: the next input line is exit in any letter case

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `an Exit action`
   - check: returned action is an instance of Exit
   - check: terminalScanner consumed exactly one line

## 12_terminal_rendering_engine — TerminalRenderingEngine renders exact board grid with symbols, destinations, precedence, and spaces for null positions

- Actor: `TestClient`
- Participants: `TerminalRenderingEngine`, `GameState`, `Position`, `Wall`, `Empty`, `Player`, `Box`

### `12_terminal_rendering_engine-01`

**Branch / Loop Choices:**
- `alt`: state contains walls, empty cells, destinations, a player, and a box

**Test Steps:**
1. `TerminalRenderingEngine.render(state)` -> expect return `void with board written to outputStream`
   - check: output contains exactly boardHeight lines for the render call
   - check: each rendered line contains exactly boardWidth characters
   - check: walls render as '#'
   - check: empty non-destination cells render as '.'
   - check: empty destination cells render as '@'
   - check: player cells render as the uppercase letter matching their player ID
   - check: box cells render as the lowercase letter matching their owner player ID
   - check: no header, footer, column separators, or extra blank lines are written

### `12_terminal_rendering_engine-02`

**Branch / Loop Choices:**
- `alt`: a destination is occupied by a Player and another destination is occupied by a Box

**Test Steps:**
1. `TerminalRenderingEngine.render(stateWithOccupiedDestinations)` -> expect return `void with board written to outputStream`
   - check: destination occupied by a Player renders as the uppercase player letter rather than '@'
   - check: destination occupied by a Box renders as the lowercase box letter rather than '@'
   - check: remaining empty destination renders as '@'

### `12_terminal_rendering_engine-03`

**Branch / Loop Choices:**
- `alt`: a grid position is absent (null) in the state entities map

**Test Steps:**
1. `TerminalRenderingEngine.render(stateWithNullCell)` -> expect return `void with board written to outputStream`
   - check: absent grid position renders as a single space character ' '
   - check: total rendered lines equals boardHeight
   - check: each rendered line still has boardWidth characters

## 13_terminal_sokoban_game_run — TerminalSokobanGame run loop renders initial board, processes scripted actions, prints feedback, and stops on exit or win

- Actor: `TestClient`
- Participants: `TerminalSokobanGame`, `TerminalInputEngine`, `TerminalRenderingEngine`, `GameState`

### `13_terminal_sokoban_game_run-01`

**Branch / Loop Choices:**
- `alt`: scripted input performs a valid plain move followed by exit

**Test Steps:**
1. `TerminalSokobanGame.run()`
   - check: output starts with the initial rendered board
   - check: output contains the rendered board after the player moved
   - check: output contains StringResources.GAME_EXIT_MESSAGE
   - check: isExitSpecified is true
   - check: shouldStop() is true
   - check: player position reflects the applied move

### `13_terminal_sokoban_game_run-02`

**Branch / Loop Choices:**
- `alt`: scripted input performs undo when undoQuota is 0 followed by exit

**Test Steps:**
1. `TerminalSokobanGame.run()`
   - check: output contains undo quota run-out feedback message
   - check: undoQuota remains 0
   - check: output contains StringResources.GAME_EXIT_MESSAGE
   - check: entity positions are unchanged by the failed undo

### `13_terminal_sokoban_game_run-03`

**Branch / Loop Choices:**
- `alt`: scripted input performs a box push that places all boxes on destinations before any exit

**Test Steps:**
1. `TerminalSokobanGame.run()`
   - check: output contains StringResources.WIN_MESSAGE
   - check: state.isWin() is true
   - check: shouldStop() is true
   - check: no further input actions are processed after the winning action

### `13_terminal_sokoban_game_run-04`

**Branch / Loop Choices:**
- `alt`: scripted input performs an invalid command followed by exit

**Test Steps:**
1. `TerminalSokobanGame.run()`
   - check: output contains the initial rendered board
   - check: output contains StringResources.INVALID_INPUT_MESSAGE
   - check: output contains StringResources.GAME_EXIT_MESSAGE
   - check: entity positions are unchanged by the invalid action
   - check: isExitSpecified is true

### `13_terminal_sokoban_game_run-05`

**Branch / Loop Choices:**
- `alt`: scripted input performs a box push and then undo with unlimited quota followed by exit

**Test Steps:**
1. `TerminalSokobanGame.run()`
   - check: output contains an initial board, a board after the push, and a board after undo
   - check: output contains StringResources.GAME_EXIT_MESSAGE
   - check: Box and Player are restored to their pre-push positions
   - check: undoQuota remains -1

