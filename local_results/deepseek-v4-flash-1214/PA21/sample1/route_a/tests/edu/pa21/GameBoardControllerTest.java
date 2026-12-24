package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GameBoardControllerTest
{
  private Pa21Factory factory;
  private GameBoardController controller;

  @BeforeEach
  public void setUp()
  {
    factory = Pa21Factory.eINSTANCE;
    controller = factory.createGameBoardController();
  }

  private Position pos(int row, int col)
  {
    Position p = factory.createPosition();
    p.setRow(row);
    p.setCol(col);
    return p;
  }

  private EntityCell entityCell(int row, int col, Entity entity)
  {
    EntityCell cell = factory.createEntityCell();
    cell.setPosition(pos(row, col));
    if (entity != null)
    {
      cell.setEntity(entity);
    }
    return cell;
  }

  private StopCell stopCell(int row, int col, Entity entity)
  {
    StopCell cell = factory.createStopCell();
    cell.setPosition(pos(row, col));
    if (entity != null)
    {
      cell.setEntity(entity);
    }
    return cell;
  }

  private Wall wall(int row, int col)
  {
    Wall wall = factory.createWall();
    wall.setPosition(pos(row, col));
    return wall;
  }

  private GameBoard board(Cell[][] cells, Player player)
  {
    GameBoard board = factory.createGameBoard();
    board.setNumRows(cells.length);
    board.setNumCols(cells[0].length);
    board.setBoard(cells);
    board.setPlayer(player);
    return board;
  }

  private void assertPosition(int expectedRow, int expectedCol, Position actual)
  {
    assertNotNull(actual);
    assertEquals(expectedRow, actual.getRow());
    assertEquals(expectedCol, actual.getCol());
  }

  private void assertContainsPosition(EList<Position> positions, int row, int col)
  {
    for (Position p : positions)
    {
      if (p.getRow() == row && p.getCol() == col)
      {
        return;
      }
    }
    fail("Expected collected position (" + row + ", " + col + ")");
  }

  @Test
  public void makeMoveReturnsInvalidWhenBlockedByWall()
  {
    Player player = factory.createPlayer();
    Cell[][] cells = new Cell[][] {
        { entityCell(0, 0, player), wall(0, 1), entityCell(0, 2, null) }
    };
    GameBoard board = board(cells, player);
    controller.setGameBoard(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Invalid);
    assertPosition(0, 0, result.getNewPosition());
    assertSame(player, ((EntityCell) cells[0][0]).getEntity());
    assertNull(((EntityCell) cells[0][2]).getEntity());
    assertSame(player, board.getPlayer());
  }

  @Test
  public void makeMoveReturnsInvalidAtBoardBoundary()
  {
    Player player = factory.createPlayer();
    Cell[][] cells = new Cell[][] {
        { entityCell(0, 0, player), entityCell(0, 1, null), entityCell(0, 2, null) }
    };
    GameBoard board = board(cells, player);
    controller.setGameBoard(board);

    MoveResult result = controller.makeMove(Direction.LEFT);

    assertTrue(result instanceof Invalid);
    assertPosition(0, 0, result.getNewPosition());
    assertSame(player, ((EntityCell) cells[0][0]).getEntity());
  }

  @Test
  public void makeMoveSlidesToWallAndCollectsPassedGem()
  {
    Player player = factory.createPlayer();
    EntityCell start = entityCell(0, 0, player);
    EntityCell empty = entityCell(0, 1, null);
    EntityCell gemCell = entityCell(0, 2, factory.createGem());
    EntityCell destination = entityCell(0, 3, null);
    Wall wall = wall(0, 4);
    Cell[][] cells = new Cell[][] {
        { start, empty, gemCell, destination, wall }
    };
    GameBoard board = board(cells, player);
    controller.setGameBoard(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertPosition(0, 0, alive.getOrigPosition());
    assertPosition(0, 3, alive.getNewPosition());
    assertEquals(1, alive.getCollectedGems().size());
    assertContainsPosition(alive.getCollectedGems(), 0, 2);
    assertTrue(alive.getCollectedExtraLives().isEmpty());
    assertNull(start.getEntity());
    assertNull(gemCell.getEntity());
    assertSame(player, destination.getEntity());
    assertSame(destination, player.getOwner());
    assertSame(player, board.getPlayer());
  }

  @Test
  public void makeMoveSlidesToBoardBoundary()
  {
    Player player = factory.createPlayer();
    EntityCell start = entityCell(0, 0, player);
    EntityCell c1 = entityCell(0, 1, null);
    EntityCell c2 = entityCell(0, 2, null);
    EntityCell c3 = entityCell(0, 3, null);
    Cell[][] cells = new Cell[][] {
        { start, c1, c2, c3 }
    };
    GameBoard board = board(cells, player);
    controller.setGameBoard(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertPosition(0, 0, alive.getOrigPosition());
    assertPosition(0, 3, alive.getNewPosition());
    assertNull(start.getEntity());
    assertSame(player, c3.getEntity());
    assertSame(c3, player.getOwner());
  }

  @Test
  public void makeMoveStopsOnStopCell()
  {
    Player player = factory.createPlayer();
    EntityCell start = entityCell(0, 0, player);
    EntityCell c1 = entityCell(0, 1, null);
    StopCell stop = stopCell(0, 2, null);
    EntityCell c3 = entityCell(0, 3, null);
    EntityCell c4 = entityCell(0, 4, null);
    Cell[][] cells = new Cell[][] {
        { start, c1, stop, c3, c4 }
    };
    GameBoard board = board(cells, player);
    controller.setGameBoard(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    assertPosition(0, 2, result.getNewPosition());
    assertNull(start.getEntity());
    assertSame(player, stop.getEntity());
    assertSame(stop, player.getOwner());
    assertNull(c3.getEntity());
  }

  @Test
  public void makeMoveCollectsPassedExtraLife()
  {
    Player player = factory.createPlayer();
    EntityCell start = entityCell(0, 0, player);
    EntityCell extraLifeCell = entityCell(0, 1, factory.createExtraLife());
    EntityCell destination = entityCell(0, 2, null);
    Wall wall = wall(0, 3);
    Cell[][] cells = new Cell[][] {
        { start, extraLifeCell, destination, wall }
    };
    GameBoard board = board(cells, player);
    controller.setGameBoard(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertPosition(0, 0, alive.getOrigPosition());
    assertPosition(0, 2, alive.getNewPosition());
    assertEquals(1, alive.getCollectedExtraLives().size());
    assertContainsPosition(alive.getCollectedExtraLives(), 0, 1);
    assertTrue(alive.getCollectedGems().isEmpty());
    assertNull(extraLifeCell.getEntity());
    assertSame(player, destination.getEntity());
  }

  @Test
  public void makeMoveSlidesVerticallyDown()
  {
    Player player = factory.createPlayer();
    EntityCell r0 = entityCell(0, 0, player);
    EntityCell r1 = entityCell(1, 0, factory.createGem());
    EntityCell r2 = entityCell(2, 0, null);
    Wall r3 = wall(3, 0);
    Cell[][] cells = new Cell[][] {
        { r0 }, { r1 }, { r2 }, { r3 }
    };
    GameBoard board = board(cells, player);
    controller.setGameBoard(board);

    MoveResult result = controller.makeMove(Direction.DOWN);

    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertPosition(0, 0, alive.getOrigPosition());
    assertPosition(2, 0, alive.getNewPosition());
    assertEquals(1, alive.getCollectedGems().size());
    assertContainsPosition(alive.getCollectedGems(), 1, 0);
    assertNull(r0.getEntity());
    assertNull(r1.getEntity());
    assertSame(player, r2.getEntity());
  }

  @Test
  public void makeMoveReturnsDeadAndLeavesBoardUnchanged()
  {
    Player player = factory.createPlayer();
    EntityCell start = entityCell(0, 0, player);
    EntityCell c1 = entityCell(0, 1, null);
    EntityCell gemCell = entityCell(0, 2, factory.createGem());
    EntityCell mineCell = entityCell(0, 3, factory.createMine());
    EntityCell c4 = entityCell(0, 4, null);
    Cell[][] cells = new Cell[][] {
        { start, c1, gemCell, mineCell, c4 }
    };
    GameBoard board = board(cells, player);
    controller.setGameBoard(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Dead);
    Dead dead = (Dead) result;
    assertPosition(0, 0, dead.getOrigPosition());
    assertPosition(0, 0, dead.getNewPosition());
    assertPosition(0, 3, dead.getMinePosition());
    assertSame(player, start.getEntity());
    assertSame(player, board.getPlayer());
    assertNotNull(gemCell.getEntity());
    assertTrue(gemCell.getEntity() instanceof Gem);
    assertNotNull(mineCell.getEntity());
    assertTrue(mineCell.getEntity() instanceof Mine);
    assertNull(c1.getEntity());
    assertNull(c4.getEntity());
  }

  @Test
  public void makeMoveReturnsDeadWhenMineIsAdjacent()
  {
    Player player = factory.createPlayer();
    EntityCell start = entityCell(0, 0, player);
    EntityCell mineCell = entityCell(0, 1, factory.createMine());
    EntityCell c2 = entityCell(0, 2, null);
    Cell[][] cells = new Cell[][] {
        { start, mineCell, c2 }
    };
    GameBoard board = board(cells, player);
    controller.setGameBoard(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Dead);
    Dead dead = (Dead) result;
    assertPosition(0, 0, dead.getOrigPosition());
    assertPosition(0, 0, dead.getNewPosition());
    assertPosition(0, 1, dead.getMinePosition());
    assertSame(player, start.getEntity());
    assertTrue(mineCell.getEntity() instanceof Mine);
  }

  @Test
  public void undoMoveRestoresPlayerAndCollectedEntities()
  {
    Player player = factory.createPlayer();
    EntityCell origCell = entityCell(0, 0, null);
    EntityCell gemCell = entityCell(0, 1, null);
    EntityCell extraLifeCell = entityCell(0, 2, null);
    EntityCell destCell = entityCell(0, 3, player);
    Wall wall = wall(0, 4);
    Cell[][] cells = new Cell[][] {
        { origCell, gemCell, extraLifeCell, destCell, wall }
    };
    GameBoard board = board(cells, player);
    controller.setGameBoard(board);

    Alive move = factory.createAlive();
    move.setOrigPosition(pos(0, 0));
    move.setNewPosition(pos(0, 3));
    move.getCollectedGems().add(pos(0, 1));
    move.getCollectedExtraLives().add(pos(0, 2));

    controller.undoMove(move);

    assertSame(player, origCell.getEntity());
    assertSame(origCell, player.getOwner());
    assertNull(destCell.getEntity());
    assertTrue(gemCell.getEntity() instanceof Gem);
    assertSame(gemCell, gemCell.getEntity().getOwner());
    assertTrue(extraLifeCell.getEntity() instanceof ExtraLife);
    assertSame(extraLifeCell, extraLifeCell.getEntity().getOwner());
    assertSame(player, board.getPlayer());
  }

  @Test
  public void undoMoveRestoresPlayerFromStopCell()
  {
    Player player = factory.createPlayer();
    EntityCell origCell = entityCell(0, 0, null);
    EntityCell c1 = entityCell(0, 1, null);
    StopCell stop = stopCell(0, 2, player);
    Wall wall = wall(0, 3);
    Cell[][] cells = new Cell[][] {
        { origCell, c1, stop, wall }
    };
    GameBoard board = board(cells, player);
    controller.setGameBoard(board);

    Alive move = factory.createAlive();
    move.setOrigPosition(pos(0, 0));
    move.setNewPosition(pos(0, 2));

    controller.undoMove(move);

    assertNull(stop.getEntity());
    assertSame(player, origCell.getEntity());
    assertSame(origCell, player.getOwner());
  }

  @Test
  public void undoMoveRestoresGemAtPlayerNewPosition()
  {
    Player player = factory.createPlayer();
    EntityCell origCell = entityCell(0, 0, null);
    EntityCell gemCell = entityCell(0, 1, player);
    Wall wall = wall(0, 2);
    Cell[][] cells = new Cell[][] {
        { origCell, gemCell, wall }
    };
    GameBoard board = board(cells, player);
    controller.setGameBoard(board);

    Alive move = factory.createAlive();
    move.setOrigPosition(pos(0, 0));
    move.setNewPosition(pos(0, 1));
    move.getCollectedGems().add(pos(0, 1));

    controller.undoMove(move);

    assertSame(player, origCell.getEntity());
    assertTrue(gemCell.getEntity() instanceof Gem);
    assertSame(gemCell, gemCell.getEntity().getOwner());
    assertSame(player, board.getPlayer());
  }
}
