package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameBoardControllerTest {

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

  private Cell entityCellWith(Position p, Entity entity) {
    EntityCell cell = factory.createEntityCell();
    cell.setPosition(p);
    if (entity != null) {
      cell.setEntity(entity);
    }
    return cell;
  }

  private GameBoardController controllerFor(GameBoard board) {
    GameBoardController controller = factory.createGameBoardController();
    controller.setGameBoard(board);
    return controller;
  }

  private Position playerPosition(GameBoard board) {
    return board.getPlayer().getOwner().getPosition();
  }

  @Test
  void makeMove_invalidWhenBlockedByWall() {
    GameBoard board = createBoard("WWW", "WPW", "WWW");
    GameBoardController controller = controllerFor(board);

    MoveResult result = controller.makeMove(Direction.UP);

    assertTrue(result instanceof Invalid);
    assertEquals(1, result.getNewPosition().getRow());
    assertEquals(1, result.getNewPosition().getCol());
    assertEquals(1, playerPosition(board).getRow());
    assertEquals(1, playerPosition(board).getCol());
  }

  @Test
  void makeMove_invalidWhenBlockedByBoardBoundary() {
    GameBoard board = createBoard("P..", "...");
    GameBoardController controller = controllerFor(board);

    MoveResult result = controller.makeMove(Direction.LEFT);

    assertTrue(result instanceof Invalid);
    assertEquals(0, result.getNewPosition().getRow());
    assertEquals(0, result.getNewPosition().getCol());
    assertEquals(0, playerPosition(board).getRow());
    assertEquals(0, playerPosition(board).getCol());
  }

  @Test
  void makeMove_aliveSlidesToBeforeWallAndCollectsGem() {
    GameBoard board = createBoard("PG.W");
    GameBoardController controller = controllerFor(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertEquals(0, alive.getOrigPosition().getRow());
    assertEquals(0, alive.getOrigPosition().getCol());
    assertEquals(0, alive.getNewPosition().getRow());
    assertEquals(2, alive.getNewPosition().getCol());
    assertEquals(1, alive.getCollectedGems().size());
    assertEquals(1, alive.getCollectedGems().get(0).getCol());
    assertTrue(alive.getCollectedExtraLives().isEmpty());
    assertEquals(0, playerPosition(board).getRow());
    assertEquals(2, playerPosition(board).getCol());
    assertNull(board.getEntityCell2(0, 1).getEntity());
    assertEquals(0, board.getNumGems());
  }

  @Test
  void makeMove_aliveCollectsGemsAndExtraLivesInEncounterOrder() {
    GameBoard board = createBoard("PGL.W");
    GameBoardController controller = controllerFor(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertEquals(0, alive.getNewPosition().getRow());
    assertEquals(3, alive.getNewPosition().getCol());
    assertEquals(1, alive.getCollectedGems().size());
    assertEquals(1, alive.getCollectedGems().get(0).getCol());
    assertEquals(1, alive.getCollectedExtraLives().size());
    assertEquals(2, alive.getCollectedExtraLives().get(0).getCol());
    assertNull(board.getEntityCell2(0, 1).getEntity());
    assertNull(board.getEntityCell2(0, 2).getEntity());
    assertEquals(3, playerPosition(board).getCol());
  }

  @Test
  void makeMove_aliveStopsOnStopCell() {
    GameBoard board = createBoard("PGS.W");
    GameBoardController controller = controllerFor(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    assertEquals(2, result.getNewPosition().getCol());
    assertEquals(2, playerPosition(board).getCol());
    assertSame(board.getPlayer(), board.getEntityCell2(0, 2).getEntity());
    assertNull(board.getEntityCell2(0, 3).getEntity());
    assertEquals(0, board.getNumGems());
  }

  @Test
  void makeMove_deadOnMineLeavesBoardUnchangedAndRecordsMine() {
    GameBoard board = createBoard("PGMW");
    GameBoardController controller = controllerFor(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Dead);
    Dead dead = (Dead) result;
    assertEquals(0, dead.getOrigPosition().getRow());
    assertEquals(0, dead.getOrigPosition().getCol());
    assertEquals(0, dead.getMinePosition().getRow());
    assertEquals(2, dead.getMinePosition().getCol());
    assertEquals(0, dead.getNewPosition().getRow());
    assertEquals(0, dead.getNewPosition().getCol());
    assertEquals(0, playerPosition(board).getCol());
    assertTrue(board.getEntityCell2(0, 1).getEntity() instanceof Gem);
    assertEquals(1, board.getNumGems());
  }

  @Test
  void undoMove_restoresPlayerAndCollectedItems() {
    GameBoard board = createBoard("PGL.W");
    GameBoardController controller = controllerFor(board);
    MoveResult result = controller.makeMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);

    controller.undoMove(result);

    assertEquals(0, playerPosition(board).getRow());
    assertEquals(0, playerPosition(board).getCol());
    assertSame(board.getPlayer(), board.getEntityCell2(0, 0).getEntity());
    assertTrue(board.getEntityCell2(0, 1).getEntity() instanceof Gem);
    assertTrue(board.getEntityCell2(0, 2).getEntity() instanceof ExtraLife);
    assertEquals(3, board.getEntityCell2(0, 3).getPosition().getCol());
    assertNull(board.getEntityCell2(0, 3).getEntity());
    assertEquals(1, board.getNumGems());
  }

  @Test
  void undoMove_restoresCollectibleOccupiedByPlayerAtMoveEnd() {
    GameBoard board = createBoard("PGLW");
    GameBoardController controller = controllerFor(board);
    MoveResult result = controller.makeMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    assertEquals(2, result.getNewPosition().getCol());

    controller.undoMove(result);

    assertEquals(0, playerPosition(board).getCol());
    assertSame(board.getPlayer(), board.getEntityCell2(0, 0).getEntity());
    assertTrue(board.getEntityCell2(0, 1).getEntity() instanceof Gem);
    assertTrue(board.getEntityCell2(0, 2).getEntity() instanceof ExtraLife);
    assertEquals(1, board.getNumGems());
  }
}
