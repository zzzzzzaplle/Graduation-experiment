package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GameControllerTest
{
  private Pa21Factory factory;
  private GameController controller;

  @BeforeEach
  public void setUp()
  {
    factory = Pa21Factory.eINSTANCE;
    controller = factory.createGameController();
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

  private GameState gameState(Cell[][] cells, Player player, int numLives)
  {
    GameBoard board = factory.createGameBoard();
    board.setNumRows(cells.length);
    board.setNumCols(cells[0].length);
    board.setBoard(cells);
    board.setPlayer(player);

    GameState state = factory.createGameState();
    state.setGameBoard(board);
    state.setMoveStack(factory.createMoveStack());
    state.setNumLives(numLives);
    state.setInitialNumOfGems(board.getNumGems());
    return state;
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
  public void processMoveInvalidLeavesCountersAndStackUnchanged()
  {
    Player player = factory.createPlayer();
    EntityCell start = entityCell(0, 0, player);
    Wall wall = wall(0, 1);
    EntityCell tail = entityCell(0, 2, null);
    GameState state = gameState(new Cell[][] {{ start, wall, tail }}, player, 3);
    controller.setGameState(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Invalid);
    assertPosition(0, 0, result.getNewPosition());
    assertEquals(0, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(3, state.getNumLives());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertSame(player, start.getEntity());
  }

  @Test
  public void processMoveAliveIncrementsMovesPushesStackAndCollectsGem()
  {
    Player player = factory.createPlayer();
    EntityCell start = entityCell(0, 0, player);
    EntityCell empty = entityCell(0, 1, null);
    EntityCell gemCell = entityCell(0, 2, factory.createGem());
    EntityCell destination = entityCell(0, 3, null);
    Wall wall = wall(0, 4);
    GameState state = gameState(
        new Cell[][] {{ start, empty, gemCell, destination, wall }}, player, 3);
    controller.setGameState(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertPosition(0, 0, alive.getOrigPosition());
    assertPosition(0, 3, alive.getNewPosition());
    assertContainsPosition(alive.getCollectedGems(), 0, 2);
    assertNull(gemCell.getEntity());
    assertSame(player, destination.getEntity());
    assertEquals(1, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(3, state.getNumLives());
    assertEquals(1, state.getMoveStack().getMoves().size());
    assertSame(alive, state.getMoveStack().peek());
    assertEquals(0, state.getMoveStack().getPopCount());
  }

  @Test
  public void processMoveAliveCollectsExtraLifeAndIncreasesFiniteLives()
  {
    Player player = factory.createPlayer();
    EntityCell start = entityCell(0, 0, player);
    EntityCell extraLifeCell = entityCell(0, 1, factory.createExtraLife());
    EntityCell destination = entityCell(0, 2, null);
    Wall wall = wall(0, 3);
    GameState state = gameState(
        new Cell[][] {{ start, extraLifeCell, destination, wall }}, player, 2);
    controller.setGameState(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertContainsPosition(alive.getCollectedExtraLives(), 0, 1);
    assertNull(extraLifeCell.getEntity());
    assertEquals(3, state.getNumLives());
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getMoveStack().getMoves().size());
  }

  @Test
  public void processMoveAliveExtraLifeDoesNotChangeUnlimitedLives()
  {
    Player player = factory.createPlayer();
    EntityCell start = entityCell(0, 0, player);
    EntityCell extraLifeCell = entityCell(0, 1, factory.createExtraLife());
    EntityCell destination = entityCell(0, 2, null);
    Wall wall = wall(0, 3);
    GameState state = gameState(
        new Cell[][] {{ start, extraLifeCell, destination, wall }}, player, -1);
    controller.setGameState(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getMoveStack().getMoves().size());
    assertNull(extraLifeCell.getEntity());
  }

  @Test
  public void processMoveDeadUpdatesCountersAndLivesWithoutPushingStack()
  {
    Player player = factory.createPlayer();
    EntityCell start = entityCell(0, 0, player);
    EntityCell empty = entityCell(0, 1, null);
    EntityCell gemCell = entityCell(0, 2, factory.createGem());
    EntityCell mineCell = entityCell(0, 3, factory.createMine());
    EntityCell tail = entityCell(0, 4, null);
    GameState state = gameState(
        new Cell[][] {{ start, empty, gemCell, mineCell, tail }}, player, 3);
    controller.setGameState(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Dead);
    Dead dead = (Dead) result;
    assertPosition(0, 0, dead.getOrigPosition());
    assertPosition(0, 0, dead.getNewPosition());
    assertPosition(0, 3, dead.getMinePosition());
    assertSame(player, start.getEntity());
    assertNotNull(gemCell.getEntity());
    assertTrue(mineCell.getEntity() instanceof Mine);
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertEquals(2, state.getNumLives());
    assertTrue(state.getMoveStack().isEmpty());
  }

  @Test
  public void processMoveDeadInUnlimitedModeKeepsLivesAndCountsDeath()
  {
    Player player = factory.createPlayer();
    EntityCell start = entityCell(0, 0, player);
    EntityCell mineCell = entityCell(0, 1, factory.createMine());
    EntityCell tail = entityCell(0, 2, null);
    GameState state = gameState(
        new Cell[][] {{ start, mineCell, tail }}, player, -1);
    controller.setGameState(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Dead);
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertTrue(state.getMoveStack().isEmpty());
    assertSame(player, start.getEntity());
  }

  @Test
  public void processUndoReturnsFalseWhenNoMoveAvailable()
  {
    Player player = factory.createPlayer();
    EntityCell start = entityCell(0, 0, player);
    EntityCell tail = entityCell(0, 1, null);
    GameState state = gameState(new Cell[][] {{ start, tail }}, player, 3);
    state.setNumMoves(2);
    state.setNumDeaths(1);
    controller.setGameState(state);

    boolean undone = controller.processUndo();

    assertFalse(undone);
    assertSame(player, start.getEntity());
    assertEquals(2, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertEquals(3, state.getNumLives());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertTrue(state.getMoveStack().isEmpty());
  }

  @Test
  public void processUndoRestoresBoardAndReversesExtraLifeGain()
  {
    Player player = factory.createPlayer();
    EntityCell origCell = entityCell(0, 0, null);
    EntityCell gemCell = entityCell(0, 1, null);
    EntityCell extraLifeCell = entityCell(0, 2, null);
    EntityCell destCell = entityCell(0, 3, player);
    Wall wall = wall(0, 4);
    GameState state = gameState(
        new Cell[][] {{ origCell, gemCell, extraLifeCell, destCell, wall }}, player, 3);
    state.setNumMoves(1);
    state.setNumDeaths(0);

    Alive move = factory.createAlive();
    move.setOrigPosition(pos(0, 0));
    move.setNewPosition(pos(0, 3));
    move.getCollectedGems().add(pos(0, 1));
    move.getCollectedExtraLives().add(pos(0, 2));
    state.getMoveStack().push(move);
    controller.setGameState(state);

    boolean undone = controller.processUndo();

    assertTrue(undone);
    assertSame(player, origCell.getEntity());
    assertSame(origCell, player.getOwner());
    assertNull(destCell.getEntity());
    assertTrue(gemCell.getEntity() instanceof Gem);
    assertTrue(extraLifeCell.getEntity() instanceof ExtraLife);
    assertEquals(2, state.getNumLives());
    assertEquals(1, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(1, state.getMoveStack().getPopCount());
  }

  @Test
  public void processUndoClampsLivesAtZeroWhenReversingExtraLife()
  {
    Player player = factory.createPlayer();
    EntityCell origCell = entityCell(0, 0, null);
    EntityCell extraLifeCell = entityCell(0, 1, null);
    EntityCell destCell = entityCell(0, 2, player);
    Wall wall = wall(0, 3);
    GameState state = gameState(
        new Cell[][] {{ origCell, extraLifeCell, destCell, wall }}, player, 0);
    state.setNumMoves(1);

    Alive move = factory.createAlive();
    move.setOrigPosition(pos(0, 0));
    move.setNewPosition(pos(0, 2));
    move.getCollectedExtraLives().add(pos(0, 1));
    state.getMoveStack().push(move);
    controller.setGameState(state);

    boolean undone = controller.processUndo();

    assertTrue(undone);
    assertEquals(0, state.getNumLives());
    assertTrue(extraLifeCell.getEntity() instanceof ExtraLife);
    assertSame(player, origCell.getEntity());
  }

  @Test
  public void processUndoDoesNotReverseExtraLifeInUnlimitedMode()
  {
    Player player = factory.createPlayer();
    EntityCell origCell = entityCell(0, 0, null);
    EntityCell extraLifeCell = entityCell(0, 1, null);
    EntityCell destCell = entityCell(0, 2, player);
    Wall wall = wall(0, 3);
    GameState state = gameState(
        new Cell[][] {{ origCell, extraLifeCell, destCell, wall }}, player, -1);
    state.setNumMoves(1);

    Alive move = factory.createAlive();
    move.setOrigPosition(pos(0, 0));
    move.setNewPosition(pos(0, 2));
    move.getCollectedExtraLives().add(pos(0, 1));
    state.getMoveStack().push(move);
    controller.setGameState(state);

    boolean undone = controller.processUndo();

    assertTrue(undone);
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());
    assertTrue(extraLifeCell.getEntity() instanceof ExtraLife);
    assertSame(player, origCell.getEntity());
  }

  @Test
  public void processMoveThenUndoRestoresGemAndPlayerPosition()
  {
    Player player = factory.createPlayer();
    EntityCell start = entityCell(0, 0, player);
    EntityCell empty = entityCell(0, 1, null);
    EntityCell gemCell = entityCell(0, 2, factory.createGem());
    EntityCell destination = entityCell(0, 3, null);
    Wall wall = wall(0, 4);
    GameState state = gameState(
        new Cell[][] {{ start, empty, gemCell, destination, wall }}, player, 3);
    controller.setGameState(state);

    MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    assertNull(gemCell.getEntity());

    boolean undone = controller.processUndo();

    assertTrue(undone);
    assertSame(player, start.getEntity());
    assertNull(destination.getEntity());
    assertTrue(gemCell.getEntity() instanceof Gem);
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getMoveStack().getPopCount());
  }
}
