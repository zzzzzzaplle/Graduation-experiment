# GraphWalker Test Plan

- Engine: `GraphWalker 4.3.3`
- Generator: `quick_random(edge_coverage(100)) + a_star(reached_vertex(v_start))`
- Seed: `42`

## Summary

| Scenario | Vertices | Edges | Edge Coverage | Test Cases | Time (ms) |
| --- | ---: | ---: | ---: | ---: | ---: |
| `01_terminal_input_fetch_action` | 40 | 51 | 100% (51/51) | 12 | 691 |
| `02_direction_offset` | 18 | 22 | 100% (22/22) | 5 | 32 |
| `03_game_map_player_ids` | 9 | 10 | 100% (10/10) | 2 | 22 |
| `04_game_map_put_entity` | 22 | 24 | 100% (24/24) | 3 | 19 |
| `05_game_state_move` | 16 | 17 | 100% (17/17) | 2 | 15 |
| `06_game_state_checkpoint_and_undo` | 30 | 33 | 100% (33/33) | 4 | 18 |
| `07_game_state_is_win` | 24 | 27 | 100% (27/27) | 4 | 18 |
| `08_game_state_player_position_lookup` | 15 | 17 | 100% (17/17) | 3 | 13 |
| `09_game_state_all_player_positions` | 15 | 16 | 100% (16/16) | 2 | 10 |
| `10_game_state_get_entity` | 22 | 27 | 100% (27/27) | 6 | 17 |
| `11_process_action_move_and_push` | 43 | 49 | 100% (49/49) | 7 | 25 |
| `12_should_stop_conditions` | 27 | 30 | 100% (30/30) | 4 | 14 |
| `13_process_action_undo` | 47 | 51 | 100% (51/51) | 5 | 14 |
| `14_terminal_rendering_engine` | 19 | 21 | 100% (21/21) | 3 | 8 |
| `15_terminal_game_run` | 48 | 50 | 100% (50/50) | 3 | 11 |
| `16_multi_turn_terminal_loop` | 25 | 26 | 100% (26/26) | 2 | 9 |
| **Total** | | | | **67** | |

## 01_terminal_input_fetch_action — Terminal input engine maps case-insensitive commands to actions

- Actor: `TestClient`
- Participants: `TerminalInputEngine`, `Up`, `Down`, `Left`, `Right`, `Undo`, `Exit`, `InvalidInput`

### `01_terminal_input_fetch_action-01`

**Branch / Loop Choices:**
- `alt`: the command token is "H" for Player 1

**Test Steps:**
1. `Pa22Factory.createTerminalInputEngine()` -> expect return `inputEngine`
2. `TerminalInputEngine.setTerminalScanner(scannerWith("H"))`
3. `TerminalInputEngine.fetchAction()` -> expect return `action`
   - check: returned action is an instance of Left
   - check: returned action getInitiator() == 1

### `01_terminal_input_fetch_action-02`

**Branch / Loop Choices:**
- `alt`: the command token is "s" for Player 0

**Test Steps:**
1. `Pa22Factory.createTerminalInputEngine()` -> expect return `inputEngine`
2. `TerminalInputEngine.setTerminalScanner(scannerWith("s"))`
3. `TerminalInputEngine.fetchAction()` -> expect return `action`
   - check: returned action is an instance of Down
   - check: returned action getInitiator() == 0

### `01_terminal_input_fetch_action-03`

**Branch / Loop Choices:**
- `alt`: the command token is "r" for Player 0 undo

**Test Steps:**
1. `Pa22Factory.createTerminalInputEngine()` -> expect return `inputEngine`
2. `TerminalInputEngine.setTerminalScanner(scannerWith("r"))`
3. `TerminalInputEngine.fetchAction()` -> expect return `action`
   - check: returned action is an instance of Undo
   - check: returned action getInitiator() == 0

### `01_terminal_input_fetch_action-04`

**Branch / Loop Choices:**
- `alt`: the command token is lowercase "w" for Player 0

**Test Steps:**
1. `Pa22Factory.createTerminalInputEngine()` -> expect return `inputEngine`
2. `TerminalInputEngine.setTerminalScanner(scannerWith("w"))`
3. `TerminalInputEngine.fetchAction()` -> expect return `action`
   - check: returned action is an instance of Up
   - check: returned action getInitiator() == 0
   - check: the command token was consumed from the scanner

### `01_terminal_input_fetch_action-05`

**Branch / Loop Choices:**
- `alt`: the command token is "a" for Player 0

**Test Steps:**
1. `Pa22Factory.createTerminalInputEngine()` -> expect return `inputEngine`
2. `TerminalInputEngine.setTerminalScanner(scannerWith("a"))`
3. `TerminalInputEngine.fetchAction()` -> expect return `action`
   - check: returned action is an instance of Left
   - check: returned action getInitiator() == 0

### `01_terminal_input_fetch_action-06`

**Branch / Loop Choices:**
- `alt`: the command token is "U" for Player 1 undo

**Test Steps:**
1. `Pa22Factory.createTerminalInputEngine()` -> expect return `inputEngine`
2. `TerminalInputEngine.setTerminalScanner(scannerWith("U"))`
3. `TerminalInputEngine.fetchAction()` -> expect return `action`
   - check: returned action is an instance of Undo
   - check: returned action getInitiator() == 1

### `01_terminal_input_fetch_action-07`

**Branch / Loop Choices:**
- `alt`: the command token is "exit" in mixed case

**Test Steps:**
1. `Pa22Factory.createTerminalInputEngine()` -> expect return `inputEngine`
2. `TerminalInputEngine.setTerminalScanner(scannerWith("ExIt"))`
3. `TerminalInputEngine.fetchAction()` -> expect return `action`
   - check: returned action is an instance of Exit
   - check: returned action getInitiator() == -1

### `01_terminal_input_fetch_action-08`

**Branch / Loop Choices:**
- `alt`: the command token is "L" for Player 1

**Test Steps:**
1. `Pa22Factory.createTerminalInputEngine()` -> expect return `inputEngine`
2. `TerminalInputEngine.setTerminalScanner(scannerWith("L"))`
3. `TerminalInputEngine.fetchAction()` -> expect return `action`
   - check: returned action is an instance of Right
   - check: returned action getInitiator() == 1

### `01_terminal_input_fetch_action-09`

**Branch / Loop Choices:**
- `alt`: the command token is unrecognized

**Test Steps:**
1. `Pa22Factory.createTerminalInputEngine()` -> expect return `inputEngine`
2. `TerminalInputEngine.setTerminalScanner(scannerWith("xyz"))`
3. `TerminalInputEngine.fetchAction()` -> expect return `action`
   - check: returned action is an instance of InvalidInput
   - check: returned action getInitiator() == -1
   - check: returned InvalidInput getMessage() equals StringResources.INVALID_INPUT_MESSAGE

### `01_terminal_input_fetch_action-10`

**Branch / Loop Choices:**
- `alt`: the command token is "J" for Player 1

**Test Steps:**
1. `Pa22Factory.createTerminalInputEngine()` -> expect return `inputEngine`
2. `TerminalInputEngine.setTerminalScanner(scannerWith("J"))`
3. `TerminalInputEngine.fetchAction()` -> expect return `action`
   - check: returned action is an instance of Down
   - check: returned action getInitiator() == 1

### `01_terminal_input_fetch_action-11`

**Branch / Loop Choices:**
- `alt`: the command token is "d" for Player 0

**Test Steps:**
1. `Pa22Factory.createTerminalInputEngine()` -> expect return `inputEngine`
2. `TerminalInputEngine.setTerminalScanner(scannerWith("d"))`
3. `TerminalInputEngine.fetchAction()` -> expect return `action`
   - check: returned action is an instance of Right
   - check: returned action getInitiator() == 0

### `01_terminal_input_fetch_action-12`

**Branch / Loop Choices:**
- `alt`: the command token is uppercase "K" for Player 1

**Test Steps:**
1. `Pa22Factory.createTerminalInputEngine()` -> expect return `inputEngine`
2. `TerminalInputEngine.setTerminalScanner(scannerWith("K"))`
3. `TerminalInputEngine.fetchAction()` -> expect return `action`
   - check: returned action is an instance of Up
   - check: returned action getInitiator() == 1

## 02_direction_offset — Direction actions compute neighbor positions without boundary checks

- Actor: `TestClient`
- Participants: `Up`, `Down`, `Left`, `Right`, `Position`

### `02_direction_offset-01`

**Branch / Loop Choices:**
- `alt`: the direction action is Up

**Test Steps:**
1. `Pa22Factory.createPosition()` -> expect return `start`
2. `Position.setX(2)`
3. `Position.setY(2)`
4. `Up.nextPosition(start)`
   - check: returned Position has x == 2 and y == 1
   - check: original Position start still has x == 2 and y == 2

### `02_direction_offset-02`

**Branch / Loop Choices:**
- `alt`: moving Up from the top-left corner performs no boundary check

**Test Steps:**
1. `Pa22Factory.createPosition()` -> expect return `start`
2. `Position.setX(2)`
3. `Position.setY(2)`
4. `Position.setX(0)`
5. `Position.setY(0)`
6. `Up.nextPosition(start)`
   - check: returned Position has x == 0 and y == -1

### `02_direction_offset-03`

**Branch / Loop Choices:**
- `alt`: the direction action is Left

**Test Steps:**
1. `Pa22Factory.createPosition()` -> expect return `start`
2. `Position.setX(2)`
3. `Position.setY(2)`
4. `Left.nextPosition(start)`
   - check: returned Position has x == 1 and y == 2
   - check: original Position start still has x == 2 and y == 2

### `02_direction_offset-04`

**Branch / Loop Choices:**
- `alt`: the direction action is Right

**Test Steps:**
1. `Pa22Factory.createPosition()` -> expect return `start`
2. `Position.setX(2)`
3. `Position.setY(2)`
4. `Right.nextPosition(start)`
   - check: returned Position has x == 3 and y == 2
   - check: original Position start still has x == 2 and y == 2

### `02_direction_offset-05`

**Branch / Loop Choices:**
- `alt`: the direction action is Down

**Test Steps:**
1. `Pa22Factory.createPosition()` -> expect return `start`
2. `Position.setX(2)`
3. `Position.setY(2)`
4. `Down.nextPosition(start)`
   - check: returned Position has x == 2 and y == 3
   - check: original Position start still has x == 2 and y == 2

## 03_game_map_player_ids — GameMap reports player identifiers from its entity map

- Actor: `TestClient`
- Participants: `PA22Helper`, `GameMap`, `Player`

### `03_game_map_player_ids-01`

**Branch / Loop Choices:**
- `alt`: the map contains Player A and Player B

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n#####\n#A.B#\n#a.b#\n#@.@#\n#####")` -> expect return `map`
2. `GameMap.getPlayerIds()` -> expect return `playerIds`
   - check: returned EList has size 2
   - check: returned EList contains 0 and 1
   - check: map entities are unchanged

### `03_game_map_player_ids-02`

**Branch / Loop Choices:**
- `alt`: the map contains no Player entity

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n#####\n#A.B#\n#a.b#\n#@.@#\n#####")` -> expect return `map`
2. `PA22Helper.createGameMap1(3, 3, null, 0)` -> expect return `emptyMap`
3. `GameMap.emptyMap.getPlayerIds()` -> expect return `playerIds`
   - check: returned EList is empty

## 04_game_map_put_entity — GameMap places, replaces, and clears entities at a map position

- Actor: `TestClient`
- Participants: `PA22Helper`, `GameMap`, `Position`, `Player`, `Empty`

### `04_game_map_put_entity-01`

**Branch / Loop Choices:**
- `alt`: placing null at an occupied position leaves the position absent

**Test Steps:**
1. `PA22Helper.createGameMap1(3, 3, null, 0)` -> expect return `map`
2. `Pa22Factory.createPosition()` -> expect return `position`
3. `Position.position.setX(1)`
4. `Position.position.setY(1)`
5. `Pa22Factory.createPlayer()` -> expect return `player`
6. `Player.player.setId(4)`
7. `GameMap.map.putEntity(position, player)`
8. `GameMap.map.putEntity(position, null)`
   - check: map.getMap().get(position) is null
   - check: map.getPlayerIds() is empty
   - check: other map entries remain unchanged

### `04_game_map_put_entity-02`

**Branch / Loop Choices:**
- `alt`: placing a Player at an unoccupied position

**Test Steps:**
1. `PA22Helper.createGameMap1(3, 3, null, 0)` -> expect return `map`
2. `Pa22Factory.createPosition()` -> expect return `position`
3. `Position.position.setX(1)`
4. `Position.position.setY(1)`
5. `Pa22Factory.createPlayer()` -> expect return `player`
6. `Player.player.setId(4)`
7. `GameMap.map.putEntity(position, player)`
   - check: map.getMap().get(position) is the same Player instance
   - check: map.getPlayerIds() has size 1 and contains 4
   - check: other map entries remain unchanged

### `04_game_map_put_entity-03`

**Branch / Loop Choices:**
- `alt`: replacing a Player at an occupied position with an Empty entity

**Test Steps:**
1. `PA22Helper.createGameMap1(3, 3, null, 0)` -> expect return `map`
2. `Pa22Factory.createPosition()` -> expect return `position`
3. `Position.position.setX(1)`
4. `Position.position.setY(1)`
5. `Pa22Factory.createPlayer()` -> expect return `player`
6. `Player.player.setId(4)`
7. `GameMap.map.putEntity(position, player)`
8. `Pa22Factory.createEmpty()` -> expect return `empty`
9. `GameMap.map.putEntity(position, empty)`
   - check: map.getMap().get(position) is the same Empty instance
   - check: map.getPlayerIds() is empty
   - check: other map entries remain unchanged

## 05_game_state_move — GameState.move relocates a Player or Box into an Empty cell and records the transition

- Actor: `TestClient`
- Participants: `PA22Helper`, `GameState`, `Position`, `Player`, `Box`, `Empty`, `GameStateTransition`

### `05_game_state_move-01`

**Branch / Loop Choices:**
- `alt`: from contains a Player and to contains an Empty cell

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setUndoQuota(1)`
4. `GameState.state.setBoardWidth(map.getMaxWidth())`
5. `GameState.state.setBoardHeight(map.getMaxHeight())`
6. `GameState.state.getDestinations().addAll(map.getDestinations())`
7. `GameState.state.setEntities(map.getMap())`
8. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
9. `GameState.state.setHistory(new Stack<GameStateTransition>())`
10. `GameState.state.move(position(2, 1), position(1, 1))`
   - check: state.getEntity(position(1, 1)) is a Player with getId() == 0
   - check: state.getEntity(position(2, 1)) is an Empty entity
   - check: state.getCurrentTransition().getMoves() maps position(2, 1) to position(1, 1)
   - check: state.getHistory() is empty
   - check: state.getUndoQuota() == 1
   - check: state.getEntity(position(3, 1)) is still a Box with getPlayerId() == 0

### `05_game_state_move-02`

**Branch / Loop Choices:**
- `alt`: from contains a Box and to contains an Empty cell

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setUndoQuota(1)`
4. `GameState.state.setBoardWidth(map.getMaxWidth())`
5. `GameState.state.setBoardHeight(map.getMaxHeight())`
6. `GameState.state.getDestinations().addAll(map.getDestinations())`
7. `GameState.state.setEntities(map.getMap())`
8. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
9. `GameState.state.setHistory(new Stack<GameStateTransition>())`
10. `GameState.state.move(position(3, 1), position(4, 1))`
   - check: state.getEntity(position(4, 1)) is a Box with getPlayerId() == 0
   - check: state.getEntity(position(3, 1)) is an Empty entity
   - check: state.getCurrentTransition().getMoves() maps position(3, 1) to position(4, 1)
   - check: state.getHistory() is empty
   - check: state.getUndoQuota() == 1
   - check: state.getEntity(position(2, 1)) is still a Player with getId() == 0

## 06_game_state_checkpoint_and_undo — GameState checkpoints pushed transitions and undoes them atomically

- Actor: `TestClient`
- Participants: `PA22Helper`, `GameState`, `Position`, `Player`, `Box`, `Empty`, `GameStateTransition`

### `06_game_state_checkpoint_and_undo-01`

**Branch / Loop Choices:**
- `alt`: undoQuota is a finite positive value and a checkpoint exists

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
8. `GameState.state.setHistory(new Stack<GameStateTransition>())`
9. `GameState.state.setUndoQuota(1)`
10. `GameState.state.move(position(3, 1), position(4, 1))`
11. `GameState.state.move(position(2, 1), position(3, 1))`
12. `GameState.state.checkpoint()`
   - check: state.getHistory().size() == 1
   - check: state.getCurrentTransition().getMoves() is null or empty
   - check: state.getEntity(position(4, 1)) is a Box
   - check: state.getEntity(position(3, 1)) is a Player
   - check: state.getUndoQuota() == 1
13. `GameState.state.undo()`
   - check: state.getEntity(position(2, 1)) is a Player with getId() == 0
   - check: state.getEntity(position(3, 1)) is a Box with getPlayerId() == 0
   - check: state.getEntity(position(4, 1)) is an Empty entity
   - check: state.getHistory().isEmpty()
   - check: state.getUndoQuota() == 0
   - check: state.getCurrentTransition().getMoves() is null or empty

### `06_game_state_checkpoint_and_undo-02`

**Branch / Loop Choices:**
- `alt`: no move and no checkpoint exist

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
8. `GameState.state.setHistory(new Stack<GameStateTransition>())`
9. `GameState.state.setUndoQuota(3)`
10. `GameState.state.undo()`
   - check: state.getEntity(position(2, 1)) is a Player with getId() == 0
   - check: state.getEntity(position(3, 1)) is a Box with getPlayerId() == 0
   - check: state.getHistory().isEmpty()
   - check: state.getUndoQuota() == 3
   - check: state.getCurrentTransition().getMoves() is null or empty

### `06_game_state_checkpoint_and_undo-03`

**Branch / Loop Choices:**
- `alt`: undoQuota is unlimited (-1) and a checkpoint exists

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
8. `GameState.state.setHistory(new Stack<GameStateTransition>())`
9. `GameState.state.setUndoQuota(-1)`
10. `GameState.state.move(position(3, 1), position(4, 1))`
11. `GameState.state.move(position(2, 1), position(3, 1))`
12. `GameState.state.checkpoint()`
13. `GameState.state.undo()`
   - check: state.getEntity(position(2, 1)) is a Player with getId() == 0
   - check: state.getEntity(position(3, 1)) is a Box with getPlayerId() == 0
   - check: state.getEntity(position(4, 1)) is an Empty entity
   - check: state.getHistory().isEmpty()
   - check: state.getUndoQuota() == -1
   - check: state.getCurrentTransition().getMoves() is null or empty

### `06_game_state_checkpoint_and_undo-04`

**Branch / Loop Choices:**
- `alt`: no checkpoint exists but a plain move is pending

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
8. `GameState.state.setHistory(new Stack<GameStateTransition>())`
9. `GameState.state.setUndoQuota(2)`
10. `GameState.state.move(position(2, 1), position(1, 1))`
11. `GameState.state.undo()`
   - check: state.getEntity(position(2, 1)) is a Player with getId() == 0
   - check: state.getEntity(position(1, 1)) is an Empty entity
   - check: state.getHistory().isEmpty()
   - check: state.getUndoQuota() == 2
   - check: state.getCurrentTransition().getMoves() is null or empty

## 07_game_state_is_win — GameState reports a win only when every destination holds a Box

- Actor: `TestClient`
- Participants: `PA22Helper`, `GameState`, `Position`, `Box`, `Player`

### `07_game_state_is_win-01`

**Branch / Loop Choices:**
- `alt`: there are two destinations and only one is occupied by a Box

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.getDestinations().clear()`
8. `GameState.state.getDestinations().add(position(3, 1))`
9. `GameState.state.getDestinations().add(position(1, 3))`
10. `GameState.state.isWin()` -> expect return `win`
   - check: returned boolean is false

### `07_game_state_is_win-02`

**Branch / Loop Choices:**
- `alt`: a destination position contains a Player instead of a Box

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.getDestinations().clear()`
8. `GameState.state.getDestinations().add(position(2, 1))`
9. `GameState.state.isWin()` -> expect return `win`
   - check: returned boolean is false

### `07_game_state_is_win-03`

**Branch / Loop Choices:**
- `alt`: the only destination position contains a Box

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.getDestinations().clear()`
8. `GameState.state.getDestinations().add(position(3, 1))`
9. `GameState.state.isWin()` -> expect return `win`
   - check: returned boolean is true
   - check: state entities are unchanged

### `07_game_state_is_win-04`

**Branch / Loop Choices:**
- `alt`: a destination position contains an Empty cell

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.isWin()` -> expect return `win`
   - check: returned boolean is false
   - check: state entities are unchanged

## 08_game_state_player_position_lookup — GameState finds a Player position by identifier or returns null

- Actor: `TestClient`
- Participants: `PA22Helper`, `GameState`, `Position`, `Player`

### `08_game_state_player_position_lookup-01`

**Branch / Loop Choices:**
- `alt`: id 0 matches Player A on the board

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n#######\n#A.B..#\n#a.b..#\n#@.@..#\n#######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.getPlayerPositionById(0)` -> expect return `position`
   - check: returned Position is not null
   - check: returned Position equals position(1, 1)
   - check: state.getEntity(returned Position) is a Player with getId() == 0

### `08_game_state_player_position_lookup-02`

**Branch / Loop Choices:**
- `alt`: id 1 matches Player B on the board

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n#######\n#A.B..#\n#a.b..#\n#@.@..#\n#######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.getPlayerPositionById(1)` -> expect return `position`
   - check: returned Position is not null
   - check: returned Position equals position(3, 1)
   - check: state.getEntity(returned Position) is a Player with getId() == 1

### `08_game_state_player_position_lookup-03`

**Branch / Loop Choices:**
- `alt`: id 5 does not match any Player on the board

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n#######\n#A.B..#\n#a.b..#\n#@.@..#\n#######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.getPlayerPositionById(5)` -> expect return `position`
   - check: returned Position is null
   - check: state entities are unchanged

## 09_game_state_all_player_positions — GameState returns all current Player positions or an empty list

- Actor: `TestClient`
- Participants: `PA22Helper`, `GameState`, `Position`, `Player`

### `09_game_state_all_player_positions-01`

**Branch / Loop Choices:**
- `alt`: the board contains two Player entities

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n#######\n#A.B..#\n#a.b..#\n#@.@..#\n#######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.getAllPlayerPositions()` -> expect return `positions`
   - check: returned EList has size 2
   - check: returned EList contains position(1, 1) and position(3, 1)
   - check: returned EList does not contain any Box position
   - check: state entities are unchanged

### `09_game_state_all_player_positions-02`

**Branch / Loop Choices:**
- `alt`: the board contains no Player entities

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n#######\n#A.B..#\n#a.b..#\n#@.@..#\n#######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `Pa22Factory.createGameState()` -> expect return `emptyState`
8. `GameState.emptyState.setEntities(new HashMap<Position, Entity>())`
9. `GameState.emptyState.getAllPlayerPositions()` -> expect return `positions`
   - check: returned EList is not null and is empty

## 10_game_state_get_entity — GameState retrieves the entity at a position or null when absent

- Actor: `TestClient`
- Participants: `PA22Helper`, `GameState`, `Position`, `Player`, `Box`, `Wall`, `Empty`

### `10_game_state_get_entity-01`

**Branch / Loop Choices:**
- `alt`: the position contains a Player

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.getEntity(position(2, 1))` -> expect return `entity`
   - check: returned entity is an instance of Player
   - check: returned Player getId() == 0

### `10_game_state_get_entity-02`

**Branch / Loop Choices:**
- `alt`: the position is absent from the entities map

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.getEntities().remove(position(1, 1))`
8. `GameState.state.getEntity(position(1, 1))` -> expect return `entity`
   - check: returned entity is null

### `10_game_state_get_entity-03`

**Branch / Loop Choices:**
- `alt`: the destination position contains an Empty entity

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.getEntity(position(1, 3))` -> expect return `entity`
   - check: returned entity is an instance of Empty

### `10_game_state_get_entity-04`

**Branch / Loop Choices:**
- `alt`: the position contains a Box

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.getEntity(position(3, 1))` -> expect return `entity`
   - check: returned entity is an instance of Box
   - check: returned Box getPlayerId() == 0

### `10_game_state_get_entity-05`

**Branch / Loop Choices:**
- `alt`: the position contains a Wall

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.getEntity(position(0, 0))` -> expect return `entity`
   - check: returned entity is an instance of Wall

### `10_game_state_get_entity-06`

**Branch / Loop Choices:**
- `alt`: the position contains an Empty cell

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.getEntity(position(1, 1))` -> expect return `entity`
   - check: returned entity is an instance of Empty

## 11_process_action_move_and_push — AbstractSokobanGame processes valid moves, pushes, and rejects blocked actions

- Actor: `TestClient`
- Participants: `PA22Helper`, `GameState`, `TerminalSokobanGame`, `AbstractSokobanGame`, `Left`, `Right`, `Up`, `Down`, `InvalidInput`, `Exit`, `Success`, `Failed`

### `11_process_action_move_and_push-01`

**Branch / Loop Choices:**
- `alt`: action is a Left move into an Empty cell

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#.bB.#\n#@..@#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setUndoQuota(-1)`
4. `GameState.state.setBoardWidth(map.getMaxWidth())`
5. `GameState.state.setBoardHeight(map.getMaxHeight())`
6. `GameState.state.getDestinations().addAll(map.getDestinations())`
7. `GameState.state.setEntities(map.getMap())`
8. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
9. `GameState.state.setHistory(new Stack<GameStateTransition>())`
10. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
11. `TerminalSokobanGame.game.setState(state)`
12. `Pa22Factory.createLeft()` -> expect return `action`
13. `Left.action.setInitiator(0)`
14. `AbstractSokobanGame.game.processAction(action)` -> expect return `result`
   - check: returned ActionResult is an instance of Success
   - check: result.getAction() is the same action instance
   - check: state.getEntity(position(1, 1)) is a Player with getId() == 0
   - check: state.getEntity(position(2, 1)) is an Empty entity
   - check: state.getHistory().size() == 0
   - check: state.getCurrentTransition().getMoves() maps position(2, 1) to position(1, 1)
   - check: state.getUndoQuota() == -1

### `11_process_action_move_and_push-02`

**Branch / Loop Choices:**
- `alt`: action initiator does not identify a Player on the board

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#.bB.#\n#@..@#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setUndoQuota(-1)`
4. `GameState.state.setBoardWidth(map.getMaxWidth())`
5. `GameState.state.setBoardHeight(map.getMaxHeight())`
6. `GameState.state.getDestinations().addAll(map.getDestinations())`
7. `GameState.state.setEntities(map.getMap())`
8. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
9. `GameState.state.setHistory(new Stack<GameStateTransition>())`
10. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
11. `TerminalSokobanGame.game.setState(state)`
12. `Pa22Factory.createLeft()` -> expect return `action`
13. `Left.action.setInitiator(7)`
14. `AbstractSokobanGame.game.processAction(action)` -> expect return `result`
   - check: returned ActionResult is an instance of Failed
   - check: returned Failed getReason() equals StringResources.PLAYER_NOT_FOUND
   - check: state.getEntity(position(2, 1)) is still a Player with getId() == 0
   - check: state.getHistory().size() == 0
   - check: state.getCurrentTransition().getMoves() is null or empty

### `11_process_action_move_and_push-03`

**Branch / Loop Choices:**
- `alt`: action is a Down move into a Box owned by another player

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#.bB.#\n#@..@#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setUndoQuota(-1)`
4. `GameState.state.setBoardWidth(map.getMaxWidth())`
5. `GameState.state.setBoardHeight(map.getMaxHeight())`
6. `GameState.state.getDestinations().addAll(map.getDestinations())`
7. `GameState.state.setEntities(map.getMap())`
8. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
9. `GameState.state.setHistory(new Stack<GameStateTransition>())`
10. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
11. `TerminalSokobanGame.game.setState(state)`
12. `Pa22Factory.createDown()` -> expect return `action`
13. `Down.action.setInitiator(0)`
14. `AbstractSokobanGame.game.processAction(action)` -> expect return `result`
   - check: returned ActionResult is an instance of Failed
   - check: returned Failed getReason() is not null
   - check: state.getEntity(position(2, 1)) is still a Player with getId() == 0
   - check: state.getEntity(position(2, 2)) is still a Box with getPlayerId() == 1
   - check: state.getHistory().size() == 0
   - check: state.getCurrentTransition().getMoves() is null or empty

### `11_process_action_move_and_push-04`

**Branch / Loop Choices:**
- `alt`: action is an Exit action

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#.bB.#\n#@..@#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setUndoQuota(-1)`
4. `GameState.state.setBoardWidth(map.getMaxWidth())`
5. `GameState.state.setBoardHeight(map.getMaxHeight())`
6. `GameState.state.getDestinations().addAll(map.getDestinations())`
7. `GameState.state.setEntities(map.getMap())`
8. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
9. `GameState.state.setHistory(new Stack<GameStateTransition>())`
10. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
11. `TerminalSokobanGame.game.setState(state)`
12. `Pa22Factory.createExit()` -> expect return `action`
13. `Exit.action.setInitiator(-1)`
14. `AbstractSokobanGame.game.processAction(action)` -> expect return `result`
   - check: returned ActionResult is an instance of Success
   - check: result.getAction() is the same action instance
   - check: game.isIsExitSpecified() is true
   - check: game.shouldStop() is true
   - check: state entities are unchanged

### `11_process_action_move_and_push-05`

**Branch / Loop Choices:**
- `alt`: action is a Right move pushing the player's own Box into an Empty cell

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#.bB.#\n#@..@#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setUndoQuota(-1)`
4. `GameState.state.setBoardWidth(map.getMaxWidth())`
5. `GameState.state.setBoardHeight(map.getMaxHeight())`
6. `GameState.state.getDestinations().addAll(map.getDestinations())`
7. `GameState.state.setEntities(map.getMap())`
8. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
9. `GameState.state.setHistory(new Stack<GameStateTransition>())`
10. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
11. `TerminalSokobanGame.game.setState(state)`
12. `Pa22Factory.createRight()` -> expect return `action`
13. `Right.action.setInitiator(0)`
14. `AbstractSokobanGame.game.processAction(action)` -> expect return `result`
   - check: returned ActionResult is an instance of Success
   - check: state.getEntity(position(4, 1)) is a Box with getPlayerId() == 0
   - check: state.getEntity(position(3, 1)) is a Player with getId() == 0
   - check: state.getEntity(position(2, 1)) is an Empty entity
   - check: state.getHistory().size() == 1
   - check: the single history checkpoint records both the Box move and the Player move
   - check: state.getCurrentTransition().getMoves() is null or empty
   - check: state.getUndoQuota() == -1

### `11_process_action_move_and_push-06`

**Branch / Loop Choices:**
- `alt`: action is an Up move into a Wall

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#.bB.#\n#@..@#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setUndoQuota(-1)`
4. `GameState.state.setBoardWidth(map.getMaxWidth())`
5. `GameState.state.setBoardHeight(map.getMaxHeight())`
6. `GameState.state.getDestinations().addAll(map.getDestinations())`
7. `GameState.state.setEntities(map.getMap())`
8. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
9. `GameState.state.setHistory(new Stack<GameStateTransition>())`
10. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
11. `TerminalSokobanGame.game.setState(state)`
12. `Pa22Factory.createUp()` -> expect return `action`
13. `Up.action.setInitiator(0)`
14. `AbstractSokobanGame.game.processAction(action)` -> expect return `result`
   - check: returned ActionResult is an instance of Failed
   - check: result.getAction() is the same action instance
   - check: returned Failed getReason() is not null
   - check: state.getEntity(position(2, 1)) is still a Player with getId() == 0
   - check: state.getHistory().size() == 0
   - check: state.getCurrentTransition().getMoves() is null or empty

### `11_process_action_move_and_push-07`

**Branch / Loop Choices:**
- `alt`: action is an InvalidInput action

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#.bB.#\n#@..@#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setUndoQuota(-1)`
4. `GameState.state.setBoardWidth(map.getMaxWidth())`
5. `GameState.state.setBoardHeight(map.getMaxHeight())`
6. `GameState.state.getDestinations().addAll(map.getDestinations())`
7. `GameState.state.setEntities(map.getMap())`
8. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
9. `GameState.state.setHistory(new Stack<GameStateTransition>())`
10. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
11. `TerminalSokobanGame.game.setState(state)`
12. `Pa22Factory.createInvalidInput()` -> expect return `action`
13. `InvalidInput.action.setMessage(StringResources.INVALID_INPUT_MESSAGE)`
14. `InvalidInput.action.setInitiator(-1)`
15. `AbstractSokobanGame.game.processAction(action)` -> expect return `result`
   - check: returned ActionResult is an instance of Failed
   - check: returned Failed getReason() equals StringResources.INVALID_INPUT_MESSAGE
   - check: state entities are unchanged
   - check: state.getHistory().size() == 0
   - check: state.getCurrentTransition().getMoves() is null or empty

## 12_should_stop_conditions — AbstractSokobanGame stops after Exit or when the game is won

- Actor: `TestClient`
- Participants: `PA22Helper`, `GameState`, `TerminalSokobanGame`, `AbstractSokobanGame`, `Exit`

### `12_should_stop_conditions-01`

**Branch / Loop Choices:**
- `alt`: the exit flag is set directly on the game

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setUndoQuota(1)`
4. `GameState.state.setBoardWidth(map.getMaxWidth())`
5. `GameState.state.setBoardHeight(map.getMaxHeight())`
6. `GameState.state.getDestinations().addAll(map.getDestinations())`
7. `GameState.state.setEntities(map.getMap())`
8. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
9. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
10. `TerminalSokobanGame.game.setState(state)`
11. `AbstractSokobanGame.game.setIsExitSpecified(true)`
12. `AbstractSokobanGame.game.shouldStop()` -> expect return `stop`
   - check: returned boolean is true
   - check: state.isWin() is false

### `12_should_stop_conditions-02`

**Branch / Loop Choices:**
- `alt`: an Exit action has been processed

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setUndoQuota(1)`
4. `GameState.state.setBoardWidth(map.getMaxWidth())`
5. `GameState.state.setBoardHeight(map.getMaxHeight())`
6. `GameState.state.getDestinations().addAll(map.getDestinations())`
7. `GameState.state.setEntities(map.getMap())`
8. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
9. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
10. `TerminalSokobanGame.game.setState(state)`
11. `Pa22Factory.createExit()` -> expect return `action`
12. `Exit.action.setInitiator(-1)`
13. `AbstractSokobanGame.game.processAction(action)`
14. `AbstractSokobanGame.game.shouldStop()` -> expect return `stop`
   - check: returned boolean is true
   - check: game.isIsExitSpecified() is true

### `12_should_stop_conditions-03`

**Branch / Loop Choices:**
- `alt`: every destination is occupied by a Box

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setUndoQuota(1)`
4. `GameState.state.setBoardWidth(map.getMaxWidth())`
5. `GameState.state.setBoardHeight(map.getMaxHeight())`
6. `GameState.state.getDestinations().addAll(map.getDestinations())`
7. `GameState.state.setEntities(map.getMap())`
8. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
9. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
10. `TerminalSokobanGame.game.setState(state)`
11. `GameState.state.getDestinations().clear()`
12. `GameState.state.getDestinations().add(position(3, 1))`
13. `AbstractSokobanGame.game.shouldStop()` -> expect return `stop`
   - check: returned boolean is true
   - check: state.isWin() is true
   - check: game.isIsExitSpecified() is false

### `12_should_stop_conditions-04`

**Branch / Loop Choices:**
- `alt`: no Exit was requested and a destination is not occupied by a Box

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setUndoQuota(1)`
4. `GameState.state.setBoardWidth(map.getMaxWidth())`
5. `GameState.state.setBoardHeight(map.getMaxHeight())`
6. `GameState.state.getDestinations().addAll(map.getDestinations())`
7. `GameState.state.setEntities(map.getMap())`
8. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
9. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
10. `TerminalSokobanGame.game.setState(state)`
11. `AbstractSokobanGame.game.shouldStop()` -> expect return `stop`
   - check: returned boolean is false
   - check: game.isIsExitSpecified() is false
   - check: state.isWin() is false

## 13_process_action_undo — AbstractSokobanGame processes Undo according to checkpoint history and undo quota

- Actor: `TestClient`
- Participants: `PA22Helper`, `GameState`, `TerminalSokobanGame`, `AbstractSokobanGame`, `Left`, `Right`, `Undo`, `Success`, `Failed`

### `13_process_action_undo-01`

**Branch / Loop Choices:**
- `alt`: undoQuota is unlimited (-1) and a push checkpoint exists

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
8. `GameState.state.setHistory(new Stack<GameStateTransition>())`
9. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
10. `TerminalSokobanGame.game.setState(state)`
11. `GameState.state.setUndoQuota(-1)`
12. `Pa22Factory.createRight()` -> expect return `moveAction`
13. `Right.moveAction.setInitiator(0)`
14. `AbstractSokobanGame.game.processAction(moveAction)`
15. `Pa22Factory.createUndo()` -> expect return `action`
16. `Undo.action.setInitiator(0)`
17. `AbstractSokobanGame.game.processAction(action)` -> expect return `result`
   - check: returned ActionResult is an instance of Success
   - check: state.getEntity(position(2, 1)) is a Player with getId() == 0
   - check: state.getEntity(position(3, 1)) is a Box with getPlayerId() == 0
   - check: state.getEntity(position(4, 1)) is an Empty entity
   - check: state.getHistory().isEmpty()
   - check: state.getUndoQuota() == -1
   - check: state.getCurrentTransition().getMoves() is null or empty

### `13_process_action_undo-02`

**Branch / Loop Choices:**
- `alt`: undoQuota is 1 and a push checkpoint exists

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
8. `GameState.state.setHistory(new Stack<GameStateTransition>())`
9. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
10. `TerminalSokobanGame.game.setState(state)`
11. `GameState.state.setUndoQuota(1)`
12. `Pa22Factory.createRight()` -> expect return `moveAction`
13. `Right.moveAction.setInitiator(0)`
14. `AbstractSokobanGame.game.processAction(moveAction)`
15. `Pa22Factory.createUndo()` -> expect return `action`
16. `Undo.action.setInitiator(0)`
17. `AbstractSokobanGame.game.processAction(action)` -> expect return `result`
   - check: returned ActionResult is an instance of Success
   - check: result.getAction() is the same action instance
   - check: state.getEntity(position(2, 1)) is a Player with getId() == 0
   - check: state.getEntity(position(3, 1)) is a Box with getPlayerId() == 0
   - check: state.getEntity(position(4, 1)) is an Empty entity
   - check: state.getHistory().isEmpty()
   - check: state.getUndoQuota() == 0
   - check: state.getCurrentTransition().getMoves() is null or empty

### `13_process_action_undo-03`

**Branch / Loop Choices:**
- `alt`: undoQuota is 0

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
8. `GameState.state.setHistory(new Stack<GameStateTransition>())`
9. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
10. `TerminalSokobanGame.game.setState(state)`
11. `GameState.state.setUndoQuota(0)`
12. `Pa22Factory.createUndo()` -> expect return `action`
13. `Undo.action.setInitiator(0)`
14. `AbstractSokobanGame.game.processAction(action)` -> expect return `result`
   - check: returned ActionResult is an instance of Failed
   - check: result.getAction() is the same action instance
   - check: returned Failed getReason() equals StringResources.UNDO_QUOTA_RUN_OUT
   - check: state.getUndoQuota() == 0
   - check: state entities are unchanged
   - check: state.getHistory().size() == 0

### `13_process_action_undo-04`

**Branch / Loop Choices:**
- `alt`: undoQuota is positive and only a plain move without checkpoint was made

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
8. `GameState.state.setHistory(new Stack<GameStateTransition>())`
9. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
10. `TerminalSokobanGame.game.setState(state)`
11. `GameState.state.setUndoQuota(2)`
12. `Pa22Factory.createLeft()` -> expect return `moveAction`
13. `Left.moveAction.setInitiator(0)`
14. `AbstractSokobanGame.game.processAction(moveAction)`
15. `Pa22Factory.createUndo()` -> expect return `action`
16. `Undo.action.setInitiator(0)`
17. `AbstractSokobanGame.game.processAction(action)` -> expect return `result`
   - check: returned ActionResult is an instance of Success
   - check: state.getEntity(position(2, 1)) is a Player with getId() == 0
   - check: state.getEntity(position(1, 1)) is an Empty entity
   - check: state.getHistory().isEmpty()
   - check: state.getUndoQuota() == 2
   - check: state.getCurrentTransition().getMoves() is null or empty

### `13_process_action_undo-05`

**Branch / Loop Choices:**
- `alt`: undoQuota is positive and no move has been made

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
8. `GameState.state.setHistory(new Stack<GameStateTransition>())`
9. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
10. `TerminalSokobanGame.game.setState(state)`
11. `GameState.state.setUndoQuota(3)`
12. `Pa22Factory.createUndo()` -> expect return `action`
13. `Undo.action.setInitiator(0)`
14. `AbstractSokobanGame.game.processAction(action)` -> expect return `result`
   - check: returned ActionResult is an instance of Success
   - check: state.getEntity(position(2, 1)) is still a Player with getId() == 0
   - check: state.getHistory().isEmpty()
   - check: state.getUndoQuota() == 3

## 14_terminal_rendering_engine — TerminalRenderingEngine renders board rows with map symbols and spaces for null cells

- Actor: `TestClient`
- Participants: `PA22Helper`, `GameState`, `TerminalRenderingEngine`, `Position`, `Player`, `Box`, `Wall`, `Empty`

### `14_terminal_rendering_engine-01`

**Branch / Loop Choices:**
- `alt`: the destination position (1, 3) contains a Box

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `Pa22Factory.createTerminalRenderingEngine()` -> expect return `renderer`
8. `TerminalRenderingEngine.renderer.setOutputStream(output)`
9. `GameState.state.move(position(3, 1), position(1, 3))`
10. `TerminalRenderingEngine.renderer.render(state)`
   - check: output is exactly 5 newline-terminated lines
   - check: line 1 equals "#.A..#"
   - check: line 3 equals "#a...#" because the lowercase box symbol is rendered on the destination cell

### `14_terminal_rendering_engine-02`

**Branch / Loop Choices:**
- `alt`: the board contains walls, empty cells, a destination, a player, and a box

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `Pa22Factory.createTerminalRenderingEngine()` -> expect return `renderer`
8. `TerminalRenderingEngine.renderer.setOutputStream(output)`
9. `TerminalRenderingEngine.renderer.render(state)`
   - check: output is exactly 5 newline-terminated lines
   - check: line 0 equals "######"
   - check: line 1 equals "#.Aa.#"
   - check: line 2 equals "#....#"
   - check: line 3 equals "#@...#"
   - check: line 4 equals "######"
   - check: each line has exactly 6 characters
   - check: state entities and destinations are unchanged

### `14_terminal_rendering_engine-03`

**Branch / Loop Choices:**
- `alt`: the position (1, 1) is absent (null) in the entities map

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setBoardWidth(map.getMaxWidth())`
4. `GameState.state.setBoardHeight(map.getMaxHeight())`
5. `GameState.state.getDestinations().addAll(map.getDestinations())`
6. `GameState.state.setEntities(map.getMap())`
7. `Pa22Factory.createTerminalRenderingEngine()` -> expect return `renderer`
8. `TerminalRenderingEngine.renderer.setOutputStream(output)`
9. `GameState.state.getEntities().remove(position(1, 1))`
10. `TerminalRenderingEngine.renderer.render(state)`
   - check: output is exactly 5 newline-terminated lines
   - check: line 1 equals "# Aa.#" with a space at column 1
   - check: each line has exactly 6 characters

## 15_terminal_game_run — TerminalSokobanGame.run renders boards and prints exit, error, or win feedback

- Actor: `TestClient`
- Participants: `PA22Helper`, `GameState`, `TerminalSokobanGame`, `TerminalInputEngine`, `TerminalRenderingEngine`

### `15_terminal_game_run-01`

**Branch / Loop Choices:**
- `alt`: the input script contains an invalid command followed by exit

**Test Steps:**
1. `Pa22Factory.createTerminalInputEngine()` -> expect return `inputEngine`
2. `Pa22Factory.createTerminalRenderingEngine()` -> expect return `renderer`
3. `TerminalRenderingEngine.renderer.setOutputStream(output)`
4. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
5. `TerminalSokobanGame.game.setInputEngine(inputEngine)`
6. `TerminalSokobanGame.game.setRenderingEngine(renderer)`
7. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
8. `Pa22Factory.createGameState()` -> expect return `state`
9. `GameState.state.setUndoQuota(map.getUndoLimit())`
10. `GameState.state.setBoardWidth(map.getMaxWidth())`
11. `GameState.state.setBoardHeight(map.getMaxHeight())`
12. `GameState.state.getDestinations().addAll(map.getDestinations())`
13. `GameState.state.setEntities(map.getMap())`
14. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
15. `GameState.state.setHistory(new Stack<GameStateTransition>())`
16. `TerminalSokobanGame.game.setState(state)`
17. `TerminalInputEngine.inputEngine.setTerminalScanner(scannerWith("zzz\nexit"))`
18. `TerminalSokobanGame.game.run()`
   - check: output contains StringResources.INVALID_INPUT_MESSAGE
   - check: output contains StringResources.GAME_EXIT_MESSAGE
   - check: the 5-line board rendering appears at least three times: initially, after the failed invalid action, and after the Exit action
   - check: game.isIsExitSpecified() is true
   - check: game.shouldStop() is true
   - check: state entities are unchanged

### `15_terminal_game_run-02`

**Branch / Loop Choices:**
- `alt`: the input script contains only the exit command

**Test Steps:**
1. `Pa22Factory.createTerminalInputEngine()` -> expect return `inputEngine`
2. `Pa22Factory.createTerminalRenderingEngine()` -> expect return `renderer`
3. `TerminalRenderingEngine.renderer.setOutputStream(output)`
4. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
5. `TerminalSokobanGame.game.setInputEngine(inputEngine)`
6. `TerminalSokobanGame.game.setRenderingEngine(renderer)`
7. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
8. `Pa22Factory.createGameState()` -> expect return `state`
9. `GameState.state.setUndoQuota(map.getUndoLimit())`
10. `GameState.state.setBoardWidth(map.getMaxWidth())`
11. `GameState.state.setBoardHeight(map.getMaxHeight())`
12. `GameState.state.getDestinations().addAll(map.getDestinations())`
13. `GameState.state.setEntities(map.getMap())`
14. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
15. `GameState.state.setHistory(new Stack<GameStateTransition>())`
16. `TerminalSokobanGame.game.setState(state)`
17. `TerminalInputEngine.inputEngine.setTerminalScanner(scannerWith("exit"))`
18. `TerminalSokobanGame.game.run()`
   - check: output contains the 5-line board rendering for the initial state
   - check: output contains StringResources.GAME_EXIT_MESSAGE
   - check: the 5-line board rendering appears at least twice: initially and after processing the Exit action
   - check: game.isIsExitSpecified() is true
   - check: game.shouldStop() is true
   - check: state entities are unchanged

### `15_terminal_game_run-03`

**Branch / Loop Choices:**
- `alt`: the input script pushes the only box onto the destination and wins

**Test Steps:**
1. `Pa22Factory.createTerminalInputEngine()` -> expect return `inputEngine`
2. `Pa22Factory.createTerminalRenderingEngine()` -> expect return `renderer`
3. `TerminalRenderingEngine.renderer.setOutputStream(output)`
4. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
5. `TerminalSokobanGame.game.setInputEngine(inputEngine)`
6. `TerminalSokobanGame.game.setRenderingEngine(renderer)`
7. `PA22Helper.parseGameMap("1\n######\n#.Aa@#\n#....#\n######")` -> expect return `winMap`
8. `Pa22Factory.createGameState()` -> expect return `winState`
9. `GameState.winState.setUndoQuota(winMap.getUndoLimit())`
10. `GameState.winState.setBoardWidth(winMap.getMaxWidth())`
11. `GameState.winState.setBoardHeight(winMap.getMaxHeight())`
12. `GameState.winState.getDestinations().addAll(winMap.getDestinations())`
13. `GameState.winState.setEntities(winMap.getMap())`
14. `GameState.winState.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
15. `GameState.winState.setHistory(new Stack<GameStateTransition>())`
16. `TerminalSokobanGame.game.setState(winState)`
17. `TerminalInputEngine.inputEngine.setTerminalScanner(scannerWith("d\nexit\n"))`
18. `TerminalSokobanGame.game.run()`
   - check: output contains StringResources.WIN_MESSAGE
   - check: output contains the initial 4-line board rendering
   - check: output contains a post-move board rendering with the box on the destination
   - check: winState.isWin() is true
   - check: game.shouldStop() is true

## 16_multi_turn_terminal_loop — Repeated terminal turns fetch actions, process them, and update rendered boards

- Actor: `TestClient`
- Participants: `PA22Helper`, `GameState`, `TerminalSokobanGame`, `TerminalInputEngine`, `TerminalRenderingEngine`, `AbstractSokobanGame`

### `16_multi_turn_terminal_loop-01`

**Branch / Loop Choices:**
- `loop` (iterations=1): the input script still has commands and the game has not stopped

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setUndoQuota(map.getUndoLimit())`
4. `GameState.state.setBoardWidth(map.getMaxWidth())`
5. `GameState.state.setBoardHeight(map.getMaxHeight())`
6. `GameState.state.getDestinations().addAll(map.getDestinations())`
7. `GameState.state.setEntities(map.getMap())`
8. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
9. `GameState.state.setHistory(new Stack<GameStateTransition>())`
10. `Pa22Factory.createTerminalInputEngine()` -> expect return `inputEngine`
11. `Pa22Factory.createTerminalRenderingEngine()` -> expect return `renderer`
12. `TerminalRenderingEngine.renderer.setOutputStream(output)`
13. `TerminalInputEngine.inputEngine.setTerminalScanner(scannerWith("a\nr\nd\nexit"))`
14. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
15. `TerminalSokobanGame.game.setState(state)`
16. `TerminalSokobanGame.game.setInputEngine(inputEngine)`
17. `TerminalSokobanGame.game.setRenderingEngine(renderer)`
18. `TerminalRenderingEngine.renderer.render(state)`
19. `TerminalInputEngine.inputEngine.fetchAction()` -> expect return `action`
   - check: returned Action is not null
20. `AbstractSokobanGame.game.processAction(action)` -> expect return `result`
   - check: returned ActionResult is not null
   - check: result.getAction() is the same action instance
   - check: when result is Failed its getReason() is not null
21. `TerminalRenderingEngine.renderer.render(state)`
   - check: output stream contains one additional 5-line board rendering after this turn

### `16_multi_turn_terminal_loop-02`

**Branch / Loop Choices:**
- `loop` (iterations=0): the input script still has commands and the game has not stopped

**Test Steps:**
1. `PA22Helper.parseGameMap("1\n######\n#.Aa.#\n#....#\n#@...#\n######")` -> expect return `map`
2. `Pa22Factory.createGameState()` -> expect return `state`
3. `GameState.state.setUndoQuota(map.getUndoLimit())`
4. `GameState.state.setBoardWidth(map.getMaxWidth())`
5. `GameState.state.setBoardHeight(map.getMaxHeight())`
6. `GameState.state.getDestinations().addAll(map.getDestinations())`
7. `GameState.state.setEntities(map.getMap())`
8. `GameState.state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition())`
9. `GameState.state.setHistory(new Stack<GameStateTransition>())`
10. `Pa22Factory.createTerminalInputEngine()` -> expect return `inputEngine`
11. `Pa22Factory.createTerminalRenderingEngine()` -> expect return `renderer`
12. `TerminalRenderingEngine.renderer.setOutputStream(output)`
13. `TerminalInputEngine.inputEngine.setTerminalScanner(scannerWith("a\nr\nd\nexit"))`
14. `Pa22Factory.createTerminalSokobanGame()` -> expect return `game`
15. `TerminalSokobanGame.game.setState(state)`
16. `TerminalSokobanGame.game.setInputEngine(inputEngine)`
17. `TerminalSokobanGame.game.setRenderingEngine(renderer)`
18. `TerminalRenderingEngine.renderer.render(state)`

