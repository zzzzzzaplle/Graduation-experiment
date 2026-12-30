Generate GraphWalker JSON models directly from the requirements, UML and target operations below. You are responsible for every vertex, edge and endpoint. No converter will construct or repair the graph.

## Output

Return ONE valid JSON object with exactly one top-level key "models" containing 5 to 8 independent scenario models. Use English. Output raw JSON only, with no Markdown, comments, ellipses, or prose. Do not output sequence diagrams or a "flow" field.

## Graph format

Each model has these fields:
- "name": unique scenario identifier matching ^[0-9]{2}_[a-z][a-z0-9_]*$.
- "id": "m_" followed by that name.
- "startElementId": the ID of the start vertex.
- "vertices": array of objects with string fields "id" and "name".
- "edges": array of objects with string fields "id", "name", "sourceVertexId", "targetVertexId" and "description".
Use only these fields. Use unique IDs across the document by prefixing local IDs with the scenario number, e.g. v01_start, v01_1, v01_end, e01_1, e01_reset. Set vertex names to their local labels, e.g. v_start, v_1, v_end. Edge names use letters, digits and underscores. Keep prose and arguments in description.

Example of ONE edge only, using an unrelated domain:
{"id":"e01_1","name":"e_step_1_Cart_add","sourceVertexId":"v01_start","targetVertexId":"v01_1","description":"TestClient calls cart.add(itemA). Returns true. Check that cart contains itemA."}

## Construction rules

- One model represents one workflow. Put the actor, initial fixture and setup in the description of the first call. Use a common first call for all paths in that model.
- Use e_step_N_Class_method for one external call. Record receiver, concrete arguments or fixture names, expected return if known and observable checks in description. Use supplied UML signatures. Internal effects belong in checks. Keep object identities consistent.
- For alternative outcomes, use outgoing e_branch_N edges from the same vertex. Describe mutually exclusive conditions and the corresponding observable results of the preceding call. Graph traversal does not evaluate conditions. Do not add executable guards. Keep dependent choices on the appropriate branch. Merge only when the common continuation is feasible from every incoming path.
- For optional repetition, draw one e_loop_skip_N edge to the exit and one e_loop_enter_N edge to a body that reaches the same exit after exactly one iteration. Describe the condition and iteration count. Use this only if both cases are possible. Never wrap the entire workflow in a loop. Use e_expect_N for a separate check of the most recent call and e_join_N for a structural merge if needed. Give each numbered edge a distinct N within its model.
- Converge at a final workflow vertex. Add one edge named e_complete from there to v_end, then one named e_reset from v_end to v_start. Use their actual prefixed IDs as endpoints. These are structural edges, not game operations. Removing e_reset must leave an acyclic graph with every vertex reachable from the start and able to reach the end.
- Each start-to-end path must contain at least two related external public calls. A later call must use or observe an earlier outcome. Include a concrete observable check for every state change and void call. Follow the stated requirements and domain properties. Avoid inventing behavior and padding paths with unrelated calls.
- Prioritize the supplied target operations across workflows. Before responding, silently trace each branch and loop alternative, verify all IDs and local endpoint references, and check that every path is feasible under its stated setup. Return the complete JSON object only.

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
