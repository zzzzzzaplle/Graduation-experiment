You are generating **structured JSON sequence diagrams** for model-based scenario test generation from a system's requirements, UML class diagram, and target operation list.

A deterministic GraphWalker tool will parse your JSON output directly to produce a test plan. Follow the JSON schema and modeling rules strictly.

## Output Format

- Return **ONLY ONE valid JSON array** (`[ ... ]`) containing **6 to 8** scenario objects covering the key multi-step workflows, rules, and target operations.
- All keys, conditions, calls, returns, and checks must be in **English**.
- Output **pure JSON only** (no explanations before or after, no comments, no trailing commas).

## Required JSON Schema

Each item in the top-level array is a scenario object:
- `"scenario"` (string, required): numbered snake_case identifier (e.g. `"01_knight_move_and_block"`).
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
   - `target` and `call` are required. Omit `return`/`checks` on `step` when the outcome depends on an immediately following `alt` block.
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

## Strict Modeling Rules

1. **External public calls only (no internal calls)**:
   - Every `step` must use a real class name and public method signature from the UML class diagram that a JUnit test can invoke directly.
   - Do **NOT** list internal helper calls triggered behind the scenes inside the SUT; instead verify their observable state effects in `checks`.
2. **Nest causally dependent follow-up steps inside the branch that enables them**:
   - If a later step's outcome depends on an earlier `alt` branch, place the follow-up `step` and its expected outcome **inside each branch** of the earlier `alt` instead of chaining a second top-level `alt`.
   - Never chain two top-level `alt` blocks whose combinations could be logically contradictory.
3. **Split independent decision checks into separate scenario objects**:
   - Do not chain unrelated independent queries as back-to-back top-level `alt` blocks in the same scenario. Put each independent decision flow in its own scenario object.
4. **Use `alt` / `loop` to cover both positive and negative/boundary outcomes**:
   - Avoid writing mostly linear single-path scenarios. Whenever a scenario tests a movement rule, protection rule, win/deadlock condition, or input retry, use `alt` to explicitly cover both the satisfied/legal branch and the unsatisfied/illegal branch, or `loop` for retry/multi-turn flows.
5. **Write purely observable `checks` (never assert internal method invocations)**:
   - Every item in `checks` must be verifiable via public getters, return values, collection contents, or rendered output (e.g. `"game.getPiece(dest) equals movedPiece"`, `"player.getScore() increased by Manhattan distance"`).
   - Do **NOT** write `"MethodX was called"` or `"MethodX was not called"`.
6. **Cover `target_operations.md` broadly with consistent board coordinates**:
   - Across your 6 to 8 scenarios, cover the key workflows and target operations in `target_operations.md` (including Knight & Archer movement/blocking/capture rules, global rules & protection phase, turn execution & scoring, win conditions & deadlock, and ConsolePlayer/RandomPlayer move selection).
   - Make sure any concrete board coordinates strictly obey the 0-based grid rules and odd board size in `requirement.txt`.
7. **No extra fields**:
   - Do not use any other node types (`opt`, `par`, `note`, `internal`) or scripting fields (`state`, `guard`, `effect`).

## Format Example (from a different domain, for schema reference only)

```json
{
  "scenario": "01_place_and_undo_pipe",
  "title": "Place a pipe and undo it",
  "actor": "Player",
  "participants": ["Game", "FillableCell"],
  "flow": [
    {
      "type": "step",
      "target": "Game",
      "call": "placePipe(2, 'B')"
    },
    {
      "type": "alt",
      "branches": [
        {
          "condition": "target cell is inside playable area, fillable, and empty",
          "flow": [
            {
              "type": "expect",
              "return": "true",
              "checks": [
                "FillableCell.getPipe() holds the placed pipe",
                "Game.getNumOfSteps() increments by 1"
              ]
            },
            {
              "type": "step",
              "target": "Game",
              "call": "undoStep()",
              "return": "true",
              "checks": [
                "FillableCell.getPipe() is null",
                "CellStack.getUndoCount() increments by 1"
              ]
            }
          ]
        },
        {
          "condition": "target cell is wall, occupied, or out of bounds with empty history",
          "flow": [
            {
              "type": "expect",
              "return": "false",
              "checks": [
                "Game.getNumOfSteps() is unchanged"
              ]
            },
            {
              "type": "step",
              "target": "Game",
              "call": "undoStep()",
              "return": "false",
              "checks": [
                "Game.getNumOfSteps() is unchanged"
              ]
            }
          ]
        }
      ]
    }
  ]
}
```

---

## System Requirements (`requirement.txt`)

Overview
JesonMor is a two-player, turn-based board game played on an odd-sized square grid (for example, 9x9) with a central square at (size / 2, size / 2). Each player controls Knights and Archers, earning points equal to the Manhattan distance of each move. A configurable protection phase prohibits captures during the opening moves.

Board and Coordinates
The board uses zero-based coordinates (x, y) starting from the bottom-left corner, where x is the column ('a' = 0, 'b' = 1, ...) and y is the row ('1' = 0, '2' = 1, ...), stored in a 2D array indexed as board[x][y].
A game starts from a Configuration providing the odd board size, two players, initial piece placements, central square, and protection length (numMovesProtection).
When displayed, empty squares render as '.', except an empty central square which renders as 'x', and pieces render with their player's color and label ('K' for Knight, 'A' for Archer).

Piece Movement and Legality
A move is legal only if the source square contains a piece, source and destination differ, both lie within the board, the destination does not hold a friendly piece, the move does not capture a piece during the protection phase, and the move obeys the moving piece's rules:
- Knight ('K'): moves in an L-shape (two squares along one axis and one along the other), and is blocked if any piece occupies the orthogonally adjacent square along the two-square axis (like the Horse in Chinese chess).
- Archer ('A'): moves any distance orthogonally. A non-capturing move requires a completely clear path between source and destination. A capturing move requires exactly one piece (of either player) between source and destination as a screen (like the Cannon in Chinese chess).
Each piece's available moves are validated internally against all global rules and only its own piece-specific rules; a player's available moves are aggregated from all pieces belonging to that player without additional filtering.

Turn Flow, Scoring, and Win Conditions
Players alternate turns starting with the first player. On each turn:
1. Obtain the current player's available legal moves. If none exist (deadlock), the game ends immediately—even during the protection phase—and the player with the higher score wins (if tied, the current player wins).
2. Prompt the current player to choose a move, execute it on the board (moving the piece from source to destination and clearing the source square), increment the total move count, update the player's score by adding the Manhattan distance between source and destination, and refresh the display.
3. Evaluate post-move win conditions:
   - Protection is active strictly while numMoves < numMovesProtection (from Configuration). During protection, captures are disallowed and post-move win conditions cannot trigger.
   - Once numMoves >= numMovesProtection, a player wins if either (a) a Knight moves off the central square (source is central square, destination is not), or (b) the opponent has no pieces remaining on the board.

Players
- ConsolePlayer reads moves from standard input in "source->destination" format (for example, "a1->b2", mapping column letters 'a', 'b', ... to 0, 1, ... and 1-based row numbers '1', '2', ... to 0, 1, ...). If an input is malformed, out of bounds, or not among the available legal moves, it prints an error message and prompts again until a valid move is given.
- RandomPlayer selects a move randomly from the available legal moves.

Pre-implemented Utilities
InvalidConfigurationError (thrown for invalid configuration parameters) and MoveRecord are already provided in the edu.pa20 package.

---

## UML Class Diagram (`class_diagram.puml`)

```plantuml
@startuml

title pa20 Model

class Archer {
    getAvailableMoves(game : Game, source : Place) : List<Move>
    getLabel() : char
}

class ArcherMoveRule {
    getDescription() : String
    validate(game : Game, move : Move) : boolean
}

class Configuration {
    initialBoard : Piece[][]
    numMovesProtection : int
    size : int
    centralPlace : Place
    players : List<Player>
    InitConfiguration(size : int, players : List<Player>, numMovesProtection : int) : void
    addInitialPiece(piece : Piece, place : Place) : void
    addInitialPiece(piece : Piece, x : int, y : int) : void
    clone() : Configuration
}

class ConsolePlayer {
    nextMove(game : Game, availableMoves : List<Move>) : Move
}

class FirstNMovesProtectionRule {
    numProtectedMoves : int
    getDescription() : String
    validate(game : Game, move : Move) : boolean
}

abstract class Game {
    board : Piece[][]
    numMoves : int
    configuration : Configuration
    currentPlayer : Player
    clone() : Game
    getAvailableMoves(player : Player) : List<Move>
    getCentralPlace() : Place
    getPiece(place : Place) : Piece
    getPiece(x : int, y : int) : Piece
    getPlayer() : List<Player>
    getWinner(lastPlayer : Player, lastPiece : Piece, lastMove : Move) : Player
    movePiece(move : Move) : void
    refreshOutput() : void
    start() : Player
    updateScore(player : Player, piece : Piece, move : Move) : void
}

class JesonMor {
    getAvailableMoves(player : Player) : List<Move>
    getWinner(lastPlayer : Player, lastPiece : Piece, lastMove : Move) : Player
    movePiece(move : Move) : void
    start() : Player
    updateScore(player : Player, piece : Piece, move : Move) : void
}

class Knight {
    getAvailableMoves(game : Game, source : Place) : List<Move>
    getLabel() : char
}

class KnightBlockRule {
    getDescription() : String
    validate(game : Game, move : Move) : boolean
}

class KnightMoveRule {
    getDescription() : String
    validate(game : Game, move : Move) : boolean
}

class Move {
    destination : Place
    source : Place
    clone() : Move
    equal(o : Object) : boolean
}

class NilMoveRule {
    getDescription() : String
    validate(game : Game, move : Move) : boolean
}

class OccupiedRule {
    getDescription() : String
    validate(game : Game, move : Move) : boolean
}

class OutOfBoundaryRule {
    getDescription() : String
    validate(game : Game, move : Move) : boolean
}

abstract class Piece {
    player : Player
    getAvailableMoves(game : Game, source : Place) : List<Move>
    getLabel() : char
}

class Place {
    x : int
    y : int
}

abstract class Player {
    color : Color
    name : String
    score : int
    clone() : Player
    equal(o : Object) : boolean
    nextMove(game : Game, availableMoves : List<Move>) : Move
}

class RandomPlayer {
    nextMove(game : Game, availableMoves : List<Move>) : Move
}

interface Rule {
    getDescription() : String
    validate(game : Game, move : Move) : boolean
}

class VacantRule {
    getDescription() : String
    validate(game : Game, move : Move) : boolean
}

enum Color {
    DEFAULT
    BLACK
    RED
    GREEN
    YELLOW
    BLUE
    PURPLE
    CYAN
    WHITE
}

Archer --|> Piece
ArcherMoveRule --|> Rule
Configuration *-- Place : centralPlace
Configuration --> "*" Player : players
ConsolePlayer --|> Player
FirstNMovesProtectionRule --|> Rule
Game --> Configuration : configuration
Game --> Player : currentPlayer
JesonMor --|> Game
Knight --|> Piece
KnightBlockRule --|> Rule
KnightMoveRule --|> Rule
Move --> Place : destination
Move --> Place : source
NilMoveRule --|> Rule
OccupiedRule --|> Rule
OutOfBoundaryRule --|> Rule
Piece --> Player : player
RandomPlayer --|> Player
VacantRule --|> Rule
@enduml
```

---

## Target Operations (`target_operations.md`)

Total target operations (`EECG/generated = true`): **19**

- `Piece`: `getLabel() : char`, `getAvailableMoves(game: Game, source: Place) : EList<Move>`
- `JesonMor`: `start() : Player`, `getWinner(lastPlayer: Player, lastPiece: Piece, lastMove: Move) : Player`, `updateScore(player: Player, piece: Piece, move: Move) : void`, `movePiece(move: Move) : void`, `getAvailableMoves(player: Player) : EList<Move>`
- `ConsolePlayer`: `nextMove(game: Game, availableMoves: EList<Move>) : Move`
- `RandomPlayer`: `nextMove(game: Game, availableMoves: EList<Move>) : Move`
- `Knight`: `getAvailableMoves(game: Game, source: Place) : EList<Move>`
- `Archer`: `getAvailableMoves(game: Game, source: Place) : EList<Move>`
- `VacantRule`: `validate(game: Game, move: Move) : boolean`
- `OutOfBoundaryRule`: `validate(game: Game, move: Move) : boolean`
- `OccupiedRule`: `validate(game: Game, move: Move) : boolean`
- `NilMoveRule`: `validate(game: Game, move: Move) : boolean`
- `KnightMoveRule`: `validate(game: Game, move: Move) : boolean`
- `KnightBlockRule`: `validate(game: Game, move: Move) : boolean`
- `FirstNMovesProtectionRule`: `validate(game: Game, move: Move) : boolean`
- `ArcherMoveRule`: `validate(game: Game, move: Move) : boolean`
