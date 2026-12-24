package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameControllerTest {

  private Pa21Factory factory;

  @BeforeEach
  void setUp() {
    factory = Pa21Factory.eINSTANCE;
  }

  private Position pos(int row, int col) {
    Position p = factory.createPosition();
    p.setRow(row);
    p.setCol(col);
    return p;
  }

  private Cell entityCellWith(Position p, Entity entity) {
    EntityCell cell = factory.createEntityCell();
    cell.setPosition(p);
    if (entity != null) {
      cell.setEntity(entity);
    }
    return cell;
  }

  private GameBoard createBoard(String... rows) {
    int numRows = rows.length;
    int numCols = rows[0].length();
    GameBoard board = factory.createGameBoard();
    board.setNumRows(numRows);
    board.setNumCols(numCols);
    Cell[][] cells = new Cell[numRows][numCols];
    Player player = null;
    for (int r = 0; r < numRows; r++) {
      for (int c = 0; c < numCols; c++) {
        char ch = rows[r].charAt(c);
        Position p = pos(r, c);
        Cell cell;
        switch (ch) {
          case 'W':
            Wall wall = factory.createWall();
            wall.setPosition(p);
            cell = wall;
            break;
          case 'P':
            StopCell playerCell = factory.createStopCell();
            playerCell.setPosition(p);
            player = factory.createPlayer();
            playerCell.setEntity(player);
            cell = playerCell;
            break;
          case 'S':
            StopCell stopCell = factory.createStopCell();
            stopCell.setPosition(p);
            cell = stopCell;
            break;
          case 'G':
            cell = entityCellWith(p, factory.createGem());
            break;
          case 'L':
            cell = entityCellWith(p, factory.createExtraLife());
            break;
          case 'M':
            cell = entityCellWith(p, factory.createMine());
            break;
          default:
            cell = entityCellWith(p, null);
            break;
        }
        cells[r][c] = cell;
      }
    }
    board.setBoard(cells);
    board.setPlayer(player);
    return board;
  }

  private GameController createController(GameState state) {
    GameController controller = factory.createGameController();
    controller.setGameState(state);
    return controller;
  }

  private GameState createState(GameBoard board, int lives, int initialGems) {
    GameState state = factory.createGameState();
    state.setGameBoard(board);
    state.setMoveStack(factory.createMoveStack());
    state.setNumLives(lives);
    state.setInitialNumOfGems(initialGems);
    return state;
  }

  private Position playerPosition(GameBoard board) {
    return board.getPlayer().getOwner().getPosition();
  }

  @Test
  void processMove_invalidLeavesCountersLivesAndStackUnchanged() {
    GameBoard board = createBoard("WWW", "WPW", "WWW");
    GameState state = createState(board, 2, 1);
    GameController controller = createController(state);

    MoveResult result = controller.processMove(Direction.UP);

    assertTrue(result instanceof Invalid);
    assertEquals(0, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(2, state.getNumLives());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertEquals(1, playerPosition(board).getRow());
    assertEquals(1, playerPosition(board).getCol());
  }

  @Test
  void processMove_aliveIncrementsMovesAppliesExtraLifeAndPushesMove() {
    GameBoard board = createBoard("PGL.W");
    GameState state = createState(board, 2, 1);
    GameController controller = createController(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    assertEquals(1, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(3, state.getNumLives());
    assertFalse(state.getMoveStack().isEmpty());
    assertEquals(1, state.getMoveStack().getMoves().size());
    assertSame(result, state.getMoveStack().peek());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertEquals(3, playerPosition(board).getCol());
    assertEquals(0, state.getNumGems());
  }

  @Test
  void processMove_aliveWithoutExtraLifeLeavesLivesUnchanged() {
    GameBoard board = createBoard("PGW");
    GameState state = createState(board, 2, 1);
    GameController controller = createController(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    assertEquals(1, state.getNumMoves());
    assertEquals(2, state.getNumLives());
    assertEquals(1, playerPosition(board).getCol());
    assertEquals(0, state.getNumGems());
  }

  @Test
  void processMove_aliveInUnlimitedLivesModeKeepsLivesUnchanged() {
    GameBoard board = createBoard("PGL.W");
    GameState state = createState(board, -1, 1);
    GameController controller = createController(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    assertEquals(1, state.getNumMoves());
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());
  }

  @Test
  void processMove_deadIncrementsMovesAndDeathsDecreasesLivesAndDoesNotPush() {
    GameBoard board = createBoard("PGMW");
    GameState state = createState(board, 2, 1);
    GameController controller = createController(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Dead);
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertEquals(1, state.getNumLives());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(0, playerPosition(board).getCol());
    assertEquals(1, state.getNumGems());
    assertTrue(board.getEntityCell2(0, 1).getEntity() instanceof Gem);
  }

  @Test
  void processMove_deadInUnlimitedLivesModeKeepsLivesNegative() {
    GameBoard board = createBoard("PGMW");
    GameState state = createState(board, -1, 1);
    GameController controller = createController(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Dead);
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());
  }

  @Test
  void processUndo_returnsFalseWhenStackIsEmpty() {
    GameBoard board = createBoard("PGW");
    GameState state = createState(board, 2, 1);
    GameController controller = createController(state);

    boolean undone = controller.processUndo();

    assertFalse(undone);
    assertEquals(0, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(2, state.getNumLives());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertEquals(0, playerPosition(board).getCol());
  }

  @Test
  void processUndo_restoresBoardReversesExtraLifeGainAndUpdatesPopCount() {
    GameBoard board = createBoard("PGL.W");
    GameState state = createState(board, 2, 1);
    GameController controller = createController(state);
    MoveResult moveResult = controller.processMove(Direction.RIGHT);
    assertTrue(moveResult instanceof Alive);
    assertEquals(3, state.getNumLives());
    assertEquals(3, playerPosition(board).getCol());

    boolean undone = controller.processUndo();

    assertTrue(undone);
    assertEquals(0, playerPosition(board).getRow());
    assertEquals(0, playerPosition(board).getCol());
    assertSame(board.getPlayer(), board.getEntityCell2(0, 0).getEntity());
    assertTrue(board.getEntityCell2(0, 1).getEntity() instanceof Gem);
    assertTrue(board.getEntityCell2(0, 2).getEntity() instanceof ExtraLife);
    assertNull(board.getEntityCell2(0, 3).getEntity());
    assertEquals(2, state.getNumLives());
    assertEquals(1, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(1, state.getMoveStack().getPopCount());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(1, state.getNumGems());
  }

  @Test
  void processUndo_returnsFalseOnSecondCallWhenNoMovesRemain() {
    GameBoard board = createBoard("PGW");
    GameState state = createState(board, 2, 1);
    GameController controller = createController(state);
    assertTrue(controller.processMove(Direction.RIGHT) instanceof Alive);
    assertTrue(controller.processUndo());

    boolean second = controller.processUndo();

    assertFalse(second);
    assertEquals(1, state.getMoveStack().getPopCount());
    assertEquals(1, state.getNumMoves());
    assertEquals(2, state.getNumLives());
    assertEquals(0, playerPosition(board).getCol());
  }
}
