package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class DeadMoveMineLivesTest
{
  @Test
  public void deadMoveHitsMineWithoutCollectingGemAndConsumesLives()
  {
    final GameState state = ScenarioTestSupport.loadState(2,
        "WWWWW",
        "WP.GM",
        "WWWWW");
    assertEquals(1, state.getInitialNumOfGems());
    final GameController controller = ScenarioTestSupport.controllerFor(state);

    final MoveResult first = controller.processMove(Direction.RIGHT);
    assertTrue(first instanceof Dead);
    final Dead dead = (Dead) first;
    ScenarioTestSupport.assertPosition(1, 1, dead.getNewPosition());
    ScenarioTestSupport.assertPosition(1, 1, dead.getOrigPosition());
    ScenarioTestSupport.assertPosition(1, 4, dead.getMinePosition());

    assertSame(state.getGameBoard().getPlayer(), ScenarioTestSupport.entityAt(state, 1, 1));
    assertTrue(ScenarioTestSupport.entityAt(state, 1, 3) instanceof Gem);
    assertTrue(ScenarioTestSupport.entityAt(state, 1, 4) instanceof Mine);
    assertEquals(1, state.getNumGems());
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertEquals(1, state.getNumLives());
    assertEquals(1, state.getnumLives());
    assertFalse(state.hasLost());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(10, state.getScore());

    final MoveResult second = controller.processMove(Direction.RIGHT);
    assertTrue(second instanceof Dead);
    assertEquals(2, state.getNumMoves());
    assertEquals(2, state.getNumDeaths());
    assertEquals(0, state.getNumLives());
    assertTrue(state.hasLost());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(5, state.getScore());

    assertFalse(controller.processUndo());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertEquals(0, state.getNumLives());
    assertSame(state.getGameBoard().getPlayer(), ScenarioTestSupport.entityAt(state, 1, 1));
    assertTrue(ScenarioTestSupport.entityAt(state, 1, 3) instanceof Gem);
  }
}
