# GraphWalker Test Plan

- Engine: `GraphWalker 4.3.3`
- Generator: `quick_random(edge_coverage(100)) + a_star(reached_vertex(v_start))`
- Seed: `42`

## Summary

| Scenario | Vertices | Edges | Edge Coverage | Test Cases | Time (ms) |
| --- | ---: | ---: | ---: | ---: | ---: |
| `01_should_stop_conditions` | 9 | 11 | 100% (11/11) | 3 | 653 |
| `02_process_move_plain_and_blocked` | 13 | 17 | 100% (17/17) | 5 | 50 |
| `03_process_push_box_checkpoint_and_undo` | 8 | 9 | 100% (9/9) | 2 | 32 |
| `04_process_move_missing_player` | 7 | 8 | 100% (8/8) | 2 | 24 |
| `05_process_invalid_exit_and_null` | 9 | 11 | 100% (11/11) | 3 | 19 |
| `06_process_action_undo` | 13 | 17 | 100% (17/17) | 5 | 18 |
| `07_state_move_and_checkpoint` | 8 | 9 | 100% (9/9) | 2 | 16 |
| `08_state_undo_paths` | 11 | 14 | 100% (14/14) | 4 | 15 |
| `09_state_win_check` | 9 | 11 | 100% (11/11) | 3 | 12 |
| `10_state_player_queries` | 9 | 10 | 100% (10/10) | 2 | 14 |
| `11_state_get_entity` | 7 | 8 | 100% (8/8) | 2 | 12 |
| `12_map_put_entity` | 7 | 8 | 100% (8/8) | 2 | 14 |
| `13_map_get_player_ids` | 7 | 8 | 100% (8/8) | 2 | 16 |
| `14_terminal_input_commands` | 29 | 41 | 100% (41/41) | 13 | 20 |
| `15_rendering_engine_render` | 7 | 8 | 100% (8/8) | 2 | 10 |
| `16_terminal_run_exit` | 7 | 8 | 100% (8/8) | 2 | 16 |
| `17_terminal_run_win` | 7 | 8 | 100% (8/8) | 2 | 7 |
| `18_directional_next_positions` | 12 | 14 | 100% (14/14) | 3 | 7 |
| **Total** | | | | **59** | |

## 01_should_stop_conditions — Game stops only when Exit was processed or the win condition holds

- Actor: `TestClient`
- Participants: `TerminalSokobanGame`, `GameState`

### `01_should_stop_conditions-01`

**Branch / Loop Choices:**
- `alt`: isExitSpecified is true

**Test Steps:**
1. `AbstractSokobanGame.shouldStop()` -> expect return `true`
   - check: shouldStop() returns true because an Exit action has already been processed
   - check: isExitSpecified remains true

### `01_should_stop_conditions-02`

**Branch / Loop Choices:**
- `alt`: isExitSpecified is false and every destination position currently contains a Box

**Test Steps:**
1. `AbstractSokobanGame.shouldStop()` -> expect return `true`
   - check: shouldStop() returns true because state.isWin() is true
   - check: isExitSpecified remains false

### `01_should_stop_conditions-03`

**Branch / Loop Choices:**
- `alt`: isExitSpecified is false and at least one destination is not occupied by a Box

**Test Steps:**
1. `AbstractSokobanGame.shouldStop()` -> expect return `false`
   - check: shouldStop() returns false
   - check: state.isWin() is false

## 02_process_move_plain_and_blocked — Processing a Move action for a valid plain step and for blocked targets

- Actor: `TestClient`
- Participants: `AbstractSokobanGame`, `GameState`, `Move`, `Success`, `Failed`

### `02_process_move_plain_and_blocked-01`

**Branch / Loop Choices:**
- `alt`: The target cell adjacent to the initiating player contains Empty

**Test Steps:**
1. `AbstractSokobanGame.processAction(action)` -> expect return `Success`
   - check: result is an instance of Success
   - check: result.getAction() is the processed Move action
   - check: the initiating player is now at the target position
   - check: the origin position now contains an Empty entity
   - check: history size is unchanged because a plain step does not create a checkpoint
   - check: currentTransition records the plain move

### `02_process_move_plain_and_blocked-02`

**Branch / Loop Choices:**
- `alt`: The target cell contains another Player

**Test Steps:**
1. `AbstractSokobanGame.processAction(action)` -> expect return `Failed`
   - check: result is an instance of Failed with a non-empty reason
   - check: the initiating player remains at its original position
   - check: the other Player remains at its original position
   - check: history size is unchanged

### `02_process_move_plain_and_blocked-03`

**Branch / Loop Choices:**
- `alt`: The target cell contains a Box owned by another player

**Test Steps:**
1. `AbstractSokobanGame.processAction(action)` -> expect return `Failed`
   - check: result is an instance of Failed with a non-empty reason
   - check: the initiating player remains at its original position
   - check: the blocking Box remains at its original position
   - check: history size is unchanged

### `02_process_move_plain_and_blocked-04`

**Branch / Loop Choices:**
- `alt`: The target cell contains a Wall

**Test Steps:**
1. `AbstractSokobanGame.processAction(action)` -> expect return `Failed`
   - check: result is an instance of Failed with a non-empty reason
   - check: the initiating player remains at its original position
   - check: history size is unchanged
   - check: no move is recorded in currentTransition

### `02_process_move_plain_and_blocked-05`

**Branch / Loop Choices:**
- `alt`: The target cell is outside the board or absent from the entity map

**Test Steps:**
1. `AbstractSokobanGame.processAction(action)` -> expect return `Failed`
   - check: result is an instance of Failed with a non-empty reason
   - check: the initiating player remains at its original position
   - check: history size is unchanged
   - check: isExitSpecified remains false

## 03_process_push_box_checkpoint_and_undo — Pushing an owned Box checkpoints state, and Undo reverts the push

- Actor: `TestClient`
- Participants: `AbstractSokobanGame`, `GameState`, `Move`, `Undo`, `Success`, `Failed`

### `03_process_push_box_checkpoint_and_undo-01`

**Branch / Loop Choices:**
- `alt`: The cell behind the owned Box is not Empty, such as a Wall or another Box

**Test Steps:**
1. `AbstractSokobanGame.processAction(moveAction)` -> expect return `Failed`
   - check: result is an instance of Failed with a non-empty reason
   - check: the player remains at its original position
   - check: the Box remains at its original position
   - check: history size is unchanged
   - check: undoQuota is unchanged

### `03_process_push_box_checkpoint_and_undo-02`

**Branch / Loop Choices:**
- `alt`: The player pushes its own Box toward an Empty cell while undoQuota is finite and positive

**Test Steps:**
1. `AbstractSokobanGame.processAction(moveAction)` -> expect return `Success`
   - check: result is an instance of Success
   - check: the Box is now at the cell that was behind its original position
   - check: the player is now at the Box's original position
   - check: history size increased by exactly one
   - check: currentTransition is empty after the push was checkpointed
2. `AbstractSokobanGame.processAction(undoAction)` -> expect return `Success`
   - check: result is an instance of Success
   - check: the Box is restored to its original position
   - check: the player is restored to its original position
   - check: history is empty
   - check: undoQuota is one less than before the undo

## 04_process_move_missing_player — Move actions fail when the initiating player is not present on the board

- Actor: `TestClient`
- Participants: `AbstractSokobanGame`, `GameState`, `Move`, `Failed`

### `04_process_move_missing_player-01`

**Branch / Loop Choices:**
- `alt`: The Move initiator id is outside the player id range 0 through 25, such as -1

**Test Steps:**
1. `AbstractSokobanGame.processAction(moveAction)` -> expect return `Failed`
   - check: result is an instance of Failed with a non-empty reason
   - check: all board entities remain in their original positions
   - check: history size is unchanged
   - check: isExitSpecified remains false

### `04_process_move_missing_player-02`

**Branch / Loop Choices:**
- `alt`: The Move initiator id does not match any Player on the board

**Test Steps:**
1. `AbstractSokobanGame.processAction(moveAction)` -> expect return `Failed`
   - check: result is an instance of Failed with a non-empty reason
   - check: all board entities remain in their original positions
   - check: history size is unchanged
   - check: currentTransition is empty
   - check: isExitSpecified remains false

## 05_process_invalid_exit_and_null — Processing InvalidInput, Exit, and null actions

- Actor: `TestClient`
- Participants: `AbstractSokobanGame`, `GameState`, `InvalidInput`, `Exit`, `Success`, `Failed`

### `05_process_invalid_exit_and_null-01`

**Branch / Loop Choices:**
- `alt`: The action is an InvalidInput action

**Test Steps:**
1. `AbstractSokobanGame.processAction(invalidAction)` -> expect return `Failed`
   - check: result is an instance of Failed with a non-empty reason
   - check: result.getAction() is the InvalidInput action
   - check: all board entities remain in their original positions
   - check: history size is unchanged
   - check: isExitSpecified remains false

### `05_process_invalid_exit_and_null-02`

**Branch / Loop Choices:**
- `alt`: The action is an Exit action

**Test Steps:**
1. `AbstractSokobanGame.processAction(exitAction)` -> expect return `Success`
   - check: result is an instance of Success
   - check: result.getAction() is the Exit action
   - check: isExitSpecified becomes true
   - check: all board entities remain in their original positions
   - check: history size is unchanged

### `05_process_invalid_exit_and_null-03`

**Branch / Loop Choices:**
- `alt`: The action is null

**Test Steps:**
1. `AbstractSokobanGame.processAction(null)` -> expect return `Failed`
   - check: result is an instance of Failed with a non-empty reason
   - check: all board entities remain in their original positions
   - check: history size is unchanged
   - check: isExitSpecified remains false

## 06_process_action_undo — Processing Undo actions across undo quota and history states

- Actor: `TestClient`
- Participants: `AbstractSokobanGame`, `GameState`, `Undo`, `Success`, `Failed`

### `06_process_action_undo-01`

**Branch / Loop Choices:**
- `alt`: The action is Undo and undoQuota is 0

**Test Steps:**
1. `AbstractSokobanGame.processAction(undoAction)` -> expect return `Failed`
   - check: result is an instance of Failed with a non-empty reason
   - check: all board entities remain in their original positions
   - check: history size is unchanged
   - check: undoQuota remains 0

### `06_process_action_undo-02`

**Branch / Loop Choices:**
- `alt`: The action is Undo, undoQuota is positive, and only uncheckpointed moves are present

**Test Steps:**
1. `AbstractSokobanGame.processAction(undoAction)` -> expect return `Success`
   - check: result is an instance of Success
   - check: board entities are restored to the positions before the uncheckpointed moves
   - check: history is unchanged
   - check: undoQuota is unchanged

### `06_process_action_undo-03`

**Branch / Loop Choices:**
- `alt`: The action is Undo, undoQuota is -1 (unlimited), and history contains a checkpoint

**Test Steps:**
1. `AbstractSokobanGame.processAction(undoAction)` -> expect return `Success`
   - check: result is an instance of Success
   - check: board entities are restored to the state before the checkpointed push
   - check: history size decreased by one
   - check: undoQuota remains -1

### `06_process_action_undo-04`

**Branch / Loop Choices:**
- `alt`: The action is Undo, undoQuota is finite and positive, and history contains a checkpoint

**Test Steps:**
1. `AbstractSokobanGame.processAction(undoAction)` -> expect return `Success`
   - check: result is an instance of Success
   - check: board entities are restored to the state before the checkpointed push
   - check: history size decreased by one
   - check: undoQuota is one less than before the undo

### `06_process_action_undo-05`

**Branch / Loop Choices:**
- `alt`: The action is Undo, undoQuota is positive, and there are no recorded moves or checkpoints

**Test Steps:**
1. `AbstractSokobanGame.processAction(undoAction)` -> expect return `Success`
   - check: result is an instance of Success
   - check: all board entities remain in their original positions
   - check: history remains empty
   - check: undoQuota is unchanged

## 07_state_move_and_checkpoint — Primitive state move recording and checkpoint committing

- Actor: `TestClient`
- Participants: `GameState`, `Position`, `Entity`, `Empty`

### `07_state_move_and_checkpoint-01`

**Branch / Loop Choices:**
- `alt`: No moves have been accumulated in currentTransition and checkpoint is called

**Test Steps:**
1. `GameState.checkpoint()` -> expect return `void`
   - check: history size is unchanged
   - check: currentTransition remains empty
   - check: undoQuota is unchanged
   - check: all entity positions are unchanged

### `07_state_move_and_checkpoint-02`

**Branch / Loop Choices:**
- `alt`: A movable entity was moved from an occupied cell to an Empty cell and checkpoint is called afterward

**Test Steps:**
1. `GameState.move(from, to)` -> expect return `void`
   - check: the entity originally at from is now at to
   - check: the from position now contains an Empty entity
   - check: currentTransition records the move from from to to
   - check: history size is unchanged
   - check: undoQuota is unchanged
2. `GameState.checkpoint()` -> expect return `void`
   - check: history size increased by one
   - check: the newest history entry contains the recorded move
   - check: currentTransition is empty
   - check: undoQuota is unchanged
   - check: all entity positions remain as after the move

## 08_state_undo_paths — GameState undo behavior for uncheckpointed moves, checkpoints, quotas, and empty history

- Actor: `TestClient`
- Participants: `GameState`, `GameStateTransition`

### `08_state_undo_paths-01`

**Branch / Loop Choices:**
- `alt`: currentTransition contains uncheckpointed moves

**Test Steps:**
1. `GameState.undo()` -> expect return `void`
   - check: board entities are restored to their positions before the uncheckpointed moves
   - check: currentTransition is empty
   - check: history is unchanged
   - check: undoQuota is unchanged

### `08_state_undo_paths-02`

**Branch / Loop Choices:**
- `alt`: currentTransition is empty, history has a checkpoint, and undoQuota is finite and positive

**Test Steps:**
1. `GameState.undo()` -> expect return `void`
   - check: board entities are restored to their positions before the checkpointed transition
   - check: history size decreased by one
   - check: currentTransition is empty
   - check: undoQuota is one less than before the undo

### `08_state_undo_paths-03`

**Branch / Loop Choices:**
- `alt`: currentTransition is empty and history is empty

**Test Steps:**
1. `GameState.undo()` -> expect return `void`
   - check: all board entity positions are unchanged
   - check: currentTransition remains empty
   - check: history remains empty
   - check: undoQuota is unchanged

### `08_state_undo_paths-04`

**Branch / Loop Choices:**
- `alt`: currentTransition is empty, history has a checkpoint, and undoQuota is -1 (unlimited)

**Test Steps:**
1. `GameState.undo()` -> expect return `void`
   - check: board entities are restored to their positions before the checkpointed transition
   - check: history size decreased by one
   - check: currentTransition is empty
   - check: undoQuota remains -1

## 09_state_win_check — Win condition requires every destination to be occupied by a Box

- Actor: `TestClient`
- Participants: `GameState`, `Box`, `Empty`, `Player`

### `09_state_win_check-01`

**Branch / Loop Choices:**
- `alt`: Every destination position currently contains a Box

**Test Steps:**
1. `GameState.isWin()` -> expect return `true`
   - check: isWin() returns true
   - check: destinations and entity positions are unchanged

### `09_state_win_check-02`

**Branch / Loop Choices:**
- `alt`: At least one destination position contains an Empty entity

**Test Steps:**
1. `GameState.isWin()` -> expect return `false`
   - check: isWin() returns false
   - check: destinations and entity positions are unchanged

### `09_state_win_check-03`

**Branch / Loop Choices:**
- `alt`: At least one destination position contains a Player or is absent from the entity map

**Test Steps:**
1. `GameState.isWin()` -> expect return `false`
   - check: isWin() returns false
   - check: destinations and entity positions are unchanged

## 10_state_player_queries — Finding a player by id and listing all player positions

- Actor: `TestClient`
- Participants: `GameState`, `Player`, `Position`

### `10_state_player_queries-01`

**Branch / Loop Choices:**
- `alt`: A Player with the requested id is present on the board

**Test Steps:**
1. `GameState.getPlayerPositionById(id)` -> expect return `Position of the matching Player`
   - check: returned Position has coordinates matching the matching Player's location
   - check: entity map is unchanged
2. `GameState.getAllPlayerPositions()` -> expect return `non-null list of all Player positions`
   - check: returned list is non-null
   - check: returned list contains one Position per Player entity on the board
   - check: returned list contains the matching Player's Position

### `10_state_player_queries-02`

**Branch / Loop Choices:**
- `alt`: No Player with the requested id is present on the board

**Test Steps:**
1. `GameState.getPlayerPositionById(id)` -> expect return `null`
   - check: returned value is null
   - check: entity map is unchanged
2. `GameState.getAllPlayerPositions()` -> expect return `non-null list of all present Player positions`
   - check: returned list is non-null
   - check: returned list size equals the number of Player entities on the board
   - check: returned list contains no position for the absent id

## 11_state_get_entity — Retrieving an entity at a board position

- Actor: `TestClient`
- Participants: `GameState`, `Position`, `Entity`

### `11_state_get_entity-01`

**Branch / Loop Choices:**
- `alt`: The requested position is absent from the entity map or outside the board

**Test Steps:**
1. `GameState.getEntity(position)` -> expect return `null`
   - check: returned value is null
   - check: state and entity map are unchanged

### `11_state_get_entity-02`

**Branch / Loop Choices:**
- `alt`: The requested position exists in the entity map

**Test Steps:**
1. `GameState.getEntity(position)` -> expect return `Entity stored at the position`
   - check: returned Entity is the same instance stored at the requested position
   - check: state and entity map are unchanged

## 12_map_put_entity — Storing, replacing, and clearing entities in a GameMap

- Actor: `TestClient`
- Participants: `GameMap`, `Position`, `Entity`

### `12_map_put_entity-01`

**Branch / Loop Choices:**
- `alt`: The supplied entity is null

**Test Steps:**
1. `GameMap.putEntity(position, null)` -> expect return `void`
   - check: map has no entry for position and lookup yields null
   - check: all other map entries remain unchanged
   - check: destinations, maxWidth, maxHeight, and undoLimit remain unchanged

### `12_map_put_entity-02`

**Branch / Loop Choices:**
- `alt`: The supplied entity is non-null

**Test Steps:**
1. `GameMap.putEntity(position, entity)` -> expect return `void`
   - check: map lookup at position returns the supplied entity
   - check: all other map entries remain unchanged
   - check: destinations, maxWidth, maxHeight, and undoLimit remain unchanged

## 13_map_get_player_ids — Collecting distinct player ids from a GameMap

- Actor: `TestClient`
- Participants: `GameMap`, `Player`, `Position`

### `13_map_get_player_ids-01`

**Branch / Loop Choices:**
- `alt`: The map contains no Player entities

**Test Steps:**
1. `GameMap.getPlayerIds()` -> expect return `empty EList<Integer>`
   - check: returned list is non-null and empty
   - check: the map is unchanged

### `13_map_get_player_ids-02`

**Branch / Loop Choices:**
- `alt`: The map contains Player entities, including multiple Players sharing an id

**Test Steps:**
1. `GameMap.getPlayerIds()` -> expect return `EList<Integer> of distinct Player ids`
   - check: returned list is non-null
   - check: returned list contains each distinct Player id present exactly once
   - check: returned list contains no id belonging only to non-Player entities
   - check: the map is unchanged

## 14_terminal_input_commands — Mapping terminal input tokens case-insensitively to Actions

- Actor: `TestClient`
- Participants: `TerminalInputEngine`, `Up`, `Down`, `Left`, `Right`, `Undo`, `Exit`, `InvalidInput`

### `14_terminal_input_commands-01`

**Branch / Loop Choices:**
- `alt`: The next token is k or K

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Up action`
   - check: returned Action is an instance of Up
   - check: returned Action initiator is 1

### `14_terminal_input_commands-02`

**Branch / Loop Choices:**
- `alt`: The next token is l or L

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Right action`
   - check: returned Action is an instance of Right
   - check: returned Action initiator is 1

### `14_terminal_input_commands-03`

**Branch / Loop Choices:**
- `alt`: The next token is j or J

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Down action`
   - check: returned Action is an instance of Down
   - check: returned Action initiator is 1

### `14_terminal_input_commands-04`

**Branch / Loop Choices:**
- `alt`: The next token is w or W

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Up action`
   - check: returned Action is an instance of Up
   - check: returned Action initiator is 0

### `14_terminal_input_commands-05`

**Branch / Loop Choices:**
- `alt`: The next token is exit in any letter case

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Exit action`
   - check: returned Action is an instance of Exit
   - check: returned Action initiator is -1

### `14_terminal_input_commands-06`

**Branch / Loop Choices:**
- `alt`: The next token is d or D

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Right action`
   - check: returned Action is an instance of Right
   - check: returned Action initiator is 0

### `14_terminal_input_commands-07`

**Branch / Loop Choices:**
- `alt`: The next token is u or U

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Undo action`
   - check: returned Action is an instance of Undo
   - check: returned Action initiator is 1

### `14_terminal_input_commands-08`

**Branch / Loop Choices:**
- `alt`: The next token is h or H

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Left action`
   - check: returned Action is an instance of Left
   - check: returned Action initiator is 1

### `14_terminal_input_commands-09`

**Branch / Loop Choices:**
- `alt`: The next token is a or A

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Left action`
   - check: returned Action is an instance of Left
   - check: returned Action initiator is 0

### `14_terminal_input_commands-10`

**Branch / Loop Choices:**
- `alt`: The scanner is exhausted and no token is available

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `InvalidInput action`
   - check: returned Action is an instance of InvalidInput
   - check: returned Action initiator is -1

### `14_terminal_input_commands-11`

**Branch / Loop Choices:**
- `alt`: The next token is an unknown command

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `InvalidInput action`
   - check: returned Action is an instance of InvalidInput
   - check: returned Action initiator is -1

### `14_terminal_input_commands-12`

**Branch / Loop Choices:**
- `alt`: The next token is s or S

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Down action`
   - check: returned Action is an instance of Down
   - check: returned Action initiator is 0

### `14_terminal_input_commands-13`

**Branch / Loop Choices:**
- `alt`: The next token is r or R

**Test Steps:**
1. `TerminalInputEngine.fetchAction()` -> expect return `Undo action`
   - check: returned Action is an instance of Undo
   - check: returned Action initiator is 0

## 15_rendering_engine_render — Rendering the board grid with entity precedence over destination markers

- Actor: `TestClient`
- Participants: `TerminalRenderingEngine`, `GameState`, `Position`, `Wall`, `Empty`, `Player`, `Box`

### `15_rendering_engine_render-01`

**Branch / Loop Choices:**
- `alt`: Destination cells are occupied by a Box or a Player

**Test Steps:**
1. `TerminalRenderingEngine.render(state)` -> expect return `void`
   - check: a destination occupied by a Box is rendered with the lowercase box letter instead of '@'
   - check: a destination occupied by a Player is rendered with the uppercase player letter instead of '@'
   - check: output contains exactly boardHeight lines each with boardWidth characters followed by a newline
   - check: GameState is unchanged

### `15_rendering_engine_render-02`

**Branch / Loop Choices:**
- `alt`: The grid contains walls, empty cells, empty destinations, a player, an owned box, and absent cells

**Test Steps:**
1. `TerminalRenderingEngine.render(state)` -> expect return `void`
   - check: output contains exactly boardHeight lines each with boardWidth characters followed by a newline
   - check: Wall cells are rendered with '#'
   - check: non-destination Empty cells are rendered with '.'
   - check: Empty destination cells are rendered with '@'
   - check: Player with id 0 is rendered with 'A'
   - check: Box with playerId 0 is rendered with 'a'
   - check: absent null cells are rendered with a space
   - check: GameState is unchanged

## 16_terminal_run_exit — Terminal game loop renders boards, processes actions, and stops after Exit

- Actor: `TestClient`
- Participants: `TerminalSokobanGame`, `TerminalInputEngine`, `TerminalRenderingEngine`, `GameState`

### `16_terminal_run_exit-01`

**Branch / Loop Choices:**
- `alt`: Scripted input supplies an unknown command followed by an Exit command

**Test Steps:**
1. `TerminalSokobanGame.run()` -> expect return `void`
   - check: output begins with the initial board rendering
   - check: output contains error feedback for the unknown command
   - check: output contains the exit feedback message 'Game exits.'
   - check: output contains board renderings after processed actions
   - check: isExitSpecified is true after run returns
   - check: no further actions are fetched after Exit is processed

### `16_terminal_run_exit-02`

**Branch / Loop Choices:**
- `alt`: Scripted input supplies a valid move command followed by an Exit command

**Test Steps:**
1. `TerminalSokobanGame.run()` -> expect return `void`
   - check: output begins with the initial board rendering
   - check: output contains the updated board rendering after the move
   - check: output contains the exit feedback message 'Game exits.'
   - check: isExitSpecified is true after run returns
   - check: no further actions are fetched after Exit is processed

## 17_terminal_run_win — Terminal game loop stops when a winning configuration is reached

- Actor: `TestClient`
- Participants: `TerminalSokobanGame`, `TerminalInputEngine`, `TerminalRenderingEngine`, `GameState`

### `17_terminal_run_win-01`

**Branch / Loop Choices:**
- `alt`: Scripted input contains a blocked move followed by the winning Box push

**Test Steps:**
1. `TerminalSokobanGame.run()` -> expect return `void`
   - check: output begins with the initial board rendering
   - check: output contains error feedback for the blocked move
   - check: output contains the updated board rendering showing the winning Box position
   - check: output contains the win feedback message 'You win.'
   - check: state.isWin() is true after run returns
   - check: no actions are fetched after the winning move is processed

### `17_terminal_run_win-02`

**Branch / Loop Choices:**
- `alt`: Scripted input pushes a Box onto the last unoccupied destination and additional input tokens remain

**Test Steps:**
1. `TerminalSokobanGame.run()` -> expect return `void`
   - check: output begins with the initial board rendering
   - check: output contains the updated board rendering showing the Box on the destination
   - check: output contains the win feedback message 'You win.'
   - check: state.isWin() is true after run returns
   - check: no actions are fetched after the winning move is processed

## 18_directional_next_positions — Directional actions compute adjacent positions including board boundary coordinates

- Actor: `TestClient`
- Participants: `Up`, `Down`, `Left`, `Right`, `Position`

### `18_directional_next_positions-01`

**Branch / Loop Choices:**
- `alt`: Down and Right are computed from an interior position

**Test Steps:**
1. `Down.nextPosition(position)` -> expect return `Position at (x, y + 1)`
   - check: returned Position has the same x coordinate and y plus one
   - check: the input Position is unchanged
2. `Right.nextPosition(position)` -> expect return `Position at (x + 1, y)`
   - check: returned Position has x plus one and the same y coordinate
   - check: the input Position is unchanged

### `18_directional_next_positions-02`

**Branch / Loop Choices:**
- `alt`: Up and Left are computed from the top-left boundary position (0, 0)

**Test Steps:**
1. `Up.nextPosition(position)` -> expect return `Position at (0, -1)`
   - check: returned Position has coordinates (0, -1) even though it is outside the board
   - check: the input Position remains at (0, 0)
2. `Left.nextPosition(position)` -> expect return `Position at (-1, 0)`
   - check: returned Position has coordinates (-1, 0) even though it is outside the board
   - check: the input Position remains at (0, 0)

### `18_directional_next_positions-03`

**Branch / Loop Choices:**
- `alt`: Up and Left are computed from an interior position

**Test Steps:**
1. `Up.nextPosition(position)` -> expect return `Position at (x, y - 1)`
   - check: returned Position has the same x coordinate and y minus one
   - check: the input Position is unchanged
2. `Left.nextPosition(position)` -> expect return `Position at (x - 1, y)`
   - check: returned Position has x minus one and the same y coordinate
   - check: the input Position is unchanged

