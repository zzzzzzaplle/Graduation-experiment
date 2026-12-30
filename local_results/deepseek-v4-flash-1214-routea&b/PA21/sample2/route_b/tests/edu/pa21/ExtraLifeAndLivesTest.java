package edu.pa21;

import static edu.pa21.TestSupport.assertCellEmpty;
import static edu.pa21.TestSupport.assertCellHasEntity;
import static edu.pa21.TestSupport.assertPos;
import static edu.pa21.TestSupport.newController;
import static edu.pa21.TestSupport.newState;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ExtraLifeAndLivesTest
{
  private static final String[] ROWS = {
      "WWWWW",
      "WPLG.",
      "WWWWW"
  };

  @Test
  void finiteLivesExtraLifeIsGainedOnMoveAndReversedOnUndo()
  {
    GameState state = newState(2, ROWS);
    GameBoard board = state.getGameBoard();
    GameController controller = newController(state);
    Player player = board.getPlayer();

    assertEquals(2, state.getnumLives());
    assertFalse(state.hasUnlimitedLives());

    MoveResult result = controller.processMove(Direction.RIGHT);
    assertInstanceOf(Alive.class, result);
    Alive alive = (Alive) result;
    assertPos(alive.getOrigPosition(), 1, 1);
    assertPos(alive.getNewPosition(), 1, 4);
    assertEquals(1, alive.getCollectedExtraLives().size());
    assertPos(alive.getCollectedExtraLives().get(0), 1, 2);
    assertEquals(1, alive.getCollectedGems().size());
    assertPos(alive.getCollectedGems().get(0), 1, 3);

    assertSame(player, TestSupport.entityCellAt(board, 1, 4).getEntity());
    assertCellEmpty(board, 1, 2);
    assertCellEmpty(board, 1, 3);
    assertEquals(3, state.getNumLives());
    assertEquals(3, state.getnumLives());
    assertEquals(1, state.getNumMoves());
    assertEquals(0, state.getNumGems());
    assertTrue(state.hasWon());
    assertEquals(15 + 10 - 1, state.getScore());

    assertTrue(controller.processUndo());

    assertSame(player, TestSupport.entityCellAt(board, 1, 1).getEntity());
    assertCellHasEntity(board, 1, 2, ExtraLife.class);
    assertCellHasEntity(board, 1, 3, Gem.class);
    assertCellEmpty(board, 1, 4);
    assertEquals(2, state.getNumLives());
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getMoveStack().getPopCount());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(1, state.getNumGems());
    assertFalse(state.hasWon());
    assertEquals(15 - 1 - 2, state.getScore());
  }

  @Test
  void unlimitedLivesModeIgnoresGainsLossesAndExtraLives()
  {
    GameState state = newState(-1, ROWS);
    GameController controller = newController(state);
    GameBoard board = state.getGameBoard();

    assertTrue(state.hasUnlimitedLives());
    assertEquals(-1, state.getNumLives());
    assertEquals(Integer.MAX_VALUE, state.getnumLives());
    assertFalse(state.hasLost());

    assertEquals(-1, state.increaseNumLives(5));
    assertEquals(-1, state.decreaseNumLives(2));
    assertEquals(-1, state.decrementNumLives());
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());

    MoveResult result = controller.processMove(Direction.RIGHT);
    assertInstanceOf(Alive.class, result);
    assertEquals(1, state.getNumMoves());
    assertEquals(-1, state.getNumLives());
    assertEquals(Integer.MAX_VALUE, state.getnumLives());
    assertTrue(state.hasUnlimitedLives());
    assertFalse(state.hasLost());
    assertEquals(0, state.getNumGems());
    assertTrue(state.hasWon());
    assertEquals(15 + 10 - 1, state.getScore());

    assertTrue(controller.processUndo());
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());
    assertCellHasEntity(board, 1, 2, ExtraLife.class);
    assertCellHasEntity(board, 1, 3, Gem.class);
    assertEquals(1, state.getMoveStack().getPopCount());
  }

  @Test
  void finiteLifeArithmeticClampsAtZero()
  {
    GameState state = newState(2, ROWS);
    assertEquals(4, state.increaseNumLives(2));
    assertEquals(4, state.getNumLives());
    assertEquals(4, state.getnumLives());
    assertFalse(state.hasLost());

    assertEquals(0, state.decreaseNumLives(10));
    assertEquals(0, state.getNumLives());
    assertTrue(state.hasLost());

    state.setNumLives(3);
    assertEquals(2, state.decrementNumLives());
    assertEquals(2, state.getNumLives());
    assertFalse(state.hasLost());

    state.setNumLives(0);
    assertEquals(0, state.decrementNumLives());
    assertTrue(state.hasLost());
  }
}
