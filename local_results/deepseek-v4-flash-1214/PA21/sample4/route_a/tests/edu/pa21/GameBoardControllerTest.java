package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class GameBoardControllerTest
{
  @Test
  void makeMoveIsInvalidWhenBlockedByWalls()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWW",
        "WPW",
        "WWW");
    final GameBoardController controller = TestFixtures.boardController(board);
    final Player player = board.getPlayer();

    for (final Direction direction : Direction.VALUES)
    {
      final MoveResult result = controller.makeMove(direction);

      assertTrue(result instanceof Invalid, "expected Invalid for " + direction);
      TestFixtures.assertPosition(1, 1, result.getNewPosition());
      assertSame(player, TestFixtures.entityAt(board, 1, 1));
    }
    assertEquals(0, board.getNumGems());
  }

  @Test
  void makeMoveIsInvalidAtBoardBoundary()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "P.",
        "..");
    final GameBoardController controller = TestFixtures.boardController(board);
    final Player player = board.getPlayer();

    final MoveResult up = controller.makeMove(Direction.UP);
    final MoveResult left = controller.makeMove(Direction.LEFT);

    assertTrue(up instanceof Invalid);
    TestFixtures.assertPosition(0, 0, up.getNewPosition());
    assertTrue(left instanceof Invalid);
    TestFixtures.assertPosition(0, 0, left.getNewPosition());
    assertSame(player, TestFixtures.entityAt(board, 0, 0));
  }

  @Test
  void makeMoveSlidesAliveToWall()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWWWW",
        "WP..W",
        "WWWWW");
    final GameBoardController controller = TestFixtures.boardController(board);
    final Player player = board.getPlayer();

    final MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    final Alive alive = (Alive) result;
    TestFixtures.assertPosition(1, 1, alive.getOrigPosition());
    TestFixtures.assertPosition(1, 3, alive.getNewPosition());
    assertTrue(alive.getCollectedGems().isEmpty());
    assertTrue(alive.getCollectedExtraLives().isEmpty());
    assertSame(player, TestFixtures.entityAt(board, 1, 3));
    assertNull(TestFixtures.entityAt(board, 1, 1));
    assertNull(TestFixtures.entityAt(board, 1, 2));
  }

  @Test
  void makeMoveSlidesAliveToBoardBoundary()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        ".....",
        ".P...",
        ".....");
    final GameBoardController controller = TestFixtures.boardController(board);
    final Player player = board.getPlayer();

    final MoveResult result = controller.makeMove(Direction.LEFT);

    assertTrue(result instanceof Alive);
    final Alive alive = (Alive) result;
    TestFixtures.assertPosition(1, 1, alive.getOrigPosition());
    TestFixtures.assertPosition(1, 0, alive.getNewPosition());
    assertSame(player, TestFixtures.entityAt(board, 1, 0));
    assertNull(TestFixtures.entityAt(board, 1, 1));
  }

  @Test
  void makeMoveStopsOnStopCell()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWWWWW",
        "WP.S.W",
        "WWWWWW");
    final GameBoardController controller = TestFixtures.boardController(board);
    final Player player = board.getPlayer();

    final MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    final Alive alive = (Alive) result;
    TestFixtures.assertPosition(1, 1, alive.getOrigPosition());
    TestFixtures.assertPosition(1, 3, alive.getNewPosition());
    assertSame(player, TestFixtures.entityAt(board, 1, 3));
    assertTrue(board.getBoard()[1][3] instanceof StopCell);
    assertNull(TestFixtures.entityAt(board, 1, 4));
    assertNull(TestFixtures.entityAt(board, 1, 1));
  }

  @Test
  void makeMoveAliveCollectsGemsInOrder()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWWWWW",
        "WPGG.W",
        "WWWWWW");
    final GameBoardController controller = TestFixtures.boardController(board);
    final Player player = board.getPlayer();

    final MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    final Alive alive = (Alive) result;
    TestFixtures.assertPosition(1, 1, alive.getOrigPosition());
    TestFixtures.assertPosition(1, 4, alive.getNewPosition());
    final List<Position> gems = alive.getCollectedGems();
    assertEquals(2, gems.size());
    TestFixtures.assertPosition(1, 2, gems.get(0));
    TestFixtures.assertPosition(1, 3, gems.get(1));
    assertTrue(alive.getCollectedExtraLives().isEmpty());
    assertNull(TestFixtures.entityAt(board, 1, 2));
    assertNull(TestFixtures.entityAt(board, 1, 3));
    assertSame(player, TestFixtures.entityAt(board, 1, 4));
    assertEquals(0, board.getNumGems());
  }

  @Test
  void makeMoveAliveCollectsExtraLife()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWWWW",
        "WPL.W",
        "WWWWW");
    final GameBoardController controller = TestFixtures.boardController(board);
    final Player player = board.getPlayer();

    final MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    final Alive alive = (Alive) result;
    TestFixtures.assertPosition(1, 1, alive.getOrigPosition());
    TestFixtures.assertPosition(1, 3, alive.getNewPosition());
    assertTrue(alive.getCollectedGems().isEmpty());
    final List<Position> extraLives = alive.getCollectedExtraLives();
    assertEquals(1, extraLives.size());
    TestFixtures.assertPosition(1, 2, extraLives.get(0));
    assertNull(TestFixtures.entityAt(board, 1, 2));
    assertSame(player, TestFixtures.entityAt(board, 1, 3));
  }

  @Test
  void makeMoveDeadOnMineLeavesBoardUnchanged()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWWWWW",
        "WPGM.W",
        "WWWWWW");
    final GameBoardController controller = TestFixtures.boardController(board);
    final Player player = board.getPlayer();

    final MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Dead);
    final Dead dead = (Dead) result;
    TestFixtures.assertPosition(1, 1, dead.getOrigPosition());
    TestFixtures.assertPosition(1, 1, dead.getNewPosition());
    TestFixtures.assertPosition(1, 3, dead.getMinePosition());
    assertTrue(TestFixtures.entityAt(board, 1, 2) instanceof Gem);
    assertTrue(TestFixtures.entityAt(board, 1, 3) instanceof Mine);
    assertSame(player, TestFixtures.entityAt(board, 1, 1));
    assertEquals(1, board.getNumGems());
  }

  @Test
  void makeMoveDeadWhenMineIsImmediatelyAdjacent()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWWWW",
        "WPM.W",
        "WWWWW");
    final GameBoardController controller = TestFixtures.boardController(board);
    final Player player = board.getPlayer();

    final MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Dead);
    final Dead dead = (Dead) result;
    TestFixtures.assertPosition(1, 1, dead.getOrigPosition());
    TestFixtures.assertPosition(1, 1, dead.getNewPosition());
    TestFixtures.assertPosition(1, 2, dead.getMinePosition());
    assertTrue(TestFixtures.entityAt(board, 1, 2) instanceof Mine);
    assertSame(player, TestFixtures.entityAt(board, 1, 1));
  }

  @Test
  void undoMoveRestoresPlayerAndCollectedGem()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWWWWW",
        "WPG..W",
        "WWWWWW");
    final GameBoardController controller = TestFixtures.boardController(board);
    final Player player = board.getPlayer();

    final MoveResult result = controller.makeMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    TestFixtures.assertPosition(1, 4, result.getNewPosition());
    assertSame(player, TestFixtures.entityAt(board, 1, 4));
    assertNull(TestFixtures.entityAt(board, 1, 2));

    controller.undoMove(result);

    assertSame(player, TestFixtures.entityAt(board, 1, 1));
    assertTrue(TestFixtures.entityAt(board, 1, 2) instanceof Gem);
    assertNull(TestFixtures.entityAt(board, 1, 4));
    assertFalse(board.getNumGems() == 0);
    assertEquals(1, board.getNumGems());
  }

  @Test
  void undoMoveRestoresGemCollectedAtFinalPosition()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWWW",
        "WPGW",
        "WWWW");
    final GameBoardController controller = TestFixtures.boardController(board);
    final Player player = board.getPlayer();

    final MoveResult result = controller.makeMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    TestFixtures.assertPosition(1, 2, result.getNewPosition());
    assertSame(player, TestFixtures.entityAt(board, 1, 2));
    assertEquals(0, board.getNumGems());

    controller.undoMove(result);

    assertSame(player, TestFixtures.entityAt(board, 1, 1));
    assertTrue(TestFixtures.entityAt(board, 1, 2) instanceof Gem);
    assertEquals(1, board.getNumGems());
  }

  @Test
  void undoMoveRestoresCollectedExtraLife()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWWWWW",
        "WPL..W",
        "WWWWWW");
    final GameBoardController controller = TestFixtures.boardController(board);
    final Player player = board.getPlayer();

    final MoveResult result = controller.makeMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    TestFixtures.assertPosition(1, 4, result.getNewPosition());
    assertSame(player, TestFixtures.entityAt(board, 1, 4));
    assertNull(TestFixtures.entityAt(board, 1, 2));

    controller.undoMove(result);

    assertSame(player, TestFixtures.entityAt(board, 1, 1));
    assertTrue(TestFixtures.entityAt(board, 1, 2) instanceof ExtraLife);
    assertNull(TestFixtures.entityAt(board, 1, 4));
  }
}
