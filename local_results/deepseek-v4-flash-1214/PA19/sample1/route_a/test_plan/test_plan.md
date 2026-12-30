# GraphWalker Test Plan

- Engine: `GraphWalker 4.3.3`
- Generator: `quick_random(edge_coverage(100)) + a_star(reached_vertex(v_start))`
- Seed: `42`

## Summary

| Scenario | Vertices | Edges | Edge Coverage | Test Cases | Time (ms) |
| --- | ---: | ---: | ---: | ---: | ---: |
| `01_place_pipe_and_undo` | 12 | 13 | 100% (13/13) | 2 | 902 |
| `02_pipe_queue_and_skip` | 17 | 18 | 100% (18/18) | 2 | 33 |
| `03_delay_and_water_flow` | 19 | 21 | 100% (21/21) | 3 | 31 |
| `04_win_path_check` | 12 | 13 | 100% (13/13) | 2 | 21 |
| `05_loss_condition_check` | 20 | 22 | 100% (22/22) | 3 | 20 |
| `06_pipe_connections_and_cell_rendering` | 12 | 14 | 100% (14/14) | 2 | 17 |
| `07_cell_stack_history` | 13 | 14 | 100% (14/14) | 2 | 18 |
| `08_map_place_and_undo_pipe` | 14 | 16 | 100% (16/16) | 3 | 20 |
| **Total** | | | | **19** | |

## 01_place_pipe_and_undo — Place a pipe and undo the placement, including invalid placement and empty undo

- Actor: `Player`
- Participants: `Game`, `Map`, `PipeQueue`, `CellStack`, `FillableCell`

### `01_place_pipe_and_undo-01`

**Branch / Loop Choices:**
- `alt`: the target cell [1,1] is inside the playable area, is a fillable cell and is currently empty

**Test Steps:**
1. `Game.placePipe(1, 'A')` -> expect return `true`
   - check: game.getNumOfSteps() == 1
   - check: cell [1][1] is a FillableCell whose getPipe() equals the former front pipe of pipeQueue
   - check: game.getCellStack().getStack().size() == 1
   - check: game.getPipeQueue().getPipeQueue().size() == game.getPipeQueue().getMaxGenLength()
   - check: the former front pipe is no longer at the front of the pipe queue
2. `Game.undoStep()` -> expect return `true`
   - check: game.getNumOfSteps() == 2
   - check: cell [1][1].getPipe() == null
   - check: game.getPipeQueue().peek() equals the pipe that was placed
   - check: game.getCellStack().getStack().isEmpty()
   - check: game.getCellStack().getUndoCount() == 1

### `01_place_pipe_and_undo-02`

**Branch / Loop Choices:**
- `alt`: the target cell is a wall, is outside the playable area, or is already occupied by a pipe

**Test Steps:**
1. `Game.placePipe(1, 'A')` -> expect return `false`
   - check: game.getNumOfSteps() == 0
   - check: cell [1][1] keeps its previous content
   - check: game.getPipeQueue().getPipeQueue() is unchanged
   - check: game.getCellStack().getStack().isEmpty()
   - check: game.getCellStack().getUndoCount() == 0
2. `Game.undoStep()` -> expect return `false`
   - check: game.getNumOfSteps() == 0
   - check: game.getCellStack().getStack().isEmpty()
   - check: game.getCellStack().getUndoCount() == 0
   - check: game.getPipeQueue().getPipeQueue() is unchanged
   - check: no exception is thrown

## 02_pipe_queue_and_skip — Inspect, consume, restore and skip pipes on the pipe queue

- Actor: `Player`
- Participants: `Game`, `PipeQueue`, `Pipe`

### `02_pipe_queue_and_skip-01`

**Branch / Loop Choices:**
- `alt`: the pipe queue is empty

**Test Steps:**
1. `PipeQueue.generateNewPipe()` -> expect return `a new Pipe`
   - check: returned pipe is not null
   - check: returned pipe.isFilled() == false
   - check: returned pipe.getShape() is one of the supported PipeShape values
   - check: pipeQueue.getPipeQueue() size and contents are unchanged
2. `PipeQueue.peek()` -> expect return `null`
   - check: pipeQueue.getPipeQueue().isEmpty()
   - check: no exception is thrown

### `02_pipe_queue_and_skip-02`

**Branch / Loop Choices:**
- `alt`: the pipe queue contains at least one front pipe

**Test Steps:**
1. `PipeQueue.generateNewPipe()` -> expect return `a new Pipe`
   - check: returned pipe is not null
   - check: returned pipe.isFilled() == false
   - check: returned pipe.getShape() is one of the supported PipeShape values
   - check: pipeQueue.getPipeQueue() size and contents are unchanged
2. `PipeQueue.peek()` -> expect return `the front pipe`
   - check: returned pipe equals pipeQueue.getPipeQueue().get(0)
   - check: pipeQueue.getPipeQueue() size and contents are unchanged
3. `PipeQueue.consume()`
   - check: the previous front pipe is removed from the queue
   - check: the remaining pipes keep their relative order
   - check: pipeQueue.getPipeQueue().size() == pipeQueue.getMaxGenLength()
4. `PipeQueue.undo(restoredPipe)`
   - check: pipeQueue.peek() equals restoredPipe
   - check: the queue size increased by one compared with before undo
   - check: all previously queued pipes keep their relative order after restoredPipe
5. `Game.skipPipe()`
   - check: game.getNumOfSteps() increased by one
   - check: the front pipe was discarded and the queue was refilled to its maximum length
   - check: the board, placement history and delay bar are unchanged

## 03_delay_and_water_flow — Count down the delay bar, advance game state and fill reachable tiles by distance

- Actor: `TestClient`
- Participants: `Game`, `DelayBar`, `Map`

### `03_delay_and_water_flow-01`

**Branch / Loop Choices:**
- `loop` (iterations=0): perform one update round while the delay bar is still positive
- `alt`: the current fill distance is positive

**Test Steps:**
1. `DelayBar.countdown()`
   - check: delayBar.getCurrentValue() == delayBar.getInitialValue() - 1
   - check: delayBar.getInitialValue() is unchanged
2. `DelayBar.distance()` -> expect return `a non-negative int equal to the current water-fill distance`
   - check: returned distance >= 0
   - check: delayBar state is unchanged by distance()
3. `Game.updateState()`
   - check: game.getDelayBar().getCurrentValue() decreased by one
   - check: after the delay has ended the map sourceCell.isFilled() == true
   - check: the queue, placement history and numOfSteps are unchanged
4. `Map.fillTiles(distance)`
   - check: every pipe reachable from the source by mutually compatible connections within distance is marked filled
   - check: each newly filled pipe coordinate is recorded once in map.getFilledTiles()
   - check: pipes beyond the supplied distance remain unfilled
   - check: map.getPrevFilledTiles() and map.getPrevFilledDistance() reflect the latest water update

### `03_delay_and_water_flow-02`

**Branch / Loop Choices:**
- `loop` (iterations=0): perform one update round while the delay bar is still positive
- `alt`: the current fill distance is zero after the delay has ended

**Test Steps:**
1. `DelayBar.countdown()`
   - check: delayBar.getCurrentValue() == delayBar.getInitialValue() - 1
   - check: delayBar.getInitialValue() is unchanged
2. `DelayBar.distance()` -> expect return `a non-negative int equal to the current water-fill distance`
   - check: returned distance >= 0
   - check: delayBar state is unchanged by distance()
3. `Game.updateState()`
   - check: game.getDelayBar().getCurrentValue() decreased by one
   - check: after the delay has ended the map sourceCell.isFilled() == true
   - check: the queue, placement history and numOfSteps are unchanged
4. `Map.fillTiles(0)`
   - check: map.getSourceCell().isFilled() == true
   - check: no pipe beyond the source is marked filled
   - check: map.getPrevFilledDistance() reflects the update for loss detection

### `03_delay_and_water_flow-03`

**Branch / Loop Choices:**
- `loop` (iterations=1): perform one update round while the delay bar is still positive
- `alt`: the current fill distance is zero after the delay has ended

**Test Steps:**
1. `DelayBar.countdown()`
   - check: delayBar.getCurrentValue() == delayBar.getInitialValue() - 1
   - check: delayBar.getInitialValue() is unchanged
2. `DelayBar.distance()` -> expect return `a non-negative int equal to the current water-fill distance`
   - check: returned distance >= 0
   - check: delayBar state is unchanged by distance()
3. `Game.updateState()`
   - check: game.getDelayBar().getCurrentValue() decreased by one
   - check: while the delay remains positive the source cell is not filled
   - check: while the delay remains positive no pipe is marked filled
4. `Game.updateState()`
   - check: game.getDelayBar().getCurrentValue() decreased by one
   - check: after the delay has ended the map sourceCell.isFilled() == true
   - check: the queue, placement history and numOfSteps are unchanged
5. `Map.fillTiles(0)`
   - check: map.getSourceCell().isFilled() == true
   - check: no pipe beyond the source is marked filled
   - check: map.getPrevFilledDistance() reflects the update for loss detection

## 04_win_path_check — Check source-to-sink connectivity regardless of pipe filled state

- Actor: `Player`
- Participants: `Game`, `Map`, `Pipe`

### `04_win_path_check-01`

**Branch / Loop Choices:**
- `alt`: a connected path exists from the source stepping out in its pointing direction through mutually connected pipes to the sink

**Test Steps:**
1. `Game.hasWon()` -> expect return `true`
   - check: the path is found even when the pipes along it are unfilled
   - check: no pipe filled state or map cell is modified by the query
2. `Map.checkPath()` -> expect return `true`
   - check: map.getFilledTiles() is unchanged
   - check: sourceCell and sinkCell filled flags are unchanged

### `04_win_path_check-02`

**Branch / Loop Choices:**
- `alt`: no complete path exists because a pipe is missing or openings do not mutually connect

**Test Steps:**
1. `Game.hasWon()` -> expect return `false`
   - check: no pipe filled state or map cell is modified by the query
2. `Map.checkPath()` -> expect return `false`
   - check: map.getFilledTiles() is unchanged
   - check: sourceCell and sinkCell filled flags are unchanged

## 05_loss_condition_check — Detect the loss condition only after delay ends and an advancing update fills no new pipe

- Actor: `Player`
- Participants: `Game`, `Map`, `DelayBar`

### `05_loss_condition_check-01`

**Branch / Loop Choices:**
- `alt`: the delay has ended and the water-flow update fills at least one new pipe

**Test Steps:**
1. `Game.updateState()`
   - check: at least one pipe is newly marked filled by the update
   - check: map.getFilledTiles() contains the newly filled pipe coordinate
2. `Map.hasLost()` -> expect return `false`
   - check: water is advancing so the loss condition is not reached
3. `Game.hasLost()` -> expect return `false`
   - check: game state is unchanged by the query

### `05_loss_condition_check-02`

**Branch / Loop Choices:**
- `alt`: the initial delay is still positive after the update

**Test Steps:**
1. `Game.updateState()`
   - check: game.getDelayBar().getCurrentValue() decreased by one
   - check: game.getMap().getSourceCell().isFilled() == false
2. `Game.hasLost()` -> expect return `false`
   - check: no loss is reported before the delay has ended
   - check: game state is unchanged by the query

### `05_loss_condition_check-03`

**Branch / Loop Choices:**
- `alt`: the delay has ended and the water-flow update fills no new pipe

**Test Steps:**
1. `Game.updateState()`
   - check: game.getDelayBar().getCurrentValue() became zero or below
   - check: the source is marked filled and water has started advancing
2. `Map.hasLost()` -> expect return `true`
   - check: the latest advancing update added no new filled pipe
   - check: map.getPrevFilledDistance() is positive
3. `Game.hasLost()` -> expect return `true`
   - check: game state is unchanged by the query

## 06_pipe_connections_and_cell_rendering — Query pipe opening directions and render fillable cells as characters

- Actor: `TestClient`
- Participants: `Pipe`, `PipeShape`, `FillableCell`, `Direction`

### `06_pipe_connections_and_cell_rendering-01`

**Branch / Loop Choices:**
- `loop` (iterations=1): for each supported pipe shape to inspect
- `alt`: the fillable cell is empty (pipe is null)

**Test Steps:**
1. `Pipe.getConnections()` -> expect return `the list of directions in which the pipe is open`
   - check: returned list is non-null
   - check: returned list has four directions for CROSS
   - check: returned list has exactly two directions for every non-CROSS shape
   - check: returned directions match the openings of the pipe's shape
   - check: pipe state is unchanged
2. `FillableCell.toSingleChar()` -> expect return `'.'`
   - check: fillableCell.getPipe() remains null

### `06_pipe_connections_and_cell_rendering-02`

**Branch / Loop Choices:**
- `loop` (iterations=0): for each supported pipe shape to inspect
- `alt`: the fillable cell holds a pipe

**Test Steps:**
1. `FillableCell.toSingleChar()` -> expect return `the rendering character of the placed pipe`
   - check: returned character equals pipe.toSingleChar()
   - check: returned character matches PipePatterns for the pipe shape and filled state

## 07_cell_stack_history — Push placed cells, pop in LIFO order and track cumulative undo count

- Actor: `TestClient`
- Participants: `CellStack`, `FillableCell`

### `07_cell_stack_history-01`

**Branch / Loop Choices:**
- `alt`: the placement history is empty

**Test Steps:**
1. `CellStack.pop()` -> expect return `null`
   - check: no exception is thrown
   - check: cellStack.getStack().isEmpty()
   - check: cellStack.getUndoCount() is unchanged
2. `CellStack.getUndoCount()` -> expect return `the cumulative number of successful undo actions`
   - check: returned value equals the number of non-null pops performed
   - check: returned value is not equal to the current stack size when they differ
   - check: cellStack state is unchanged by the query

### `07_cell_stack_history-02`

**Branch / Loop Choices:**
- `alt`: the placement history is non-empty after a placed cell has been pushed

**Test Steps:**
1. `CellStack.push(cell)`
   - check: cellStack.getStack().size() increased by one
   - check: cellStack.getStack().get(cellStack.getStack().size() - 1) equals cell
   - check: cellStack.getUndoCount() is unchanged
2. `CellStack.pop()` -> expect return `the most recently pushed FillableCell`
   - check: returned cell equals the top entry before the pop
   - check: cellStack.getStack().size() decreased by one
   - check: cellStack.getUndoCount() increased by one
3. `CellStack.getUndoCount()` -> expect return `the cumulative number of successful undo actions`
   - check: returned value equals the number of non-null pops performed
   - check: returned value is not equal to the current stack size when they differ
   - check: cellStack state is unchanged by the query

## 08_map_place_and_undo_pipe — Place a pipe on the map and clear it by coordinate, including invalid targets

- Actor: `TestClient`
- Participants: `Map`, `Pipe`, `Coordinate`, `FillableCell`

### `08_map_place_and_undo_pipe-01`

**Branch / Loop Choices:**
- `alt`: row or column is outside the playable range

**Test Steps:**
1. `Map.tryPlacePipe(1, 1, pipe)` -> expect return `false`
   - check: no exception is thrown
   - check: the map cell array is unchanged

### `08_map_place_and_undo_pipe-02`

**Branch / Loop Choices:**
- `alt`: row and column are inside the playable area and the target cell is a fillable cell that is currently empty

**Test Steps:**
1. `Map.tryPlacePipe(1, 1, pipe)` -> expect return `true`
   - check: map.getCell()[1][1] is a FillableCell whose getPipe() equals pipe
   - check: no other cell is changed
2. `Map.undo(coord(1, 1))`
   - check: map.getCell()[1][1].getPipe() == null
   - check: no other cell is changed
   - check: the removed pipe is no longer on the board

### `08_map_place_and_undo_pipe-03`

**Branch / Loop Choices:**
- `alt`: the target cell is a wall or termination cell, or the target fillable cell already holds a pipe

**Test Steps:**
1. `Map.tryPlacePipe(1, 1, pipe)` -> expect return `false`
   - check: the target cell keeps its previous content
   - check: no other cell is changed
2. `Map.undo(coord(1, 1))`
   - check: the map remains unchanged
   - check: no exception is thrown

