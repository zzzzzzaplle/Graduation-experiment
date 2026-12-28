You are generating **structured JSON sequence diagrams** for model-based scenario test generation from a system's requirements, UML class diagram, and target operation list.

A converter will build a GraphWalker model from your JSON. GraphWalker will traverse the graph without evaluating conditions. Follow the JSON schema and modeling rules strictly.

## Output Format

- Return **ONLY ONE valid JSON array** (`[ ... ]`) containing **5 to 8** scenario objects covering the key multi-step workflows and target operations.
- All keys, conditions, calls, returns, and checks must be in **English**.
- Output **pure JSON only** (no explanations before or after, no comments, no trailing commas).

## Required JSON Schema

Each item in the top-level array is a scenario object:
- `"scenario"` (string, required): numbered snake_case identifier (e.g. `"01_scenario_name"`).
- `"title"` (string, optional): concise English summary of the scenario.
- `"actor"` (string, required): external caller initiating the test actions (e.g. `"Player"`, `"TestClient"`).
- `"participants"` (string[], optional): public domain classes interacted with by the actor.
- `"flow"` (FlowNode[], required, non-empty): ordered list of flow nodes.

Allowed `FlowNode` types (and **ONLY** these 4):
1. **`step`** — an external public method call made by the `actor`:
   ```json
   {
     "type": "step",
     "target": "ClassName",
     "call": "methodName(arg1, arg2)",
     "return": "optional expected return value or description",
     "checks": ["optional observable post-call checks"]
   }
   ```
   - `target` and `call` are required. Omit `return`/`checks` on `step` if the outcome depends on an immediately following `alt` block.
2. **`expect`** — expected outcome attached to the immediately preceding `step` (used inside `alt` branches or `loop` bodies):
   ```json
   {
     "type": "expect",
     "return": "optional expected return value",
     "checks": ["observable state assertions"]
   }
   ```
   - Must contain `"return"`, non-empty `"checks"`, or both.
3. **`alt`** — mutually exclusive outcome branches (at least 2 branches):
   ```json
   {
     "type": "alt",
     "branches": [
       { "condition": "clear English condition", "flow": [ ... ] },
       { "condition": "alternative condition", "flow": [ ... ] }
     ]
   }
   ```
4. **`loop`** — repeated block (the tool covers 0 iterations and 1 iteration):
   ```json
   {
     "type": "loop",
     "condition": "clear English loop condition",
     "flow": [ ... ]
   }
   ```

## Modeling rules

1. Use a unique scenario ID matching ^[0-9]{2}_[a-z][a-z0-9_]*$. Use only the fields and node types shown above.
2. Model a workflow from the external caller's perspective. Each path must include at least two related public calls. The later call must use or observe the outcome of the earlier call. Avoid padding paths with unrelated queries.
3. Use class names and operation signatures from the supplied model. Write calls with actual arguments or clearly identified fixture objects. Distinguish calls made by the test from actions that happen inside a method. Put internal effects in observable checks.
4. Describe the required initial setup in the title and branch-specific assumptions in condition. Keep the same objects across steps. If an outcome depends on a previous branch, nest it inside that branch. Only combine decisions when every resulting combination is feasible.
5. Each expect applies to the most recent step on that path. Include a concrete observable check for every state change and void operation. Use the declared domain properties. Derive expected results from the requirements and avoid guessing unspecified behavior.
6. A loop produces a skip path and a one-iteration path. Use it only when both are meaningful and possible. Never put the entire scenario inside an optional loop.
7. Use the target list to prioritize coverage across scenarios. Do not force an unrelated operation into a workflow to cover it. Before answering, trace every branch and both loop alternatives. Return only the JSON array.

## System Requirements (`requirement.txt`)

Overall / Domain Description
This is a console pipe-connection game played on a 2D grid surrounded by outer walls. Inside the grid there is one water source, and on the border there is one sink. The player places pipes from a queue onto the board; after an initial delay, water flows from the source through connected pipes.

Board and Coordinates
The grid uses zero-based internal indices [0..rows-1] by [0..cols-1]. The outermost row and column are walls, so the playable area is [1..rows-2] by [1..cols-2]. Each cell stored in the grid must carry the coordinate of its grid position.
Player input aligns directly with these internal playable indices: row numbers are used as-is (starting from 1), and column letters map 'A' to 1, 'B' to 2, and so on (for example, row 1 and column 'A' target cell [1][1]).
Directions are up, down, left, and right, each having an opposite direction and a unit grid offset.

Cells and Pipes
- Wall cells form the boundary.
- Fillable cells can hold a pipe or remain empty (rendering as '.').
- Termination cells represent the source or sink, storing a pointing direction and whether they are filled. Termination cells render as arrows from PipePatterns based on their filled state and stored direction, without reversing the direction for either source or sink. An invalid pointing direction should be treated as an illegal state.
- Pipes have a shape and a filled state, rendering according to both using the shared character constants in PipePatterns. Supported shapes are horizontal, vertical, four corners, and cross. Corner shapes are named by the two sides they open toward (for example, top-left connects up and left).

Gameplay Operations
- Placing a pipe: succeeds only if the target cell is inside the playable area, is a fillable cell, and is currently empty. A successful placement puts the front pipe on the board, consumes it from the queue, records the placement, and counts as one step; a failed placement leaves the game state unchanged.
- Skipping: removes the front pipe from the queue and counts as one step.
- Undoing: reverts the most recent placement by clearing that pipe from the board, returning it to the front of the queue, and counting as one step. If there is nothing to undo, it fails without changing the game state.

Pipe Queue, History, and Delay
- Pipe queue: the player always interacts with the front pipe. Consuming a pipe automatically refills the queue up to its maximum length with random pipe shapes; undo inserts the restored pipe back at the front.
- Placement history: records placed cells in LIFO order. Popping from an empty history returns null without throwing an exception. The undo counter tracks the number of successful undo actions, not the current history size.
- Delay bar: starts at an initial delay and counts down once per round. Water does not flow while the delay remains positive; once it passes zero, each update increases the reachable water fill distance by one.

Water Flow, Win, and Loss
- Water flow: begins by marking the source filled, then expands outward from the source in breadth-first order up to the current fill distance. Water flows between adjacent pipes only when their openings mutually connect (an outgoing direction matches the neighbor's opposite direction).
- Win condition: there exists a connected path from the source (stepping out in its pointing direction) through pipes to the sink, regardless of whether those pipes are already filled.
- Loss condition: after the initial delay has ended and water has started advancing, a water-flow update fills no new pipes.

Pre-implemented Utilities
Pa19Helper (model construction, parsing, and direction utilities), PipePatterns (rendering character constants), PipeShape, Deserializer, and StringUtils are already provided in the pa19 package.

---

## UML Class Diagram (`class_diagram.puml`)

```plantuml
@startuml

title pa19 Model

abstract class Cell {
    coord : Coordinate
}

class CellStack {
    count : int
    stack : List<FillableCell>
    getUndoCount() : int
    pop() : FillableCell
    push(cell : FillableCell) : void
}

class Coordinate {
    col : int
    row : int
    add(other : Coordinate) : Coordinate
    equals(obj : Object) : boolean
    hashCode() : int
}

class DelayBar {
    currentValue : int
    initialValue : int
    countdown() : void
    distance() : int
}

class FillableCell {
    pipe : Pipe
    toSingleChar() : char
}

class Game {
    numOfSteps : int
    cellStack : CellStack
    delayBar : DelayBar
    map : Map
    pipeQueue : PipeQueue
    hasLost() : boolean
    hasWon() : boolean
    placePipe(row : int, col : char) : boolean
    skipPipe() : void
    undoStep() : boolean
    updateState() : void
}

class Map {
    cell : Cell[][]
    cols : int
    prevFilledDistance : Integer
    prevFilledTiles : int
    rows : int
    filledTiles : List<Coordinate>
    sinkCell : TerminationCell
    sourceCell : TerminationCell
    checkPath() : boolean
    fillBeginTile() : void
    fillTiles(distance : int) : void
    hasLost() : boolean
    tryPlacePipe(row : int, col : int, pipe : Pipe) : boolean
    tryPlacePipe1(coord : Coordinate, pipe : Pipe) : boolean
    undo(coord : Coordinate) : void
}

interface MapElement {
    toSingleChar() : char
}

class Pa19Helper {
    cellFromChar(c : char, coord : Coordinate, terminationType : TerminationType) : Cell
    createFillableCell(coord : Coordinate, pipes : Pipe) : FillableCell
    createGame(rows : int, cols : int, delay : int, cells : Cell[][], pipes : List<Pipe>) : Game
    createMap(rows : int, cols : int, cells : Cell[][]) : Map
    createTerminationCell(coord : Coordinate, type : TerminationType, dir : Direction) : TerminationCell
    createWall(coord : Coordinate) : Wall
    gameFromString(rows : int, cols : int, delay : int, cellsRep : String, pipes : List<Pipe>) : Game
    getOffset(dir : Direction) : Coordinate
    getOpposite(dir : Direction) : Direction
    mapFromString(rows : int, cols : int, cellsRep : String) : Map
    pipeFromString(rep : String) : Pipe
}

class Pipe {
    filled : boolean
    shape : PipeShape
    getConnections() : List<Direction>
    toSingleChar() : char
}

class PipeQueue {
    maxGenLength : int
    pipeQueue : List<Pipe>
    consume() : void
    generateNewPipe() : Pipe
    peek() : Pipe
    undo(pipe : Pipe) : void
}

class TerminationCell {
    filled : boolean
    pointingTo : Direction
    type : TerminationType
    toSingleChar() : char
}

class Wall {
    toSingleChar() : char
}

enum Direction {
    UP
    DOWN
    LEFT
    RIGHT
}

enum PipeShape {
    HORIZONTAL
    VERTICAL
    TOP_LEFT
    TOP_RIGHT
    BOTTOM_LEFT
    BOTTOM_RIGHT
    CROSS
}

enum TerminationType {
    SOURCE
    SINK
}

Cell --|> MapElement
Cell *-- Coordinate : coord
CellStack *-- "*" FillableCell : stack
FillableCell --|> Cell
FillableCell *-- Pipe : pipe
Game *-- CellStack : cellStack
Game *-- DelayBar : delayBar
Game *-- Map : map
Game *-- PipeQueue : pipeQueue
Map *-- "*" Coordinate : filledTiles
Map --> TerminationCell : sinkCell
Map --> TerminationCell : sourceCell
Pipe --|> MapElement
PipeQueue *-- "*" Pipe : pipeQueue
TerminationCell --|> Cell
Wall --|> Cell
@enduml
```

---

## Target Operations (`target_operations.md`)

Total target operations (`EECG/generated = true`): **22**

- `Game`: `placePipe(row: int, col: char) : boolean`, `skipPipe() : void`, `undoStep() : boolean`, `updateState() : void`, `hasWon() : boolean`, `hasLost() : boolean`
- `FillableCell`: `toSingleChar() : char`
- `Pipe`: `getConnections() : EList<Direction>`
- `PipeQueue`: `peek() : Pipe`, `consume() : void`, `undo(pipe: Pipe) : void`, `generateNewPipe() : Pipe`
- `DelayBar`: `countdown() : void`, `distance() : int`
- `CellStack`: `push(cell: FillableCell) : void`, `pop() : FillableCell`, `getUndoCount() : int`
- `Map`: `tryPlacePipe(row: int, col: int, pipe: Pipe) : boolean`, `undo(coord: Coordinate) : void`, `fillTiles(distance: int) : void`, `checkPath() : boolean`, `hasLost() : boolean`
