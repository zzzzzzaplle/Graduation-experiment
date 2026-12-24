package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GameControllerTest
{
  @Test
  void processMoveInvalidLeavesStateAndBoardUnchanged()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWW",
        "WPW",
        "WWW");
    final GameState state = TestFixtures.state(board, 3);
    final GameController controller = TestFixtures.controller(state);
    final Player player = board.getPlayer();

    final MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Invalid);
    TestFixtures.assertPosition(1, 1, result.getNewPosition());
    assertEquals(0, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(3, state.getNumLives());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertSame(player, TestFixtures.entityAt(board, 1, 1));
  }

  @Test
  void processMoveAliveUpdatesBoardCountersAndStack()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWWWWWW",
        "WPGL..W",
        "WWWWWWW");
    final GameState state = TestFixtures.state(board, 2);
    final GameController controller = TestFixtures.controller(state);
    final Player player = board.getPlayer();

    final MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    final Alive alive = (Alive) result;
    TestFixtures.assertPosition(1, 1, alive.getOrigPosition());
    TestFixtures.assertPosition(1, 5, alive.getNewPosition());
    assertEquals(1, alive.getCollectedGems().size());
    TestFixtures.assertPosition(1, 2, alive.getCollectedGems().get(0));
    assertEquals(1, alive.getCollectedExtraLives().size());
    TestFixtures.assertPosition(1, 3, alive.getCollectedExtraLives().get(0));

    assertEquals(1, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(3, state.getNumLives());
    assertFalse(state.getMoveStack().isEmpty());
    assertEquals(1, state.getMoveStack().getMoves().size());
    assertSame(result, state.getMoveStack().peek());
    assertEquals(0, state.getMoveStack().getPopCount());

    assertSame(player, TestFixtures.entityAt(board, 1, 5));
    assertNull(TestFixtures.entityAt(board, 1, 1));
    assertNull(TestFixtures.entityAt(board, 1, 2));
    assertNull(TestFixtures.entityAt(board, 1, 3));
    assertEquals(0, state.getNumGems());
  }

  @Test
  void processMoveAliveWithUnlimitedLivesIgnoresExtraLifeGain()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWWWW",
        "WPL.W",
        "WWWWW");
    final GameState state = TestFixtures.state(board, -1);
    final GameController controller = TestFixtures.controller(state);
    final Player player = board.getPlayer();

    final MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    TestFixtures.assertPosition(1, 3, result.getNewPosition());
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getMoveStack().getMoves().size());
    assertSame(result, state.getMoveStack().peek());
    assertSame(player, TestFixtures.entityAt(board, 1, 3));
  }

  @Test
  void processMoveDeadUpdatesCountersLivesAndDoesNotPush()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWWWWW",
        "WPGM.W",
        "WWWWWW");
    final GameState state = TestFixtures.state(board, 3);
    final GameController controller = TestFixtures.controller(state);
    final Player player = board.getPlayer();

    final MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Dead);
    final Dead dead = (Dead) result;
    TestFixtures.assertPosition(1, 1, dead.getOrigPosition());
    TestFixtures.assertPosition(1, 1, dead.getNewPosition());
    TestFixtures.assertPosition(1, 3, dead.getMinePosition());

    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertEquals(2, state.getNumLives());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertFalse(state.hasLost());

    assertSame(player, TestFixtures.entityAt(board, 1, 1));
    assertTrue(TestFixtures.entityAt(board, 1, 2) instanceof Gem);
    assertTrue(TestFixtures.entityAt(board, 1, 3) instanceof Mine);
    assertEquals(1, state.getNumGems());
  }

  @Test
  void processMoveDeadOnLastLifeMakesPlayerLose()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWWWWW",
        "WPGM.W",
        "WWWWWW");
    final GameState state = TestFixtures.state(board, 1);
    final GameController controller = TestFixtures.controller(state);

    final MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Dead);
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertEquals(0, state.getNumLives());
    assertTrue(state.hasLost());
    assertTrue(state.getMoveStack().isEmpty());
  }

  @Test
  void processMoveDeadWithUnlimitedLivesPreservesUnlimitedMode()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWWWWW",
        "WPGM.W",
        "WWWWWW");
    final GameState state = TestFixtures.state(board, -1);
    final GameController controller = TestFixtures.controller(state);

    final MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Dead);
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());
    assertFalse(state.hasLost());
    assertTrue(state.getMoveStack().isEmpty());
  }

  @Test
  void processUndoWithEmptyStackReturnsFalseAndChangesNothing()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWW",
        "WPW",
        "WWW");
    final GameState state = TestFixtures.state(board, 3);
    final GameController controller = TestFixtures.controller(state);
    final Player player = board.getPlayer();

    final boolean undone = controller.processUndo();

    assertFalse(undone);
    assertEquals(0, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(3, state.getNumLives());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertTrue(state.getMoveStack().isEmpty());
    assertSame(player, TestFixtures.entityAt(board, 1, 1));
  }

  @Test
  void processUndoAfterDeadMoveReturnsFalseAndLeavesCounters()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWWWW",
        "WPM.W",
        "WWWWW");
    final GameState state = TestFixtures.state(board, 3);
    final GameController controller = TestFixtures.controller(state);
    final Player player = board.getPlayer();

    assertTrue(controller.processMove(Direction.RIGHT) instanceof Dead);
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertEquals(2, state.getNumLives());

    final boolean undone = controller.processUndo();

    assertFalse(undone);
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertEquals(2, state.getNumLives());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertTrue(state.getMoveStack().isEmpty());
    assertSame(player, TestFixtures.entityAt(board, 1, 1));
  }

  @Test
  void processUndoRestoresAliveMoveBoardAndLives()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWWWWWW",
        "WPGL..W",
        "WWWWWWW");
    final GameState state = TestFixtures.state(board, 2);
    final GameController controller = TestFixtures.controller(state);
    final Player player = board.getPlayer();

    final MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    assertEquals(3, state.getNumLives());
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getMoveStack().getMoves().size());
    assertSame(player, TestFixtures.entityAt(board, 1, 5));
    assertEquals(0, state.getNumGems());

    final boolean undone = controller.processUndo();

    assertTrue(undone);
    assertSame(player, TestFixtures.entityAt(board, 1, 1));
    assertTrue(TestFixtures.entityAt(board, 1, 2) instanceof Gem);
    assertTrue(TestFixtures.entityAt(board, 1, 3) instanceof ExtraLife);
    assertNull(TestFixtures.entityAt(board, 1, 5));
    assertEquals(2, state.getNumLives());
    assertEquals(1, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(1, state.getMoveStack().getPopCount());
    assertEquals(1, state.getNumGems());
  }

  @Test
  void processUndoRestoresMovesInLifoOrder()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "WWWWW",
        "WP..W",
        "W...W",
        "WWWWW");
    final GameState state = TestFixtures.state(board, 3);
    final GameController controller = TestFixtures.controller(state);
    final Player player = board.getPlayer();

    final MoveResult first = controller.processMove(Direction.RIGHT);
    assertTrue(first instanceof Alive);
    TestFixtures.assertPosition(1, 3, first.getNewPosition());
    assertSame(player, TestFixtures.entityAt(board, 1, 3));

    final MoveResult second = controller.processMove(Direction.DOWN);
    assertTrue(second instanceof Alive);
    TestFixtures.assertPosition(2, 3, second.getNewPosition());
    assertSame(player, TestFixtures.entityAt(board, 2, 3));

    assertEquals(2, state.getNumMoves());
    assertEquals(2, state.getMoveStack().getMoves().size());

    assertTrue(controller.processUndo());
    assertSame(player, TestFixtures.entityAt(board, 1, 3));
    assertNull(TestFixtures.entityAt(board, 2, 3));
    assertEquals(1, state.getMoveStack().getPopCount());
    assertEquals(1, state.getMoveStack().getMoves().size());
    assertEquals(2, state.getNumMoves());

    assertTrue(controller.processUndo());
    assertSame(player, TestFixtures.entityAt(board, 1, 1));
    assertNull(TestFixtures.entityAt(board, 1, 3));
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(2, state.getMoveStack().getPopCount());
    assertEquals(2, state.getNumMoves());
  }
}
