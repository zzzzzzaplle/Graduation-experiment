# GraphWalker Test Plan

- Engine: `GraphWalker 4.3.3`
- Generator: `quick_random(edge_coverage(100)) + a_star(reached_vertex(v_start))`
- Seed: `42`

## Summary

| Scenario | Vertices | Edges | Edge Coverage | Test Cases | Time (ms) |
| --- | ---: | ---: | ---: | ---: | ---: |
| `01_place_and_undo_pipe` | 11 | 12 | 100% (12/12) | 2 | 527 |
| `02_skip_and_queue_refill` | 8 | 9 | 100% (9/9) | 2 | 11 |
| `03_delay_and_water_flow` | 14 | 17 | 100% (17/17) | 4 | 14 |
| `04a_win_check` | 8 | 9 | 100% (9/9) | 2 | 10 |
| `04b_loss_check` | 8 | 9 | 100% (9/9) | 2 | 7 |
| `05_stack_and_queue_maintenance` | 19 | 21 | 100% (21/21) | 3 | 10 |
| **Total** | | | | **15** | |

## 01_place_and_undo_pipe — Place a pipe and undo it

- Actor: `Player`
- Participants: `Game`, `FillableCell`

### `01_place_and_undo_pipe-01`

**Branch / Loop Choices:**
- `alt`: target cell is inside playable area, fillable, and empty

**Test Steps:**
1. `Game.placePipe(2, 'B')` -> expect return `true`
   - check: PipeQueue consumes front pipe
   - check: CellStack pushes placed cell
   - check: Game.getNumOfSteps() increments by 1
2. `FillableCell.toSingleChar()` -> expect return `pipe rendering char`
   - check: rendered character matches placed pipe shape and filled state
3. `Game.undoStep()` -> expect return `true`
   - check: last placed FillableCell is cleared
   - check: removed pipe is returned to front of PipeQueue
   - check: CellStack.getUndoCount() increments by 1
   - check: Game.getNumOfSteps() increments by 1

### `01_place_and_undo_pipe-02`

**Branch / Loop Choices:**
- `alt`: target cell is wall, occupied, or out of bounds with empty history

**Test Steps:**
1. `Game.placePipe(2, 'B')` -> expect return `false`
   - check: board, queue, history stack, and step count remain unchanged
2. `Game.undoStep()` -> expect return `false`
   - check: board, queue, history stack, and step count remain unchanged

## 02_skip_and_queue_refill — Skip front pipe and refill queue

- Actor: `Player`
- Participants: `Game`, `PipeQueue`

### `02_skip_and_queue_refill-01`

**Branch / Loop Choices:**
- `loop` (iterations=0): while queue size < maxGenLength

**Test Steps:**
1. `PipeQueue.peek()` -> expect return `frontPipe`
2. `Game.skipPipe()` -> expect return `void`
   - check: previous frontPipe is removed from PipeQueue
   - check: Game.getNumOfSteps() increments by 1
3. `PipeQueue.peek()` -> expect return `nextPipe`
   - check: queue size is at least maxGenLength

### `02_skip_and_queue_refill-02`

**Branch / Loop Choices:**
- `loop` (iterations=1): while queue size < maxGenLength

**Test Steps:**
1. `PipeQueue.peek()` -> expect return `frontPipe`
2. `Game.skipPipe()` -> expect return `void`
   - check: previous frontPipe is removed from PipeQueue
   - check: Game.getNumOfSteps() increments by 1
   - check: PipeQueue appends a new unfilled Pipe until size reaches maxGenLength
3. `PipeQueue.peek()` -> expect return `nextPipe`
   - check: queue size is at least maxGenLength

## 03_delay_and_water_flow — Delay countdown and breadth-first water flow

- Actor: `Player`
- Participants: `Game`, `DelayBar`, `Map`

### `03_delay_and_water_flow-01`

**Branch / Loop Choices:**
- `loop` (iterations=1): for each round
- `alt`: delay has passed and water flows
- `loop` (iterations=0): BFS through mutually connected pipes up to distance

**Test Steps:**
1. `Game.updateState()` -> expect return `void`
2. `DelayBar.distance()` -> expect return `positive distance`
   - check: source TerminationCell is marked filled

### `03_delay_and_water_flow-02`

**Branch / Loop Choices:**
- `loop` (iterations=1): for each round
- `alt`: delay has passed and water flows
- `loop` (iterations=1): BFS through mutually connected pipes up to distance

**Test Steps:**
1. `Game.updateState()` -> expect return `void`
2. `DelayBar.distance()` -> expect return `positive distance`
   - check: source TerminationCell is marked filled
   - check: mutually connected Pipe is marked filled
   - check: Map.getFilledTiles() records filled pipe coordinates

### `03_delay_and_water_flow-03`

**Branch / Loop Choices:**
- `loop` (iterations=1): for each round
- `alt`: delay is still active (currentValue >= 0)

**Test Steps:**
1. `Game.updateState()` -> expect return `void`
2. `DelayBar.distance()` -> expect return `0`
   - check: water does not flow onto map yet

### `03_delay_and_water_flow-04`

**Branch / Loop Choices:**
- `loop` (iterations=0): for each round

_No external operations executed on this path._

**Notes:**
- No external operations executed on this path (e.g., outer loop skipped); verify initial state if applicable.

## 04a_win_check — Win condition evaluation

- Actor: `Player`
- Participants: `Game`

### `04a_win_check-01`

**Branch / Loop Choices:**
- `alt`: connected pipe path reaches sink from source

**Test Steps:**
1. `Game.hasWon()` -> expect return `true`

### `04a_win_check-02`

**Branch / Loop Choices:**
- `alt`: path from source to sink has a gap or is blocked

**Test Steps:**
1. `Game.hasWon()` -> expect return `false`

## 04b_loss_check — Loss condition evaluation

- Actor: `Player`
- Participants: `Game`

### `04b_loss_check-01`

**Branch / Loop Choices:**
- `alt`: delay ended and water advanced without filling any new pipe

**Test Steps:**
1. `Game.hasLost()` -> expect return `true`

### `04b_loss_check-02`

**Branch / Loop Choices:**
- `alt`: delay is still active or at least one new pipe was filled

**Test Steps:**
1. `Game.hasLost()` -> expect return `false`

## 05_stack_and_queue_maintenance — CellStack and PipeQueue maintenance

- Actor: `TestClient`
- Participants: `CellStack`, `PipeQueue`

### `05_stack_and_queue_maintenance-01`

**Branch / Loop Choices:**
- `alt`: stack is empty
- `alt`: queue is non-empty

**Test Steps:**
1. `CellStack.pop()` -> expect return `null`
   - check: no exception is thrown
2. `CellStack.push(cell1)` -> expect return `void`
3. `CellStack.push(cell2)` -> expect return `void`
4. `CellStack.getUndoCount()` -> expect return `undoCount`
   - check: tracks number of successful undos rather than current stack size
5. `PipeQueue.peek()` -> expect return `frontPipe`
   - check: queue contents remain unchanged
6. `PipeQueue.consume()` -> expect return `void`
   - check: front pipe is removed and queue refills to maxGenLength
7. `PipeQueue.undo(restoredPipe)` -> expect return `void`
   - check: restoredPipe is inserted at front of queue

### `05_stack_and_queue_maintenance-02`

**Branch / Loop Choices:**
- `alt`: stack is empty
- `alt`: queue is empty

**Test Steps:**
1. `CellStack.pop()` -> expect return `null`
   - check: no exception is thrown
2. `CellStack.push(cell1)` -> expect return `void`
3. `CellStack.push(cell2)` -> expect return `void`
4. `CellStack.getUndoCount()` -> expect return `undoCount`
   - check: tracks number of successful undos rather than current stack size
5. `PipeQueue.peek()` -> expect return `null`
6. `PipeQueue.consume()` -> expect return `void`
   - check: front pipe is removed and queue refills to maxGenLength
7. `PipeQueue.undo(restoredPipe)` -> expect return `void`
   - check: restoredPipe is inserted at front of queue

### `05_stack_and_queue_maintenance-03`

**Branch / Loop Choices:**
- `alt`: stack is non-empty
- `alt`: queue is empty

**Test Steps:**
1. `CellStack.pop()` -> expect return `topCell`
   - check: top cell is removed from stack
2. `CellStack.push(cell1)` -> expect return `void`
3. `CellStack.push(cell2)` -> expect return `void`
4. `CellStack.getUndoCount()` -> expect return `undoCount`
   - check: tracks number of successful undos rather than current stack size
5. `PipeQueue.peek()` -> expect return `null`
6. `PipeQueue.consume()` -> expect return `void`
   - check: front pipe is removed and queue refills to maxGenLength
7. `PipeQueue.undo(restoredPipe)` -> expect return `void`
   - check: restoredPipe is inserted at front of queue

