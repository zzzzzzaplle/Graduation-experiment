package edu.pa21;

import static edu.pa21.Pa21TestSupport.assertPosition;
import static edu.pa21.Pa21TestSupport.board;
import static edu.pa21.Pa21TestSupport.cellHolds;
import static edu.pa21.Pa21TestSupport.controller;
import static edu.pa21.Pa21TestSupport.state;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GameControllerTest
{
  @Test
  void processMoveInvalidLeavesCountersLivesAndStackUnchanged()
  {
    GameState state = state(board("PW."), 3, 0);
    GameController controller = controller(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Invalid);
    assertPosition(0, 0, result.getNewPosition());
    assertEquals(0, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(3, state.getNumLives());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertTrue(cellHolds(state.getGameBoard(), 0, 0, Player.class));
  }

  @Test
  void processMoveAliveUpdatesBoardCountersPushesMoveAndMayWin()
  {
    GameState state = state(board("PG.W"), 2, 1);
    GameController controller = controller(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertPosition(0, 2, result.getNewPosition());
    assertEquals(1, alive.getCollectedGems().size());
    assertPosition(0, 1, alive.getCollectedGems().get(0));
    assertEquals(1, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(2, state.getNumLives());
    assertEquals(1, state.getMoveStack().getMoves().size());
    assertSame(result, state.getMoveStack().peek());
    assertTrue(cellHolds(state.getGameBoard(), 0, 2, Player.class));
    assertFalse(cellHolds(state.getGameBoard(), 0, 1, Gem.class));
    assertTrue(state.hasWon());
  }

  @Test
  void processMoveAliveGrantsOneLifePerExtraLifeInFiniteMode()
  {
    GameState state = state(board("PL.W"), 2, 0);
    GameController controller = controller(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertEquals(1, alive.getCollectedExtraLives().size());
    assertPosition(0, 1, alive.getCollectedExtraLives().get(0));
    assertEquals(1, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(3, state.getNumLives());
    assertEquals(1, state.getMoveStack().getMoves().size());
    assertFalse(cellHolds(state.getGameBoard(), 0, 1, ExtraLife.class));
  }

  @Test
  void processMoveAliveInUnlimitedLivesDoesNotChangeLives()
  {
    GameState state = state(board("PL.W"), -1, 0);
    GameController controller = controller(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    assertEquals(1, state.getNumMoves());
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());
    assertEquals(Integer.MAX_VALUE, state.getnumLives());
    assertEquals(1, state.getMoveStack().getMoves().size());
  }

  @Test
  void processMoveDeadUpdatesCountersLivesAndDoesNotPush()
  {
    GameState state = state(board("PGM.W"), 2, 1);
    GameController controller = controller(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Dead);
    Dead dead = (Dead) result;
    assertPosition(0, 0, result.getNewPosition());
    assertPosition(0, 2, dead.getMinePosition());
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertEquals(1, state.getNumLives());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertTrue(cellHolds(state.getGameBoard(), 0, 0, Player.class));
    assertTrue(cellHolds(state.getGameBoard(), 0, 1, Gem.class));
    assertTrue(cellHolds(state.getGameBoard(), 0, 2, Mine.class));
    assertFalse(state.hasLost());
  }

  @Test
  void processMoveDeadWithLastLifeMakesPlayerLose()
  {
    GameState state = state(board("PM."), 1, 0);
    GameController controller = controller(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Dead);
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertEquals(0, state.getNumLives());
    assertTrue(state.hasLost());
    assertTrue(state.getMoveStack().isEmpty());
  }

  @Test
  void processMoveDeadInUnlimitedLivesDoesNotChangeLivesOrLose()
  {
    GameState state = state(board("PM."), -1, 0);
    GameController controller = controller(state);

    MoveResult result = controller.processMove(Direction.RIGHT);

    assertTrue(result instanceof Dead);
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertEquals(-1, state.getNumLives());
    assertFalse(state.hasLost());
    assertTrue(state.getMoveStack().isEmpty());
  }

  @Test
  void processUndoReturnsFalseWhenStackIsEmptyAndChangesNothing()
  {
    GameState state = state(board("P.W"), 3, 0);
    GameController controller = controller(state);

    boolean undone = controller.processUndo();

    assertFalse(undone);
    assertEquals(0, state.getNumMoves());
    assertEquals(3, state.getNumLives());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertTrue(cellHolds(state.getGameBoard(), 0, 0, Player.class));
  }

  @Test
  void processUndoAfterAliveWithExtraLifeRestoresBoardAndReversesGain()
  {
    GameState state = state(board("PL.W"), 2, 0);
    GameController controller = controller(state);
    MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    assertEquals(3, state.getNumLives());

    boolean undone = controller.processUndo();

    assertTrue(undone);
    assertEquals(1, state.getMoveStack().getPopCount());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(2, state.getNumLives());
    assertEquals(1, state.getNumMoves());
    Player player = state.getGameBoard().getPlayer();
    assertPosition(0, 0, player.getOwner().getPosition());
    assertTrue(cellHolds(state.getGameBoard(), 0, 0, Player.class));
    assertTrue(cellHolds(state.getGameBoard(), 0, 1, ExtraLife.class));
    assertNull(((EntityCell) state.getGameBoard().getBoard()[0][2]).getEntity());
  }

  @Test
  void processUndoAfterAliveWithGemRestoresGemAndKeepsLives()
  {
    GameState state = state(board("PG.W"), 3, 1);
    GameController controller = controller(state);
    MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    assertTrue(state.hasWon());

    boolean undone = controller.processUndo();

    assertTrue(undone);
    assertEquals(1, state.getMoveStack().getPopCount());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(3, state.getNumLives());
    assertEquals(1, state.getNumMoves());
    assertTrue(cellHolds(state.getGameBoard(), 0, 0, Player.class));
    assertTrue(cellHolds(state.getGameBoard(), 0, 1, Gem.class));
    assertNull(((EntityCell) state.getGameBoard().getBoard()[0][2]).getEntity());
    assertFalse(state.hasWon());
  }

  @Test
  void processUndoInUnlimitedLivesDoesNotAlterRawLives()
  {
    GameState state = state(board("PL.W"), -1, 0);
    GameController controller = controller(state);
    MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);

    boolean undone = controller.processUndo();

    assertTrue(undone);
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());
    assertEquals(Integer.MAX_VALUE, state.getnumLives());
    assertEquals(1, state.getMoveStack().getPopCount());
    assertTrue(cellHolds(state.getGameBoard(), 0, 1, ExtraLife.class));
  }

  @Test
  void processUndoPopsAliveMovesInLifoOrder()
  {
    GameState state = state(board("P.W"), 3, 0);
    GameController controller = controller(state);

    MoveResult first = controller.processMove(Direction.RIGHT);
    MoveResult second = controller.processMove(Direction.LEFT);
    assertTrue(first instanceof Alive);
    assertTrue(second instanceof Alive);
    assertEquals(2, state.getNumMoves());
    assertEquals(2, state.getMoveStack().getMoves().size());

    assertTrue(controller.processUndo());
    Player player = state.getGameBoard().getPlayer();
    assertPosition(0, 1, player.getOwner().getPosition());
    assertEquals(1, state.getMoveStack().getPopCount());
    assertEquals(2, state.getNumMoves());

    assertTrue(controller.processUndo());
    assertPosition(0, 0, player.getOwner().getPosition());
    assertEquals(2, state.getMoveStack().getPopCount());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(2, state.getNumMoves());

    assertFalse(controller.processUndo());
  }
}
