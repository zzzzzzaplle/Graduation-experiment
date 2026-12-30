# GraphWalker Test Plan

- Engine: `GraphWalker 4.3.3`
- Generator: `quick_random(edge_coverage(100)) + a_star(reached_vertex(v_start))`
- Seed: `42`

## Summary

| Scenario | Vertices | Edges | Edge Coverage | Test Cases | Time (ms) |
| --- | ---: | ---: | ---: | ---: | ---: |
| `01_place_pipe_success_and_failure` | 13 | 16 | 100% (16/16) | 4 | 654 |
| `02_skip_pipe_queue_refill` | 11 | 12 | 100% (12/12) | 2 | 23 |
| `03_undo_step_placements` | 12 | 13 | 100% (13/13) | 2 | 19 |
| `04_update_state_delay_and_flow` | 12 | 13 | 100% (13/13) | 2 | 29 |
| `05_game_has_won` | 14 | 16 | 100% (16/16) | 3 | 29 |
| `06_game_has_lost` | 18 | 20 | 100% (20/20) | 3 | 19 |
| `07_fillable_cell_render` | 17 | 19 | 100% (19/19) | 3 | 15 |
| `08_pipe_connections_by_shape` | 24 | 30 | 100% (30/30) | 7 | 18 |
| `09_pipe_queue_peek` | 10 | 11 | 100% (11/11) | 2 | 10 |
| `10_pipe_queue_consume` | 10 | 11 | 100% (11/11) | 2 | 9 |
| `11_pipe_queue_undo` | 15 | 17 | 100% (17/17) | 3 | 11 |
| `12_pipe_queue_generate_new_pipe` | 10 | 11 | 100% (11/11) | 2 | 11 |
| `13_delay_bar_countdown_distance` | 17 | 18 | 100% (18/18) | 2 | 11 |
| `14_cell_stack_push_pop` | 17 | 18 | 100% (18/18) | 2 | 13 |
| `15_map_try_place_pipe` | 25 | 29 | 100% (29/29) | 5 | 13 |
| `16_map_undo_pipe` | 17 | 18 | 100% (18/18) | 2 | 14 |
| `17_map_fill_tiles_distance` | 28 | 30 | 100% (30/30) | 3 | 11 |
| `18_map_fill_tiles_connections` | 27 | 29 | 100% (29/29) | 3 | 9 |
| `19_map_check_path` | 22 | 25 | 100% (25/25) | 4 | 10 |
| `20_map_has_lost` | 29 | 32 | 100% (32/32) | 4 | 17 |
| **Total** | | | | **60** | |

## 01_place_pipe_success_and_failure — Placing the front pipe succeeds only on an empty fillable playable cell

- Actor: `Player`
- Participants: `Game`, `Map`, `PipeQueue`, `CellStack`, `Pa19Helper`

### `01_place_pipe_success_and_failure-01`

**Branch / Loop Choices:**
- `alt`: target cell [2][2] is a termination cell rather than a fillable cell

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 0, "W>WW\nW..W\nW.>W\nWWWW", pipes)` -> expect return `Game initialized with deterministic queue [HZ, VT, TL, TR, BL]`
   - check: game.getNumOfSteps() is 0
   - check: game.getPipeQueue().peek() has shape HORIZONTAL
   - check: cell [1][1] and cell [1][2] are empty FillableCells
2. `Game.placePipe(2, 'B')` -> expect return `false`
   - check: placePipe(2, 'B') returns false
   - check: numOfSteps remains 0
   - check: pipeQueue.peek() is still the original front pipe with shape HORIZONTAL
   - check: cell [2][2] remains a TerminationCell with pointing direction RIGHT
   - check: cellStack.getStack().isEmpty() is true

### `01_place_pipe_success_and_failure-02`

**Branch / Loop Choices:**
- `alt`: target cell [1][1] is an empty fillable cell inside the playable area

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 0, "W>WW\nW..W\nW.>W\nWWWW", pipes)` -> expect return `Game initialized with deterministic queue [HZ, VT, TL, TR, BL]`
   - check: game.getNumOfSteps() is 0
   - check: game.getPipeQueue().peek() has shape HORIZONTAL
   - check: cell [1][1] and cell [1][2] are empty FillableCells
2. `Game.placePipe(1, 'A')` -> expect return `true`
   - check: placePipe(1, 'A') returns true
   - check: cell [1][1] contains the former front pipe with shape HORIZONTAL
   - check: pipeQueue.peek() is the next original pipe with shape VERTICAL
   - check: pipeQueue.getPipeQueue().size() is 5
   - check: numOfSteps is 1
   - check: cellStack.getStack().size() is 1 and its last element is cell [1][1]
   - check: cellStack.getUndoCount() is 0

### `01_place_pipe_success_and_failure-03`

**Branch / Loop Choices:**
- `alt`: target cell [1][1] is already occupied by a placed pipe

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 0, "W>WW\nW..W\nW.>W\nWWWW", pipes)` -> expect return `Game initialized with deterministic queue [HZ, VT, TL, TR, BL]`
   - check: game.getNumOfSteps() is 0
   - check: game.getPipeQueue().peek() has shape HORIZONTAL
   - check: cell [1][1] and cell [1][2] are empty FillableCells
2. `Game.placePipe(1, 'A')` -> expect return `true`
   - check: first placement succeeds and cell [1][1] contains the HORIZONTAL pipe
3. `Game.placePipe(1, 'A')` -> expect return `false`
   - check: second placePipe(1, 'A') returns false
   - check: cell [1][1] still contains the first HORIZONTAL pipe
   - check: numOfSteps remains 1
   - check: pipeQueue.peek() is still the VERTICAL pipe
   - check: pipeQueue.getPipeQueue().size() remains 5
   - check: cellStack.getStack().size() remains 1

### `01_place_pipe_success_and_failure-04`

**Branch / Loop Choices:**
- `alt`: target row 0 is outside the playable area

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 0, "W>WW\nW..W\nW.>W\nWWWW", pipes)` -> expect return `Game initialized with deterministic queue [HZ, VT, TL, TR, BL]`
   - check: game.getNumOfSteps() is 0
   - check: game.getPipeQueue().peek() has shape HORIZONTAL
   - check: cell [1][1] and cell [1][2] are empty FillableCells
2. `Game.placePipe(0, 'A')` -> expect return `false`
   - check: placePipe(0, 'A') returns false
   - check: numOfSteps remains 0
   - check: pipeQueue.peek() is still the original front pipe with shape HORIZONTAL
   - check: pipeQueue.getPipeQueue().size() remains 5
   - check: cell [1][1] remains empty
   - check: cellStack.getStack().isEmpty() is true

## 02_skip_pipe_queue_refill — Skipping consumes the front pipe and refills the queue only up to its maximum length

- Actor: `Player`
- Participants: `Game`, `PipeQueue`, `Pa19Helper`

### `02_skip_pipe_queue_refill-01`

**Branch / Loop Choices:**
- `alt`: queue length exceeds the maximum length after an undo restored a pipe

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 0, "W>WW\nW..W\nW.>W\nWWWW", pipes)` -> expect return `Game initialized with queue [HZ, VT, TL, TR, BL]`
   - check: game.getPipeQueue().getPipeQueue().size() is 5
2. `Game.placePipe(1, 'A')` -> expect return `true`
   - check: first placement succeeds with the HORIZONTAL pipe
   - check: pipeQueue.getPipeQueue().size() is 5
3. `Game.undoStep()` -> expect return `true`
   - check: undo restores HORIZONTAL at the front and queue size becomes 6
   - check: numOfSteps is 2
   - check: cell [1][1] is empty again
4. `Game.skipPipe()`
   - check: numOfSteps is 3
   - check: pipeQueue.getPipeQueue().size() is 5 because no extra pipe is generated when size already reaches the maximum
   - check: pipeQueue.peek() is the restored HORIZONTAL pipe was consumed and the new front is VERTICAL
   - check: cell [1][1] remains empty
   - check: cellStack.getUndoCount() is 1

### `02_skip_pipe_queue_refill-02`

**Branch / Loop Choices:**
- `alt`: queue length already equals the maximum length 5

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 0, "W>WW\nW..W\nW.>W\nWWWW", pipes)` -> expect return `Game initialized with queue [HZ, VT, TL, TR, BL]`
   - check: game.getPipeQueue().getPipeQueue().size() is 5
   - check: game.getNumOfSteps() is 0
2. `Game.skipPipe()`
   - check: numOfSteps is 1
   - check: pipeQueue.getPipeQueue().size() is 5
   - check: pipeQueue.peek() is the original second pipe with shape VERTICAL
   - check: the original front HORIZONTAL pipe is no longer contained in pipeQueue
   - check: one new unfilled random pipe is appended at the back of pipeQueue
   - check: cellStack.getStack().isEmpty() is true
   - check: all board cells remain empty

## 03_undo_step_placements — Undo reverts the most recent placement in LIFO order or fails when history is empty

- Actor: `Player`
- Participants: `Game`, `Map`, `PipeQueue`, `CellStack`, `Pa19Helper`

### `03_undo_step_placements-01`

**Branch / Loop Choices:**
- `alt`: no placement has been recorded yet

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 0, "W>WW\nW..W\nW.>W\nWWWW", pipes)` -> expect return `Game initialized with queue [HZ, VT, TL, TR, BL] and empty placement history`
   - check: game.getPipeQueue().peek() has shape HORIZONTAL
   - check: game.getCellStack().getStack().isEmpty() is true
   - check: game.getNumOfSteps() is 0
2. `Game.undoStep()` -> expect return `false`
   - check: undoStep() returns false
   - check: numOfSteps remains 0
   - check: pipeQueue.peek() is still HORIZONTAL and queue size is 5
   - check: cellStack.getStack().isEmpty() is true
   - check: cellStack.getUndoCount() is 0
   - check: cell [1][1] remains empty

### `03_undo_step_placements-02`

**Branch / Loop Choices:**
- `alt`: two pipes have been placed in the playable area

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 0, "W>WW\nW..W\nW.>W\nWWWW", pipes)` -> expect return `Game initialized with queue [HZ, VT, TL, TR, BL]`
   - check: game.getPipeQueue().peek() has shape HORIZONTAL
2. `Game.placePipe(1, 'A')` -> expect return `true`
   - check: cell [1][1] contains the HORIZONTAL pipe
   - check: cellStack.getStack().size() is 1
   - check: numOfSteps is 1
3. `Game.placePipe(1, 'B')` -> expect return `true`
   - check: cell [1][2] contains the VERTICAL pipe
   - check: cellStack.getStack().size() is 2
   - check: numOfSteps is 2
   - check: pipeQueue.peek() has shape TOP_LEFT
4. `Game.undoStep()` -> expect return `true`
   - check: undoStep() returns true
   - check: cell [1][2] is empty again
   - check: cell [1][1] still contains the HORIZONTAL pipe
   - check: pipeQueue.peek() is the restored VERTICAL pipe moved to the front
   - check: pipeQueue.getPipeQueue().size() is 6
   - check: numOfSteps is 3 for two placements plus one undo
   - check: cellStack.getStack().size() is 1
   - check: cellStack.getUndoCount() is 1
   - check: restored VERTICAL pipe has filled state false
5. `Game.undoStep()` -> expect return `true`
   - check: second undoStep() returns true
   - check: cell [1][1] is empty again
   - check: pipeQueue.peek() is the restored HORIZONTAL pipe
   - check: pipeQueue.getPipeQueue().size() is 7
   - check: numOfSteps is 4
   - check: cellStack.getStack().isEmpty() is true
   - check: cellStack.getUndoCount() is 2

## 04_update_state_delay_and_flow — updateState counts down the delay and starts filling connected pipes only after the delay passes

- Actor: `Player`
- Participants: `Game`, `DelayBar`, `Map`, `Pa19Helper`

### `04_update_state_delay_and_flow-01`

**Branch / Loop Choices:**
- `alt`: initial delay is still positive after one update

**Test Steps:**
1. `Pa19Helper.gameFromString(5, 5, 2, "WWWWW\nW>..>\nWWWWW\nWWWWW\nWWWWW", pipes)` -> expect return `Game initialized with delay 2 and queue [HZ, VT, TL, TR, BL]`
   - check: game.getDelayBar().getCurrentValue() is 2
   - check: game.getDelayBar().getInitialValue() is 2
2. `Game.placePipe(1, 'B')` -> expect return `true`
   - check: cell [1][2] contains the HORIZONTAL pipe
   - check: numOfSteps is 1
3. `Game.updateState()`
   - check: delayBar.getCurrentValue() is 1
   - check: delayBar.getInitialValue() remains 2
   - check: map.getSourceCell().isFilled() is false
   - check: pipe in cell [1][2] still has filled state false
   - check: numOfSteps remains 1

### `04_update_state_delay_and_flow-02`

**Branch / Loop Choices:**
- `alt`: initial delay has passed after two updates

**Test Steps:**
1. `Pa19Helper.gameFromString(5, 5, 1, "WWWWW\nW>..>\nWWWWW\nWWWWW\nWWWWW", pipes)` -> expect return `Game initialized with delay 1 and queue [HZ, VT, TL, TR, BL]`
   - check: game.getDelayBar().getCurrentValue() is 1
2. `Game.placePipe(1, 'B')` -> expect return `true`
   - check: cell [1][2] contains the HORIZONTAL pipe
   - check: pipe filled state is false
3. `Game.updateState()`
   - check: delayBar.getCurrentValue() is 0
4. `Game.updateState()`
   - check: delayBar.getCurrentValue() is -1
   - check: map.getSourceCell().isFilled() is true
   - check: pipe in cell [1][2] now has filled state true
   - check: map.getFilledTiles() contains coordinate [1][2]
   - check: cell [1][3] remains an empty FillableCell

## 05_game_has_won — hasWon reports whether a connected path exists from source to sink regardless of fill state

- Actor: `Player`
- Participants: `Game`, `Map`, `Pa19Helper`

### `05_game_has_won-01`

**Branch / Loop Choices:**
- `alt`: intermediate fillable cell remains empty

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 0, "WWWW\nW>.>\nWWWW\nWWWW", pipes)` -> expect return `Game initialized with queue [HZ, VT, TL, TR, BL]`
   - check: cell [1][2] is an empty FillableCell
2. `Game.hasWon()` -> expect return `false`
   - check: hasWon() returns false
   - check: cell [1][2] remains empty
   - check: numOfSteps is 0
   - check: map.getFilledTiles() is empty

### `05_game_has_won-02`

**Branch / Loop Choices:**
- `alt`: front vertical pipe does not connect source to sink

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 0, "WWWW\nW>.>\nWWWW\nWWWW", pipes)` -> expect return `Game initialized with queue [VT, HZ, TL, TR, BL]`
   - check: game.getPipeQueue().peek() has shape VERTICAL
2. `Game.placePipe(1, 'B')` -> expect return `true`
   - check: cell [1][2] contains the VERTICAL pipe
3. `Game.hasWon()` -> expect return `false`
   - check: hasWon() returns false
   - check: cell [1][2] still contains the VERTICAL pipe
   - check: placed pipe filled state remains false
   - check: numOfSteps is 1

### `05_game_has_won-03`

**Branch / Loop Choices:**
- `alt`: front horizontal pipe creates a connected source-to-sink path

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 0, "WWWW\nW>.>\nWWWW\nWWWW", pipes)` -> expect return `Game initialized with queue [HZ, VT, TL, TR, BL] and source at [1][1] pointing RIGHT`
   - check: game.getMap().getSourceCell().getPointingTo() is RIGHT
   - check: game.getMap().getSinkCell().getCoord().getRow() is 1 and col is 3
2. `Game.placePipe(1, 'B')` -> expect return `true`
   - check: cell [1][2] contains the HORIZONTAL pipe
   - check: placed pipe has filled state false
3. `Game.hasWon()` -> expect return `true`
   - check: hasWon() returns true
   - check: cell [1][2] still contains the HORIZONTAL pipe
   - check: placed pipe filled state remains false
   - check: map.getFilledTiles() is empty
   - check: numOfSteps is 1

## 06_game_has_lost — hasLost reports the loss condition only after water advances without filling a new pipe

- Actor: `Player`
- Participants: `Game`, `Map`, `DelayBar`, `Pa19Helper`

### `06_game_has_lost-01`

**Branch / Loop Choices:**
- `alt`: water advances but no connected pipe is reached

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 0, "WWWW\nW>.>\nWWWW\nWWWW", pipes)` -> expect return `Game initialized with delay 0 and queue [VT, HZ, TL, TR, BL]`
   - check: game.getDelayBar().getCurrentValue() is 0
2. `Game.placePipe(1, 'B')` -> expect return `true`
   - check: cell [1][2] contains the VERTICAL pipe
3. `Game.updateState()`
   - check: delayBar.getCurrentValue() is -1
   - check: map.getSourceCell().isFilled() is true
   - check: pipe in cell [1][2] has filled state false
   - check: map.getFilledTiles() is empty
4. `Game.hasLost()` -> expect return `true`
   - check: hasLost() returns true
   - check: source cell remains filled
   - check: cell [1][2] pipe remains unfilled
   - check: map.getFilledTiles().isEmpty() is true

### `06_game_has_lost-02`

**Branch / Loop Choices:**
- `alt`: the delay has not expired yet

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 2, "WWWW\nW>.>\nWWWW\nWWWW", pipes)` -> expect return `Game initialized with delay 2 and queue [HZ, VT, TL, TR, BL]`
   - check: game.getDelayBar().getCurrentValue() is 2
2. `Game.placePipe(1, 'B')` -> expect return `true`
   - check: cell [1][2] contains the HORIZONTAL pipe
3. `Game.updateState()`
   - check: delayBar.getCurrentValue() is 1
   - check: map.getSourceCell().isFilled() is false
4. `Game.hasLost()` -> expect return `false`
   - check: hasLost() returns false
   - check: cell [1][2] pipe filled state is false
   - check: map.getFilledTiles() is empty

### `06_game_has_lost-03`

**Branch / Loop Choices:**
- `alt`: water advances and fills a newly connected pipe

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 0, "WWWW\nW>.>\nWWWW\nWWWW", pipes)` -> expect return `Game initialized with delay 0 and queue [HZ, VT, TL, TR, BL]`
   - check: game.getDelayBar().getCurrentValue() is 0
2. `Game.placePipe(1, 'B')` -> expect return `true`
   - check: cell [1][2] contains the HORIZONTAL pipe
3. `Game.updateState()`
   - check: delayBar.getCurrentValue() is -1
   - check: map.getSourceCell().isFilled() is true
   - check: pipe in cell [1][2] has filled state true
   - check: map.getFilledTiles() contains coordinate [1][2]
4. `Game.hasLost()` -> expect return `false`
   - check: hasLost() returns false
   - check: map.getFilledTiles().size() is 1

## 07_fillable_cell_render — FillableCell renders empty cells and placed pipes according to shape and fill state

- Actor: `TestClient`
- Participants: `FillableCell`, `Pipe`, `Pa19Factory`, `Pa19Helper`

### `07_fillable_cell_render-01`

**Branch / Loop Choices:**
- `alt`: cell contains no pipe

**Test Steps:**
1. `Pa19Factory.createFillableCell()` -> expect return `empty FillableCell with pipe null`
   - check: cell.getPipe() is null
2. `FillableCell.toSingleChar()` -> expect return `'.'`
   - check: toSingleChar() returns the empty-cell character '.'
   - check: cell.getPipe() remains null

### `07_fillable_cell_render-02`

**Branch / Loop Choices:**
- `alt`: cell contains an unfilled TOP_LEFT pipe

**Test Steps:**
1. `Pa19Factory.createFillableCell()` -> expect return `empty FillableCell`
   - check: cell.getPipe() is null
2. `Pa19Helper.pipeFromString("TL")` -> expect return `unfilled Pipe with shape TOP_LEFT`
   - check: pipe.getShape() is TOP_LEFT
   - check: pipe.isFilled() is false
3. `FillableCell.setPipe(pipe)`
   - check: cell.getPipe() is the TOP_LEFT pipe
4. `FillableCell.toSingleChar()` -> expect return `PipePatterns.Unfilled.TOP_LEFT`
   - check: toSingleChar() returns PipePatterns.Unfilled.TOP_LEFT
   - check: pipe filled state remains false

### `07_fillable_cell_render-03`

**Branch / Loop Choices:**
- `alt`: cell contains a filled HORIZONTAL pipe

**Test Steps:**
1. `Pa19Factory.createFillableCell()` -> expect return `empty FillableCell`
   - check: cell.getPipe() is null
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `unfilled Pipe with shape HORIZONTAL`
   - check: pipe.getShape() is HORIZONTAL
   - check: pipe.isFilled() is false
3. `Pipe.setFilled(true)`
   - check: pipe.isFilled() is true
4. `FillableCell.setPipe(pipe)`
   - check: cell.getPipe() is the filled HORIZONTAL pipe
5. `FillableCell.toSingleChar()` -> expect return `PipePatterns.Filled.HORIZONTAL`
   - check: toSingleChar() returns PipePatterns.Filled.HORIZONTAL
   - check: pipe filled state remains true

## 08_pipe_connections_by_shape — getConnections returns the opening directions for every supported pipe shape

- Actor: `TestClient`
- Participants: `Pipe`, `Pa19Helper`, `Direction`

### `08_pipe_connections_by_shape-01`

**Branch / Loop Choices:**
- `alt`: shape is CROSS

**Test Steps:**
1. `Pa19Helper.pipeFromString("CR")` -> expect return `Pipe with shape CROSS`
   - check: pipe.getShape() is CROSS
2. `Pipe.getConnections()` -> expect return `list containing UP, DOWN, LEFT, and RIGHT`
   - check: getConnections() has size 4
   - check: getConnections() contains UP, DOWN, LEFT, and RIGHT
   - check: getConnections() contains four distinct directions

### `08_pipe_connections_by_shape-02`

**Branch / Loop Choices:**
- `alt`: shape is VERTICAL

**Test Steps:**
1. `Pa19Helper.pipeFromString("VT")` -> expect return `Pipe with shape VERTICAL`
   - check: pipe.getShape() is VERTICAL
2. `Pipe.getConnections()` -> expect return `list containing UP and DOWN`
   - check: getConnections() has size 2
   - check: getConnections() contains UP and DOWN
   - check: getConnections() contains neither LEFT nor RIGHT

### `08_pipe_connections_by_shape-03`

**Branch / Loop Choices:**
- `alt`: shape is TOP_RIGHT

**Test Steps:**
1. `Pa19Helper.pipeFromString("TR")` -> expect return `Pipe with shape TOP_RIGHT`
   - check: pipe.getShape() is TOP_RIGHT
2. `Pipe.getConnections()` -> expect return `list containing UP and RIGHT`
   - check: getConnections() has size 2
   - check: getConnections() contains UP and RIGHT
   - check: getConnections() contains neither DOWN nor LEFT

### `08_pipe_connections_by_shape-04`

**Branch / Loop Choices:**
- `alt`: shape is TOP_LEFT

**Test Steps:**
1. `Pa19Helper.pipeFromString("TL")` -> expect return `Pipe with shape TOP_LEFT`
   - check: pipe.getShape() is TOP_LEFT
2. `Pipe.getConnections()` -> expect return `list containing UP and LEFT`
   - check: getConnections() has size 2
   - check: getConnections() contains UP and LEFT
   - check: getConnections() contains neither DOWN nor RIGHT

### `08_pipe_connections_by_shape-05`

**Branch / Loop Choices:**
- `alt`: shape is BOTTOM_RIGHT

**Test Steps:**
1. `Pa19Helper.pipeFromString("BR")` -> expect return `Pipe with shape BOTTOM_RIGHT`
   - check: pipe.getShape() is BOTTOM_RIGHT
2. `Pipe.getConnections()` -> expect return `list containing DOWN and RIGHT`
   - check: getConnections() has size 2
   - check: getConnections() contains DOWN and RIGHT
   - check: getConnections() contains neither UP nor LEFT

### `08_pipe_connections_by_shape-06`

**Branch / Loop Choices:**
- `alt`: shape is BOTTOM_LEFT

**Test Steps:**
1. `Pa19Helper.pipeFromString("BL")` -> expect return `Pipe with shape BOTTOM_LEFT`
   - check: pipe.getShape() is BOTTOM_LEFT
2. `Pipe.getConnections()` -> expect return `list containing DOWN and LEFT`
   - check: getConnections() has size 2
   - check: getConnections() contains DOWN and LEFT
   - check: getConnections() contains neither UP nor RIGHT

### `08_pipe_connections_by_shape-07`

**Branch / Loop Choices:**
- `alt`: shape is HORIZONTAL

**Test Steps:**
1. `Pa19Helper.pipeFromString("HZ")` -> expect return `Pipe with shape HORIZONTAL`
   - check: pipe.getShape() is HORIZONTAL
2. `Pipe.getConnections()` -> expect return `list containing LEFT and RIGHT`
   - check: getConnections() has size 2
   - check: getConnections() contains LEFT and RIGHT
   - check: getConnections() contains neither UP nor DOWN

## 09_pipe_queue_peek — peek returns the front pipe without removing it or null when the queue is empty

- Actor: `TestClient`
- Participants: `PipeQueue`, `Game`, `Pa19Factory`, `Pa19Helper`

### `09_pipe_queue_peek-01`

**Branch / Loop Choices:**
- `alt`: queue is empty

**Test Steps:**
1. `Pa19Factory.createPipeQueue()` -> expect return `empty PipeQueue`
   - check: pipeQueue.getPipeQueue().isEmpty() is true
2. `PipeQueue.peek()` -> expect return `null`
   - check: peek() returns null
   - check: pipeQueue remains empty

### `09_pipe_queue_peek-02`

**Branch / Loop Choices:**
- `alt`: queue contains pipes

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 0, "W>WW\nW..W\nW.>W\nWWWW", pipes)` -> expect return `Game whose pipe queue contains [HZ, VT, TL, TR, BL]`
   - check: game.getPipeQueue().getPipeQueue().size() is 5
2. `Game.getPipeQueue()` -> expect return `PipeQueue containing [HZ, VT, TL, TR, BL]`
   - check: pipeQueue.getPipeQueue().size() is 5
   - check: pipeQueue.getPipeQueue().get(0).getShape() is HORIZONTAL
3. `PipeQueue.peek()` -> expect return `the HORIZONTAL pipe at the front`
   - check: peek() returns the same object as pipeQueue.getPipeQueue().get(0)
   - check: peek() shape is HORIZONTAL
   - check: pipeQueue size remains 5
   - check: queue order remains unchanged with HORIZONTAL first and VERTICAL second

## 10_pipe_queue_consume — consume removes the front pipe and refills the queue up to its maximum length

- Actor: `TestClient`
- Participants: `PipeQueue`, `Game`, `Pa19Factory`, `Pa19Helper`

### `10_pipe_queue_consume-01`

**Branch / Loop Choices:**
- `alt`: queue is empty

**Test Steps:**
1. `Pa19Factory.createPipeQueue()` -> expect return `empty PipeQueue`
   - check: pipeQueue.getPipeQueue().isEmpty() is true
   - check: pipeQueue.getMaxGenLength() is 5
2. `PipeQueue.consume()`
   - check: pipeQueue.getPipeQueue().size() is 5 after refilling to maxGenLength
   - check: every pipe in pipeQueue has filled state false
   - check: every pipe in pipeQueue has a non-null valid PipeShape

### `10_pipe_queue_consume-02`

**Branch / Loop Choices:**
- `alt`: queue is non-empty

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 0, "W>WW\nW..W\nW.>W\nWWWW", pipes)` -> expect return `Game whose pipe queue contains [HZ, VT, TL, TR, BL]`
   - check: game.getPipeQueue().getPipeQueue().size() is 5
   - check: game.getPipeQueue().peek().getShape() is HORIZONTAL
2. `Game.getPipeQueue()` -> expect return `PipeQueue containing [HZ, VT, TL, TR, BL]`
   - check: pipeQueue.getPipeQueue().size() is 5
3. `PipeQueue.consume()`
   - check: pipeQueue.getPipeQueue().size() remains 5
   - check: peek() is the original second VERTICAL pipe
   - check: the original front HORIZONTAL pipe object is no longer contained in pipeQueue
   - check: the last queue element is a newly generated unfilled pipe

## 11_pipe_queue_undo — undo restores a non-null pipe to the front of the queue and ignores null

- Actor: `TestClient`
- Participants: `PipeQueue`, `Game`, `Pipe`, `Pa19Factory`, `Pa19Helper`

### `11_pipe_queue_undo-01`

**Branch / Loop Choices:**
- `alt`: restored pipe is non-null and queue is initially empty

**Test Steps:**
1. `Pa19Factory.createPipeQueue()` -> expect return `empty PipeQueue`
   - check: pipeQueue.getPipeQueue().isEmpty() is true
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `restored Pipe with shape HORIZONTAL`
   - check: pipe.getShape() is HORIZONTAL
3. `PipeQueue.undo(pipe)`
   - check: pipeQueue.getPipeQueue().size() is 1
   - check: peek() returns the restored HORIZONTAL pipe
   - check: pipeQueue.getPipeQueue().get(0) is the restored HORIZONTAL pipe

### `11_pipe_queue_undo-02`

**Branch / Loop Choices:**
- `alt`: restored pipe is null

**Test Steps:**
1. `Pa19Factory.createPipeQueue()` -> expect return `empty PipeQueue`
   - check: pipeQueue.getPipeQueue().isEmpty() is true
2. `PipeQueue.undo(null)`
   - check: pipeQueue.getPipeQueue().isEmpty() is true
   - check: peek() returns null

### `11_pipe_queue_undo-03`

**Branch / Loop Choices:**
- `alt`: restored pipe is non-null and queue already contains pipes

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 0, "W>WW\nW..W\nW.>W\nWWWW", pipes)` -> expect return `Game whose pipe queue contains [HZ, VT, TL, TR, BL]`
   - check: game.getPipeQueue().getPipeQueue().size() is 5
2. `Game.getPipeQueue()` -> expect return `PipeQueue containing [HZ, VT, TL, TR, BL]`
   - check: pipeQueue.getPipeQueue().size() is 5
3. `Pa19Helper.pipeFromString("CR")` -> expect return `restored Pipe with shape CROSS`
   - check: pipe.getShape() is CROSS
4. `PipeQueue.undo(pipe)`
   - check: pipeQueue.getPipeQueue().size() is 6
   - check: peek() returns the restored CROSS pipe
   - check: the second element is the original HORIZONTAL pipe
   - check: the original five pipes keep their relative order

## 12_pipe_queue_generate_new_pipe — generateNewPipe creates an unfilled random pipe without modifying the queue

- Actor: `TestClient`
- Participants: `PipeQueue`, `Pipe`, `Game`, `Pa19Factory`, `Pa19Helper`

### `12_pipe_queue_generate_new_pipe-01`

**Branch / Loop Choices:**
- `alt`: queue is empty

**Test Steps:**
1. `Pa19Factory.createPipeQueue()` -> expect return `empty PipeQueue`
   - check: pipeQueue.getPipeQueue().isEmpty() is true
2. `PipeQueue.generateNewPipe()` -> expect return `newly created Pipe`
   - check: returned pipe is non-null
   - check: returned pipe filled state is false
   - check: returned pipe shape is a non-null valid PipeShape
   - check: pipeQueue.getPipeQueue().isEmpty() is true

### `12_pipe_queue_generate_new_pipe-02`

**Branch / Loop Choices:**
- `alt`: queue already contains pipes

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 0, "W>WW\nW..W\nW.>W\nWWWW", pipes)` -> expect return `Game whose pipe queue contains [HZ, VT, TL, TR, BL]`
   - check: game.getPipeQueue().getPipeQueue().size() is 5
2. `Game.getPipeQueue()` -> expect return `PipeQueue containing [HZ, VT, TL, TR, BL]`
   - check: pipeQueue.getPipeQueue().size() is 5
3. `PipeQueue.generateNewPipe()` -> expect return `newly created Pipe`
   - check: returned pipe is non-null
   - check: returned pipe filled state is false
   - check: returned pipe shape is a non-null valid PipeShape
   - check: pipeQueue.getPipeQueue().size() remains 5
   - check: pipeQueue contents and order are unchanged with HORIZONTAL first and VERTICAL second
   - check: returned pipe is not contained in pipeQueue

## 13_delay_bar_countdown_distance — DelayBar counts down each round and exposes water distance only after passing zero

- Actor: `TestClient`
- Participants: `DelayBar`, `Game`, `Pa19Helper`

### `13_delay_bar_countdown_distance-01`

**Branch / Loop Choices:**
- `alt`: delay has passed zero

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 1, "W>WW\nW..W\nW.>W\nWWWW", pipes)` -> expect return `Game initialized with delay 1`
   - check: game.getDelayBar().getInitialValue() is 1
   - check: game.getDelayBar().getCurrentValue() is 1
2. `Game.getDelayBar()` -> expect return `DelayBar with initialValue 1 and currentValue 1`
   - check: delayBar.getCurrentValue() is 1
3. `DelayBar.countdown()`
   - check: currentValue is 0 after first countdown
   - check: initialValue remains 1
4. `DelayBar.countdown()`
   - check: currentValue is -1 after second countdown
5. `DelayBar.distance()` -> expect return `1`
   - check: distance() returns 1 when currentValue is -1
   - check: currentValue remains -1
6. `DelayBar.countdown()`
   - check: currentValue becomes -2
7. `DelayBar.distance()` -> expect return `2`
   - check: distance() returns 2 when currentValue is -2
   - check: distance increases by one for each round after the delay has passed zero

### `13_delay_bar_countdown_distance-02`

**Branch / Loop Choices:**
- `alt`: delay is still positive while counting down

**Test Steps:**
1. `Pa19Helper.gameFromString(4, 4, 2, "W>WW\nW..W\nW.>W\nWWWW", pipes)` -> expect return `Game initialized with delay 2`
   - check: game.getDelayBar().getInitialValue() is 2
   - check: game.getDelayBar().getCurrentValue() is 2
2. `Game.getDelayBar()` -> expect return `DelayBar with initialValue 2 and currentValue 2`
   - check: delayBar.getInitialValue() is 2
   - check: delayBar.getCurrentValue() is 2
3. `DelayBar.distance()` -> expect return `0`
   - check: distance() returns 0 while currentValue is positive
   - check: currentValue remains 2
   - check: initialValue remains 2
4. `DelayBar.countdown()`
   - check: currentValue becomes 1
   - check: initialValue remains 2
5. `DelayBar.distance()` -> expect return `0`
   - check: distance() returns 0 while currentValue is positive
   - check: currentValue remains 1

## 14_cell_stack_push_pop — CellStack records placements in LIFO order and counts successful pops as undos

- Actor: `TestClient`
- Participants: `CellStack`, `FillableCell`, `Pa19Factory`

### `14_cell_stack_push_pop-01`

**Branch / Loop Choices:**
- `alt`: history is empty

**Test Steps:**
1. `Pa19Factory.createCellStack()` -> expect return `empty CellStack`
   - check: stack.getStack().isEmpty() is true
   - check: stack.getCount() is 0
2. `CellStack.pop()` -> expect return `null`
   - check: pop() returns null without throwing an exception
   - check: stack.getStack().isEmpty() is true
   - check: stack.getCount() remains 0
3. `CellStack.getUndoCount()` -> expect return `0`
   - check: getUndoCount() returns 0

### `14_cell_stack_push_pop-02`

**Branch / Loop Choices:**
- `alt`: history contains recorded cells

**Test Steps:**
1. `Pa19Factory.createCellStack()` -> expect return `empty CellStack`
   - check: stack.getStack().isEmpty() is true
   - check: stack.getCount() is 0
2. `Pa19Factory.createFillableCell()` -> expect return `first FillableCell cell1`
3. `Pa19Factory.createFillableCell()` -> expect return `second FillableCell cell2`
4. `CellStack.push(cell1)`
   - check: stack.getStack().size() is 1
   - check: the last stack element is cell1
   - check: stack.getCount() remains 0
5. `CellStack.push(cell2)`
   - check: stack.getStack().size() is 2
   - check: the last stack element is cell2
   - check: stack.getCount() remains 0
6. `CellStack.getUndoCount()` -> expect return `0`
   - check: getUndoCount() returns 0 before any pop
7. `CellStack.pop()` -> expect return `cell2`
   - check: pop() returns cell2
   - check: stack.getStack().size() is 1
   - check: the last stack element is cell1
   - check: stack.getCount() is 1
   - check: getUndoCount() returns 1
8. `CellStack.pop()` -> expect return `cell1`
   - check: pop() returns cell1
   - check: stack.getStack().isEmpty() is true
   - check: stack.getCount() is 2
9. `CellStack.getUndoCount()` -> expect return `2`
   - check: getUndoCount() returns 2

## 15_map_try_place_pipe — Map.tryPlacePipe places a pipe only on an empty fillable cell inside the playable area

- Actor: `TestClient`
- Participants: `Map`, `Pipe`, `FillableCell`, `Pa19Helper`

### `15_map_try_place_pipe-01`

**Branch / Loop Choices:**
- `alt`: target cell already contains a placed pipe

**Test Steps:**
1. `Pa19Helper.mapFromString(4, 4, "W>WW\nW..W\nW.>W\nWWWW")` -> expect return `Map with empty fillable cells`
   - check: map.getCell()[1][2] is an empty FillableCell
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `first Pipe with shape HORIZONTAL`
   - check: first pipe shape is HORIZONTAL
3. `Pa19Helper.pipeFromString("VT")` -> expect return `second Pipe with shape VERTICAL`
   - check: second pipe shape is VERTICAL
4. `Map.tryPlacePipe(1, 2, pipe1)` -> expect return `true`
   - check: first placement at [1][2] succeeds with HORIZONTAL pipe
5. `Map.tryPlacePipe(1, 2, pipe2)` -> expect return `false`
   - check: second placement returns false
   - check: cell [1][2].getPipe() is still the first HORIZONTAL pipe
   - check: second VERTICAL pipe remains unattached and unfilled

### `15_map_try_place_pipe-02`

**Branch / Loop Choices:**
- `alt`: target row 0 is outside the playable area

**Test Steps:**
1. `Pa19Helper.mapFromString(4, 4, "W>WW\nW..W\nW.>W\nWWWW")` -> expect return `Map with fillable cells [1][1], [1][2], [2][1]`
   - check: map.getCell()[1][2] is an empty FillableCell
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `unfilled Pipe with shape HORIZONTAL`
3. `Map.tryPlacePipe(0, 1, pipe)` -> expect return `false`
   - check: tryPlacePipe(0, 1, pipe) returns false
   - check: cell [0][1] remains a TerminationCell with no pipe attached
   - check: cell [1][2] remains empty

### `15_map_try_place_pipe-03`

**Branch / Loop Choices:**
- `alt`: target cell [1][0] is a boundary wall

**Test Steps:**
1. `Pa19Helper.mapFromString(4, 4, "W>WW\nW..W\nW.>W\nWWWW")` -> expect return `Map with boundary walls`
   - check: map.getCell()[1][0] is a Wall
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `unfilled Pipe with shape HORIZONTAL`
3. `Map.tryPlacePipe(1, 0, pipe)` -> expect return `false`
   - check: tryPlacePipe(1, 0, pipe) returns false
   - check: cell [1][0] remains a Wall
   - check: no map cell contains the pipe

### `15_map_try_place_pipe-04`

**Branch / Loop Choices:**
- `alt`: target cell [2][2] is a termination cell

**Test Steps:**
1. `Pa19Helper.mapFromString(4, 4, "W>WW\nW..W\nW.>W\nWWWW")` -> expect return `Map with source termination cell at [2][2]`
   - check: map.getCell()[2][2] is a TerminationCell with type SOURCE
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `unfilled Pipe with shape HORIZONTAL`
3. `Map.tryPlacePipe(2, 2, pipe)` -> expect return `false`
   - check: tryPlacePipe(2, 2, pipe) returns false
   - check: cell [2][2] remains a TerminationCell
   - check: cell [2][2] has no pipe attached

### `15_map_try_place_pipe-05`

**Branch / Loop Choices:**
- `alt`: target cell [1][2] is an empty fillable cell inside the playable area

**Test Steps:**
1. `Pa19Helper.mapFromString(4, 4, "W>WW\nW..W\nW.>W\nWWWW")` -> expect return `Map with fillable cells [1][1], [1][2], [2][1], source [2][2], and sink [0][1]`
   - check: map.getCell()[1][2] is a FillableCell with pipe null
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `unfilled Pipe with shape HORIZONTAL`
   - check: pipe.getShape() is HORIZONTAL
   - check: pipe.isFilled() is false
3. `Map.tryPlacePipe(1, 2, pipe)` -> expect return `true`
   - check: tryPlacePipe(1, 2, pipe) returns true
   - check: cell [1][2] is a FillableCell whose getPipe() returns pipe
   - check: cell [1][2].getCoord() has row 1 and col 2
   - check: pipe filled state remains false
   - check: cell [1][1] remains empty

## 16_map_undo_pipe — Map.undo clears a placed pipe, resets its fill state, and removes stale filled coordinates

- Actor: `TestClient`
- Participants: `Map`, `Pipe`, `FillableCell`, `Coordinate`, `Pa19Helper`

### `16_map_undo_pipe-01`

**Branch / Loop Choices:**
- `alt`: placed pipe was filled by water flow

**Test Steps:**
1. `Pa19Helper.mapFromString(5, 5, "WWWWW\nW>..>\nWWWWW\nWWWWW\nWWWWW")` -> expect return `Map with fillable cells [1][2], [1][3], source [1][1], and sink [1][4]`
   - check: map.getCell()[1][2] is an empty FillableCell
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `Pipe with shape HORIZONTAL`
   - check: pipe is unfilled
3. `Map.tryPlacePipe(1, 2, pipe)` -> expect return `true`
   - check: cell [1][2] contains pipe
4. `Map.fillBeginTile()`
   - check: map.getSourceCell().isFilled() is true
5. `Map.fillTiles(1)`
   - check: pipe.isFilled() is true
   - check: map.getFilledTiles() contains coordinate [1][2]
6. `Map.undo(coordOfCell_1_2)`
   - check: cell [1][2].getPipe() is null
   - check: former pipe filled state is false
   - check: map.getFilledTiles() no longer contains coordinate [1][2]
   - check: map.getFilledTiles().isEmpty() is true

### `16_map_undo_pipe-02`

**Branch / Loop Choices:**
- `alt`: placed pipe has not been filled by water

**Test Steps:**
1. `Pa19Helper.mapFromString(5, 5, "WWWWW\nW>..>\nWWWWW\nWWWWW\nWWWWW")` -> expect return `Map with fillable cells [1][2], [1][3], source [1][1], and sink [1][4]`
   - check: map.getCell()[1][2] is an empty FillableCell
   - check: map.getCell()[1][3] is an empty FillableCell
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `first Pipe with shape HORIZONTAL`
   - check: first pipe is unfilled
3. `Pa19Helper.pipeFromString("VT")` -> expect return `second Pipe with shape VERTICAL`
   - check: second pipe is unfilled
4. `Map.tryPlacePipe(1, 2, pipe1)` -> expect return `true`
   - check: cell [1][2] contains pipe1
5. `Map.tryPlacePipe(1, 3, pipe2)` -> expect return `true`
   - check: cell [1][3] contains pipe2
6. `Map.undo(coordOfCell_1_2)`
   - check: cell [1][2].getPipe() is null
   - check: former pipe1 filled state is false
   - check: map.getFilledTiles() does not contain coordinate [1][2]
   - check: cell [1][3].getPipe() is still pipe2

## 17_map_fill_tiles_distance — Map.fillTiles expands water up to the absolute distance and records filled pipes once

- Actor: `TestClient`
- Participants: `Map`, `Pipe`, `FillableCell`, `Coordinate`, `Pa19Helper`

### `17_map_fill_tiles_distance-01`

**Branch / Loop Choices:**
- `alt`: distance is zero or negative

**Test Steps:**
1. `Pa19Helper.mapFromString(5, 5, "WWWWW\nW>..>\nWWWWW\nWWWWW\nWWWWW")` -> expect return `Map with source [1][1] pointing RIGHT and fillable cells [1][2], [1][3]`
   - check: map.getSourceCell().getPointingTo() is RIGHT
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `first Pipe with shape HORIZONTAL`
3. `Pa19Helper.pipeFromString("HZ")` -> expect return `second Pipe with shape HORIZONTAL`
4. `Map.tryPlacePipe(1, 2, pipe1)` -> expect return `true`
   - check: first pipe is placed at [1][2]
5. `Map.tryPlacePipe(1, 3, pipe2)` -> expect return `true`
   - check: second pipe is placed at [1][3]
6. `Map.fillBeginTile()`
   - check: map.getSourceCell().isFilled() is true
7. `Map.fillTiles(0)`
   - check: pipe1 filled state is false
   - check: pipe2 filled state is false
   - check: map.getFilledTiles().isEmpty() is true

### `17_map_fill_tiles_distance-02`

**Branch / Loop Choices:**
- `alt`: distance is one

**Test Steps:**
1. `Pa19Helper.mapFromString(5, 5, "WWWWW\nW>..>\nWWWWW\nWWWWW\nWWWWW")` -> expect return `Map with source [1][1] pointing RIGHT and fillable cells [1][2], [1][3]`
   - check: map.getSourceCell().getPointingTo() is RIGHT
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `first Pipe with shape HORIZONTAL`
3. `Pa19Helper.pipeFromString("HZ")` -> expect return `second Pipe with shape HORIZONTAL`
4. `Map.tryPlacePipe(1, 2, pipe1)` -> expect return `true`
   - check: first pipe is placed at [1][2]
5. `Map.tryPlacePipe(1, 3, pipe2)` -> expect return `true`
   - check: second pipe is placed at [1][3]
6. `Map.fillBeginTile()`
   - check: map.getSourceCell().isFilled() is true
7. `Map.fillTiles(1)`
   - check: pipe1 filled state is true
   - check: pipe2 filled state is false
   - check: map.getFilledTiles() contains coordinate [1][2]
   - check: map.getFilledTiles() does not contain coordinate [1][3]
   - check: map.getFilledTiles().size() is 1
   - check: map.getPrevFilledTiles() is 0
   - check: map.getPrevFilledDistance() is 1

### `17_map_fill_tiles_distance-03`

**Branch / Loop Choices:**
- `alt`: distance is two

**Test Steps:**
1. `Pa19Helper.mapFromString(5, 5, "WWWWW\nW>..>\nWWWWW\nWWWWW\nWWWWW")` -> expect return `Map with source [1][1] pointing RIGHT and fillable cells [1][2], [1][3]`
   - check: map.getSourceCell().getPointingTo() is RIGHT
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `first Pipe with shape HORIZONTAL`
3. `Pa19Helper.pipeFromString("HZ")` -> expect return `second Pipe with shape HORIZONTAL`
4. `Map.tryPlacePipe(1, 2, pipe1)` -> expect return `true`
   - check: first pipe is placed at [1][2]
5. `Map.tryPlacePipe(1, 3, pipe2)` -> expect return `true`
   - check: second pipe is placed at [1][3]
6. `Map.fillBeginTile()`
   - check: map.getSourceCell().isFilled() is true
7. `Map.fillTiles(2)`
   - check: pipe1 filled state is true
   - check: pipe2 filled state is true
   - check: map.getFilledTiles() contains coordinate [1][2]
   - check: map.getFilledTiles() contains coordinate [1][3]
   - check: map.getFilledTiles().size() is 2
   - check: map.getPrevFilledDistance() is 2
8. `Map.fillTiles(2)`
   - check: map.getFilledTiles().size() remains 2 with no duplicate coordinates
   - check: map.getPrevFilledTiles() is 2
   - check: map.getPrevFilledDistance() is 2

## 18_map_fill_tiles_connections — Water flows only through pipes whose openings mutually connect

- Actor: `TestClient`
- Participants: `Map`, `Pipe`, `FillableCell`, `Pa19Helper`

### `18_map_fill_tiles_connections-01`

**Branch / Loop Choices:**
- `alt`: both horizontal pipes connect source to sink chain

**Test Steps:**
1. `Pa19Helper.mapFromString(5, 5, "WWWWW\nW>..>\nWWWWW\nWWWWW\nWWWWW")` -> expect return `Map with source [1][1] pointing RIGHT and fillable cells [1][2], [1][3]`
   - check: map.getSourceCell().getPointingTo() is RIGHT
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `first Pipe with shape HORIZONTAL`
3. `Pa19Helper.pipeFromString("HZ")` -> expect return `second Pipe with shape HORIZONTAL`
4. `Map.tryPlacePipe(1, 2, pipe1)` -> expect return `true`
   - check: first pipe is placed at [1][2]
5. `Map.tryPlacePipe(1, 3, pipe2)` -> expect return `true`
   - check: second pipe is placed at [1][3]
6. `Map.fillBeginTile()`
   - check: map.getSourceCell().isFilled() is true
7. `Map.fillTiles(2)`
   - check: pipe1 filled state is true
   - check: pipe2 filled state is true
   - check: map.getFilledTiles() contains coordinates [1][2] and [1][3]

### `18_map_fill_tiles_connections-02`

**Branch / Loop Choices:**
- `alt`: first pipe does not open toward the source

**Test Steps:**
1. `Pa19Helper.mapFromString(5, 5, "WWWWW\nW>..>\nWWWWW\nWWWWW\nWWWWW")` -> expect return `Map with source [1][1] pointing RIGHT and fillable cells [1][2], [1][3]`
   - check: map.getSourceCell().getPointingTo() is RIGHT
2. `Pa19Helper.pipeFromString("VT")` -> expect return `first Pipe with shape VERTICAL`
3. `Pa19Helper.pipeFromString("HZ")` -> expect return `second Pipe with shape HORIZONTAL`
4. `Map.tryPlacePipe(1, 2, pipe1)` -> expect return `true`
   - check: first pipe is placed at [1][2]
5. `Map.tryPlacePipe(1, 3, pipe2)` -> expect return `true`
   - check: second pipe is placed at [1][3]
6. `Map.fillBeginTile()`
   - check: map.getSourceCell().isFilled() is true
7. `Map.fillTiles(2)`
   - check: pipe1 filled state is false
   - check: pipe2 filled state is false
   - check: map.getFilledTiles().isEmpty() is true

### `18_map_fill_tiles_connections-03`

**Branch / Loop Choices:**
- `alt`: first pipe connects to source but second pipe is misoriented

**Test Steps:**
1. `Pa19Helper.mapFromString(5, 5, "WWWWW\nW>..>\nWWWWW\nWWWWW\nWWWWW")` -> expect return `Map with source [1][1] pointing RIGHT and fillable cells [1][2], [1][3]`
   - check: map.getSourceCell().getPointingTo() is RIGHT
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `first Pipe with shape HORIZONTAL`
3. `Pa19Helper.pipeFromString("VT")` -> expect return `second Pipe with shape VERTICAL`
4. `Map.tryPlacePipe(1, 2, pipe1)` -> expect return `true`
   - check: first pipe is placed at [1][2]
5. `Map.tryPlacePipe(1, 3, pipe2)` -> expect return `true`
   - check: second pipe is placed at [1][3]
6. `Map.fillBeginTile()`
   - check: map.getSourceCell().isFilled() is true
7. `Map.fillTiles(2)`
   - check: pipe1 filled state is true
   - check: pipe2 filled state is false
   - check: map.getFilledTiles() contains coordinate [1][2]
   - check: map.getFilledTiles() does not contain coordinate [1][3]

## 19_map_check_path — Map.checkPath detects a connected source-to-sink path independently of pipe fill state

- Actor: `TestClient`
- Participants: `Map`, `Pipe`, `TerminationCell`, `Pa19Helper`

### `19_map_check_path-01`

**Branch / Loop Choices:**
- `alt`: horizontal pipe connects unfilled source to sink

**Test Steps:**
1. `Pa19Helper.mapFromString(4, 4, "WWWW\nW>.>\nWWWW\nWWWW")` -> expect return `Map with source [1][1], fillable cell [1][2], and sink [1][3]`
   - check: map.getSourceCell().getPointingTo() is RIGHT
   - check: map.getSinkCell().getPointingTo() is RIGHT
   - check: map.getCell()[1][2] is an empty FillableCell
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `unfilled Pipe with shape HORIZONTAL`
   - check: pipe.isFilled() is false
3. `Map.tryPlacePipe(1, 2, pipe)` -> expect return `true`
   - check: cell [1][2] contains pipe
4. `Map.checkPath()` -> expect return `true`
   - check: checkPath() returns true
   - check: cell [1][2] still contains the HORIZONTAL pipe
   - check: pipe filled state remains false
   - check: map.getFilledTiles() is empty

### `19_map_check_path-02`

**Branch / Loop Choices:**
- `alt`: horizontal pipe connects already filled source to sink

**Test Steps:**
1. `Pa19Helper.mapFromString(4, 4, "WWWW\nW>.>\nWWWW\nWWWW")` -> expect return `Map with source [1][1], fillable cell [1][2], and sink [1][3]`
   - check: map.getCell()[1][2] is an empty FillableCell
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `Pipe with shape HORIZONTAL`
   - check: pipe.shape is HORIZONTAL
3. `Pipe.setFilled(true)`
   - check: pipe.isFilled() is true
4. `Map.tryPlacePipe(1, 2, pipe)` -> expect return `true`
   - check: cell [1][2] contains the filled HORIZONTAL pipe
5. `Map.checkPath()` -> expect return `true`
   - check: checkPath() returns true regardless of pipe filled state
   - check: cell [1][2] still contains pipe
   - check: pipe filled state remains true
   - check: map.getFilledTiles() is empty

### `19_map_check_path-03`

**Branch / Loop Choices:**
- `alt`: intermediate cell is empty

**Test Steps:**
1. `Pa19Helper.mapFromString(4, 4, "WWWW\nW>.>\nWWWW\nWWWW")` -> expect return `Map with source [1][1], empty fillable cell [1][2], and sink [1][3]`
   - check: map.getCell()[1][2] is an empty FillableCell
   - check: map.getCell()[1][2].getPipe() is null
2. `Map.checkPath()` -> expect return `false`
   - check: checkPath() returns false
   - check: cell [1][2] remains empty
   - check: map.getFilledTiles() is empty

### `19_map_check_path-04`

**Branch / Loop Choices:**
- `alt`: vertical pipe cannot connect source to sink

**Test Steps:**
1. `Pa19Helper.mapFromString(4, 4, "WWWW\nW>.>\nWWWW\nWWWW")` -> expect return `Map with source [1][1], fillable cell [1][2], and sink [1][3]`
   - check: map.getCell()[1][2] is an empty FillableCell
2. `Pa19Helper.pipeFromString("VT")` -> expect return `unfilled Pipe with shape VERTICAL`
3. `Map.tryPlacePipe(1, 2, pipe)` -> expect return `true`
   - check: cell [1][2] contains pipe
4. `Map.checkPath()` -> expect return `false`
   - check: checkPath() returns false
   - check: cell [1][2] still contains the VERTICAL pipe
   - check: pipe filled state remains false
   - check: map.getFilledTiles() is empty

## 20_map_has_lost — Map.hasLost reports true only after water started and the latest flow filled no new pipe

- Actor: `TestClient`
- Participants: `Map`, `Pipe`, `TerminationCell`, `Pa19Helper`

### `20_map_has_lost-01`

**Branch / Loop Choices:**
- `alt`: latest flow update filled no new pipe

**Test Steps:**
1. `Pa19Helper.mapFromString(4, 4, "WWWW\nW>.>\nWWWW\nWWWW")` -> expect return `Map with source [1][1] pointing RIGHT, fillable cell [1][2], and sink [1][3]`
   - check: map.getSourceCell().isFilled() is false
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `unfilled Pipe with shape HORIZONTAL`
3. `Map.tryPlacePipe(1, 2, pipe)` -> expect return `true`
   - check: cell [1][2] contains pipe
4. `Map.fillBeginTile()`
   - check: map.getSourceCell().isFilled() is true
5. `Map.fillTiles(1)`
   - check: pipe filled state is true
   - check: map.getFilledTiles().size() is 1
6. `Map.fillTiles(1)`
   - check: map.getFilledTiles().size() remains 1
7. `Map.hasLost()` -> expect return `true`
   - check: hasLost() returns true
   - check: source cell filled state is true
   - check: pipe filled state remains true
   - check: map.getFilledTiles().size() is 1

### `20_map_has_lost-02`

**Branch / Loop Choices:**
- `alt`: source is filled but no flow update has been attempted

**Test Steps:**
1. `Pa19Helper.mapFromString(4, 4, "WWWW\nW>.>\nWWWW\nWWWW")` -> expect return `Map with source [1][1] pointing RIGHT, fillable cell [1][2], and sink [1][3]`
   - check: map.getSourceCell().isFilled() is false
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `unfilled Pipe with shape HORIZONTAL`
3. `Map.tryPlacePipe(1, 2, pipe)` -> expect return `true`
   - check: cell [1][2] contains pipe
4. `Map.fillBeginTile()`
   - check: map.getSourceCell().isFilled() is true
5. `Map.hasLost()` -> expect return `false`
   - check: hasLost() returns false
   - check: source cell filled state is true
   - check: map.getFilledTiles() is empty

### `20_map_has_lost-03`

**Branch / Loop Choices:**
- `alt`: latest flow update filled a new pipe

**Test Steps:**
1. `Pa19Helper.mapFromString(4, 4, "WWWW\nW>.>\nWWWW\nWWWW")` -> expect return `Map with source [1][1] pointing RIGHT, fillable cell [1][2], and sink [1][3]`
   - check: map.getSourceCell().isFilled() is false
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `unfilled Pipe with shape HORIZONTAL`
3. `Map.tryPlacePipe(1, 2, pipe)` -> expect return `true`
   - check: cell [1][2] contains pipe
4. `Map.fillBeginTile()`
   - check: map.getSourceCell().isFilled() is true
5. `Map.fillTiles(1)`
   - check: pipe filled state is true
   - check: map.getFilledTiles() contains coordinate [1][2]
6. `Map.hasLost()` -> expect return `false`
   - check: hasLost() returns false
   - check: map.getFilledTiles().size() is 1

### `20_map_has_lost-04`

**Branch / Loop Choices:**
- `alt`: source water has not started

**Test Steps:**
1. `Pa19Helper.mapFromString(4, 4, "WWWW\nW>.>\nWWWW\nWWWW")` -> expect return `Map with source [1][1] pointing RIGHT, fillable cell [1][2], and sink [1][3]`
   - check: map.getSourceCell().isFilled() is false
2. `Pa19Helper.pipeFromString("HZ")` -> expect return `unfilled Pipe with shape HORIZONTAL`
3. `Map.tryPlacePipe(1, 2, pipe)` -> expect return `true`
   - check: cell [1][2] contains pipe
4. `Map.hasLost()` -> expect return `false`
   - check: hasLost() returns false
   - check: source cell filled state is false
   - check: map.getFilledTiles() is empty

