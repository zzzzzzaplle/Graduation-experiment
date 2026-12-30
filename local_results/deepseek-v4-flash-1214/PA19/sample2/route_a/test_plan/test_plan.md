# GraphWalker Test Plan

- Engine: `GraphWalker 4.3.3`
- Generator: `quick_random(edge_coverage(100)) + a_star(reached_vertex(v_start))`
- Seed: `42`

## Summary

| Scenario | Vertices | Edges | Edge Coverage | Test Cases | Time (ms) |
| --- | ---: | ---: | ---: | ---: | ---: |
| `01_place_pipe_success_and_failure` | 8 | 9 | 100% (9/9) | 2 | 867 |
| `02_place_and_undo_step` | 9 | 10 | 100% (10/10) | 2 | 25 |
| `03_skip_pipe_and_queue_refill` | 6 | 7 | 100% (7/7) | 2 | 17 |
| `04_pipe_queue_peek_and_consume` | 9 | 10 | 100% (10/10) | 2 | 15 |
| `05_pipe_queue_undo_and_generate` | 5 | 5 | 100% (5/5) | 1 | 13 |
| `06_delay_bar_countdown_and_distance` | 11 | 13 | 100% (13/13) | 2 | 17 |
| `07_cell_stack_push_pop_and_undo_count` | 13 | 15 | 100% (15/15) | 2 | 17 |
| `08_fillable_cell_render_and_pipe_connections` | 13 | 16 | 100% (16/16) | 3 | 20 |
| `09_map_try_place_and_undo` | 9 | 10 | 100% (10/10) | 2 | 21 |
| `10_map_fill_tiles_and_check_path` | 12 | 14 | 100% (14/14) | 2 | 15 |
| `11_map_has_lost` | 9 | 10 | 100% (10/10) | 2 | 16 |
| `12_game_update_state_and_win_check` | 12 | 14 | 100% (14/14) | 3 | 15 |
| `13_game_has_lost_after_delay` | 11 | 13 | 100% (13/13) | 2 | 16 |
| **Total** | | | | **27** | |

## 01_place_pipe_success_and_failure — Place the front pipe on valid and invalid target cells

- Actor: `Player`
- Participants: `Game`

### `01_place_pipe_success_and_failure-01`

**Branch / Loop Choices:**
- `alt`: the target cell [1][1] is an empty fillable cell inside the playable area and the queue is non-empty

**Test Steps:**
1. `Game.placePipe(1, 'A')` -> expect return `true`
   - check: map cell [1][1] contains the previous front pipe of the queue
   - check: the previous front pipe is removed from the queue and the queue size is at least maxGenLength
   - check: cellStack stack size increased by one and its last element is the cell at [1][1]
   - check: numOfSteps increased by one

### `01_place_pipe_success_and_failure-02`

**Branch / Loop Choices:**
- `alt`: the target row or column is outside the playable area, the target cell is a wall or termination cell, the target cell is already occupied, or the queue is empty

**Test Steps:**
1. `Game.placePipe(1, 'A')` -> expect return `false`
   - check: map cell contents are unchanged
   - check: queue order and size are unchanged
   - check: cellStack stack is unchanged
   - check: numOfSteps is unchanged

## 02_place_and_undo_step — Place a pipe then undo it and attempt undo with empty history

- Actor: `Player`
- Participants: `Game`

### `02_place_and_undo_step-01`

**Branch / Loop Choices:**
- `alt`: a placement was recorded earlier so the history is non-empty

**Test Steps:**
1. `Game.placePipe(1, 'A')` -> expect return `true`
   - check: map cell [1][1] contains a pipe
   - check: numOfSteps is one
2. `Game.undoStep()` -> expect return `true`
   - check: map cell [1][1] has no pipe
   - check: the restored pipe is the first element of the queue
   - check: numOfSteps increased by one
   - check: cellStack undo count is one and stack is now empty
3. `Game.undoStep()` -> expect return `false`
   - check: map cell contents are unchanged
   - check: queue order and size are unchanged
   - check: cellStack undo count is unchanged
   - check: numOfSteps is unchanged

### `02_place_and_undo_step-02`

**Branch / Loop Choices:**
- `alt`: no placement was recorded so the history is empty

**Test Steps:**
1. `Game.undoStep()` -> expect return `false`
   - check: map cell contents are unchanged
   - check: queue order and size are unchanged
   - check: cellStack undo count is unchanged
   - check: numOfSteps is unchanged

## 03_skip_pipe_and_queue_refill — Skip front pipes and verify queue refill and step count

- Actor: `Player`
- Participants: `Game`

### `03_skip_pipe_and_queue_refill-01`

**Branch / Loop Choices:**
- `loop` (iterations=0): for each additional pipe to skip

**Test Steps:**
1. `Game.skipPipe()`
   - check: the previous front pipe is removed from the queue
   - check: the queue size is at least maxGenLength
   - check: numOfSteps increased by one

### `03_skip_pipe_and_queue_refill-02`

**Branch / Loop Choices:**
- `loop` (iterations=1): for each additional pipe to skip

**Test Steps:**
1. `Game.skipPipe()`
   - check: the previous front pipe is removed from the queue
   - check: the queue size is at least maxGenLength
   - check: numOfSteps increased by one
2. `Game.skipPipe()`
   - check: the previous front pipe is removed from the queue
   - check: the queue size is at least maxGenLength
   - check: numOfSteps increased by one

## 04_pipe_queue_peek_and_consume — Peek and consume pipes from the front of the queue

- Actor: `TestClient`
- Participants: `PipeQueue`

### `04_pipe_queue_peek_and_consume-01`

**Branch / Loop Choices:**
- `alt`: the queue is non-empty

**Test Steps:**
1. `PipeQueue.peek()` -> expect return `the front pipe`
   - check: the returned pipe equals the first element of getPipeQueue()
   - check: queue size and order are unchanged
2. `PipeQueue.consume()`
   - check: the previous front pipe is removed
   - check: remaining pipes preserve their relative order
   - check: the queue size is at least maxGenLength
   - check: no new pipe is generated when the queue was already longer than maxGenLength

### `04_pipe_queue_peek_and_consume-02`

**Branch / Loop Choices:**
- `alt`: the queue is empty

**Test Steps:**
1. `PipeQueue.peek()` -> expect return `null`
   - check: getPipeQueue() remains empty

## 05_pipe_queue_undo_and_generate — Generate a new pipe and restore it to the front of the queue

- Actor: `TestClient`
- Participants: `PipeQueue`, `Pipe`

### `05_pipe_queue_undo_and_generate-01`

**Test Steps:**
1. `PipeQueue.generateNewPipe()` -> expect return `a non-null unfilled pipe`
   - check: the returned pipe is not null
   - check: the returned pipe isFilled() is false
   - check: the returned pipe shape is one of the supported PipeShape values
   - check: the queue contents and size are unchanged
2. `PipeQueue.undo(generatedPipe)`
   - check: generatedPipe is the first element of getPipeQueue()
   - check: the queue size increased by one
   - check: existing elements preserve their relative order
   - check: no automatic generation occurs when undoing
3. `PipeQueue.peek()` -> expect return `generatedPipe`
   - check: the returned pipe is the first element of getPipeQueue()

## 06_delay_bar_countdown_and_distance — Count down the delay bar and derive water fill distance

- Actor: `TestClient`
- Participants: `DelayBar`

### `06_delay_bar_countdown_and_distance-01`

**Branch / Loop Choices:**
- `alt`: currentValue was positive or zero before countdown so the resulting delay is still non-negative
- `loop` (iterations=0): for each additional round

**Test Steps:**
1. `DelayBar.countdown()`
2. `DelayBar.distance()` -> expect return `0`
   - check: currentValue decreased by one
   - check: initialValue is unchanged
   - check: the returned distance is zero

### `06_delay_bar_countdown_and_distance-02`

**Branch / Loop Choices:**
- `alt`: currentValue was negative before countdown so the delay has already passed zero
- `loop` (iterations=1): for each additional round

**Test Steps:**
1. `DelayBar.countdown()`
2. `DelayBar.distance()` -> expect return `a positive distance equal to the number of decrements below zero`
   - check: currentValue decreased by one
   - check: initialValue is unchanged
   - check: the returned distance is non-negative and increases by one for each negative decrement
3. `DelayBar.countdown()`
   - check: currentValue decreased by one
   - check: initialValue is unchanged

## 07_cell_stack_push_pop_and_undo_count — Push and pop placement history and query undo count

- Actor: `TestClient`
- Participants: `CellStack`

### `07_cell_stack_push_pop_and_undo_count-01`

**Branch / Loop Choices:**
- `loop` (iterations=0): for each remaining placement in history
- `alt`: the history stack is empty

**Test Steps:**
1. `CellStack.push(cell)`
   - check: getStack() size increased by one
   - check: cell is the last element of getStack()
   - check: count is unchanged
2. `CellStack.pop()` -> expect return `cell`
   - check: cell is removed from getStack()
   - check: count increased by one
3. `CellStack.getUndoCount()` -> expect return `the current count value`
   - check: the returned value equals getCount()
   - check: the returned value is non-negative
   - check: the stack state is unchanged
4. `CellStack.pop()` -> expect return `null`
   - check: getStack() remains empty
   - check: count is unchanged

### `07_cell_stack_push_pop_and_undo_count-02`

**Branch / Loop Choices:**
- `loop` (iterations=1): for each remaining placement in history
- `alt`: the history stack is still non-empty

**Test Steps:**
1. `CellStack.push(cell)`
   - check: getStack() size increased by one
   - check: cell is the last element of getStack()
   - check: count is unchanged
2. `CellStack.pop()` -> expect return `cell`
   - check: cell is removed from getStack()
   - check: count increased by one
3. `CellStack.getUndoCount()` -> expect return `the current count value`
   - check: the returned value equals getCount()
   - check: the returned value is non-negative
   - check: the stack state is unchanged
4. `CellStack.pop()` -> expect return `the most recently pushed cell`
   - check: the last element is removed from getStack()
   - check: count increased by one
5. `CellStack.pop()` -> expect return `the most recently pushed cell`
   - check: getStack() size decreased by one
   - check: count increased by one

## 08_fillable_cell_render_and_pipe_connections — Render fillable cells and inspect pipe connections per shape

- Actor: `TestClient`
- Participants: `FillableCell`, `Pipe`

### `08_fillable_cell_render_and_pipe_connections-01`

**Branch / Loop Choices:**
- `alt`: the fillable cell contains a filled pipe
- `loop` (iterations=0): for each supported pipe shape

**Test Steps:**
1. `FillableCell.toSingleChar()` -> expect return `the filled pipe character for its shape`
   - check: the returned character equals PipePatterns.Filled character for the pipe shape
   - check: the cell state is unchanged

### `08_fillable_cell_render_and_pipe_connections-02`

**Branch / Loop Choices:**
- `alt`: the fillable cell has no pipe
- `loop` (iterations=1): for each supported pipe shape

**Test Steps:**
1. `FillableCell.toSingleChar()` -> expect return `'.'`
   - check: the cell pipe is null
   - check: the returned character is the empty cell character
2. `Pipe.getConnections()` -> expect return `the directions in which the pipe opens`
   - check: the returned list contains no duplicate directions
   - check: the returned directions match the openings of the pipe shape
   - check: the pipe state is unchanged

### `08_fillable_cell_render_and_pipe_connections-03`

**Branch / Loop Choices:**
- `alt`: the fillable cell contains an unfilled pipe
- `loop` (iterations=0): for each supported pipe shape

**Test Steps:**
1. `FillableCell.toSingleChar()` -> expect return `the unfilled pipe character for its shape`
   - check: the returned character equals PipePatterns.Unfilled character for the pipe shape
   - check: the cell state is unchanged

## 09_map_try_place_and_undo — Place and clear a pipe on a map cell with boundary handling

- Actor: `TestClient`
- Participants: `Map`

### `09_map_try_place_and_undo-01`

**Branch / Loop Choices:**
- `alt`: the target is an empty fillable cell inside the playable area and pipe is non-null

**Test Steps:**
1. `Map.tryPlacePipe(1, 1, pipe)` -> expect return `true`
   - check: map cell [1][1] is a FillableCell whose pipe equals pipe
2. `Map.undo(coord(1, 1))`
   - check: map cell [1][1] has pipe null
   - check: no other board cell is changed

### `09_map_try_place_and_undo-02`

**Branch / Loop Choices:**
- `alt`: the target row or column is outside the playable area, the target is a wall or termination cell, the target cell already contains a pipe, or pipe is null

**Test Steps:**
1. `Map.tryPlacePipe(1, 1, pipe)` -> expect return `false`
   - check: the grid is unchanged

## 10_map_fill_tiles_and_check_path — Expand water through connected pipes and check source-to-sink path

- Actor: `TestClient`
- Participants: `Map`

### `10_map_fill_tiles_and_check_path-01`

**Branch / Loop Choices:**
- `loop` (iterations=1): for each additional water-flow round with increasing fill distance
- `alt`: a connected path from the source stepping out in its pointing direction through pipes to the sink exists

**Test Steps:**
1. `Map.fillTiles(1)`
   - check: sourceCell isFilled() is true
   - check: every pipe reachable through mutually connected openings within distance one is filled and recorded in filledTiles
   - check: pipes beyond distance one remain unfilled
   - check: prevFilledDistance equals one
   - check: prevFilledTiles equals the number of filled pipe coordinates before this expansion
2. `Map.fillTiles(distance)`
   - check: newly reachable pipes within distance are marked filled and recorded in filledTiles
   - check: sinkCell is filled when reachable
   - check: prevFilledDistance equals distance
   - check: pipes beyond distance remain unchanged
3. `Map.checkPath()` -> expect return `true`
   - check: map state including pipe filled states is unchanged

### `10_map_fill_tiles_and_check_path-02`

**Branch / Loop Choices:**
- `loop` (iterations=0): for each additional water-flow round with increasing fill distance
- `alt`: no connected path from the source to the sink exists

**Test Steps:**
1. `Map.fillTiles(1)`
   - check: sourceCell isFilled() is true
   - check: every pipe reachable through mutually connected openings within distance one is filled and recorded in filledTiles
   - check: pipes beyond distance one remain unfilled
   - check: prevFilledDistance equals one
   - check: prevFilledTiles equals the number of filled pipe coordinates before this expansion
2. `Map.checkPath()` -> expect return `false`
   - check: map state including pipe filled states is unchanged

## 11_map_has_lost — Detect loss when active water flow fills no new pipes

- Actor: `TestClient`
- Participants: `Map`

### `11_map_has_lost-01`

**Branch / Loop Choices:**
- `alt`: water flow has started advancing and the latest fillTiles call added no new pipe

**Test Steps:**
1. `Map.fillTiles(1)`
2. `Map.hasLost()` -> expect return `true`
   - check: map state is unchanged

### `11_map_has_lost-02`

**Branch / Loop Choices:**
- `alt`: water flow has not yet started or the latest fillTiles call filled at least one new pipe

**Test Steps:**
1. `Map.fillTiles(1)`
2. `Map.hasLost()` -> expect return `false`
   - check: map state is unchanged

## 12_game_update_state_and_win_check — Advance game rounds and check whether the source reaches the sink

- Actor: `Player`
- Participants: `Game`, `DelayBar`

### `12_game_update_state_and_win_check-01`

**Branch / Loop Choices:**
- `loop` (iterations=0): for each game round
- `alt`: a connected path from the source stepping out in its pointing direction through pipes to the sink exists

**Test Steps:**
1. `DelayBar.distance()` -> expect return `a non-negative water fill distance`
   - check: initialValue is unchanged
   - check: the returned distance matches the delay bar state
2. `Game.hasWon()` -> expect return `true`
   - check: game state is unchanged

### `12_game_update_state_and_win_check-02`

**Branch / Loop Choices:**
- `loop` (iterations=0): for each game round
- `alt`: no connected path from the source to the sink exists

**Test Steps:**
1. `DelayBar.distance()` -> expect return `a non-negative water fill distance`
   - check: initialValue is unchanged
   - check: the returned distance matches the delay bar state
2. `Game.hasWon()` -> expect return `false`
   - check: game state is unchanged

### `12_game_update_state_and_win_check-03`

**Branch / Loop Choices:**
- `loop` (iterations=1): for each game round
- `alt`: a connected path from the source stepping out in its pointing direction through pipes to the sink exists

**Test Steps:**
1. `Game.updateState()`
   - check: delayBar currentValue decreased by one
   - check: when the resulting fill distance is positive the map fills reachable pipes up to that distance
   - check: when the resulting fill distance is not positive no water expansion occurs
2. `DelayBar.distance()` -> expect return `a non-negative water fill distance`
   - check: initialValue is unchanged
   - check: the returned distance matches the delay bar state
3. `Game.hasWon()` -> expect return `true`
   - check: game state is unchanged

## 13_game_has_lost_after_delay — Detect loss after delay ends when water fills no new pipes

- Actor: `Player`
- Participants: `Game`

### `13_game_has_lost_after_delay-01`

**Branch / Loop Choices:**
- `loop` (iterations=1): for each game round until the delay passes zero and water flow advances
- `alt`: water flow has started and the latest water-flow update filled no new pipes

**Test Steps:**
1. `Game.updateState()`
   - check: delayBar currentValue decreased by one
2. `Game.hasLost()` -> expect return `true`
   - check: game state is unchanged

### `13_game_has_lost_after_delay-02`

**Branch / Loop Choices:**
- `loop` (iterations=0): for each game round until the delay passes zero and water flow advances
- `alt`: the delay has not ended or the latest water-flow update filled at least one new pipe

**Test Steps:**
1. `Game.hasLost()` -> expect return `false`
   - check: game state is unchanged

