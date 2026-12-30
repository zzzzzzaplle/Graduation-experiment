package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class UnlimitedLivesTest
{
  @Test
  public void unlimitedLivesAreReportedAndPreservedAcrossDeath()
  {
    final GameState state = ScenarioTestSupport.loadState(-1,
        "WWWWW",
        "WP..M",
        "WWWWW");
    assertTrue(state.hasUnlimitedLives());
    assertEquals(-1, state.getNumLives());
    assertEquals(Integer.MAX_VALUE, state.getnumLives());
    assertFalse(state.hasLost());

    assertEquals(-1, state.decreaseNumLives(1));
    assertEquals(-1, state.increaseNumLives(3));
    assertEquals(-1, state.decrementNumLives());
    assertTrue(state.hasUnlimitedLives());

    final GameController controller = ScenarioTestSupport.controllerFor(state);
    final MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Dead);

    assertEquals(-1, state.getNumLives());
    assertEquals(Integer.MAX_VALUE, state.getnumLives());
    assertTrue(state.hasUnlimitedLives());
    assertFalse(state.hasLost());
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(10, state.getScore());
  }

  @Test
  public void unlimitedLivesArePreservedAcrossExtraLifeAndUndo()
  {
    final GameState state = ScenarioTestSupport.loadState(-1,
        "WWWWW",
        "WPL.W",
        "WWWWW");
    final GameController controller = ScenarioTestSupport.controllerFor(state);

    final MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    final Alive alive = (Alive) result;
    ScenarioTestSupport.assertPosition(1, 3, alive.getNewPosition());
    assertEquals(1, alive.getCollectedExtraLives().size());
    ScenarioTestSupport.assertPosition(1, 2, alive.getCollectedExtraLives().get(0));

    assertEquals(-1, state.getNumLives());
    assertEquals(Integer.MAX_VALUE, state.getnumLives());
    assertFalse(state.hasLost());
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getMoveStack().getMoves().size());
    assertEquals(14, state.getScore());

    assertTrue(controller.processUndo());
    assertEquals(-1, state.getNumLives());
    assertEquals(Integer.MAX_VALUE, state.getnumLives());
    assertTrue(state.hasUnlimitedLives());
    assertTrue(ScenarioTestSupport.entityAt(state, 1, 2) instanceof ExtraLife);
    assertSame(state.getGameBoard().getPlayer(), ScenarioTestSupport.entityAt(state, 1, 1));
    assertEquals(1, state.getMoveStack().getPopCount());
    assertEquals(12, state.getScore());
  }
}
