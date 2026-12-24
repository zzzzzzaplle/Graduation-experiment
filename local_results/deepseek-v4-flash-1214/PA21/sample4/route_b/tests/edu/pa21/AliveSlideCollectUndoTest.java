package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class AliveSlideCollectUndoTest
{
  @Test
  public void aliveSlideCollectsGemsAndUndoRestoresThem()
  {
    final GameState state = ScenarioTestSupport.loadState(3,
        "WWWWW",
        "WPG.G",
        "WWWWW");
    assertEquals(2, state.getInitialNumOfGems());
    final GameController controller = ScenarioTestSupport.controllerFor(state);

    final MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    final Alive alive = (Alive) result;

    ScenarioTestSupport.assertPosition(1, 1, alive.getOrigPosition());
    ScenarioTestSupport.assertPosition(1, 4, alive.getNewPosition());
    assertEquals(2, alive.getCollectedGems().size());
    ScenarioTestSupport.assertPosition(1, 2, alive.getCollectedGems().get(0));
    ScenarioTestSupport.assertPosition(1, 4, alive.getCollectedGems().get(1));
    assertTrue(alive.getCollectedExtraLives().isEmpty());

    assertEquals(0, state.getNumGems());
    assertEquals(0, state.getGameBoard().getNumGems());
    assertTrue(state.hasWon());
    assertEquals(null, ScenarioTestSupport.entityAt(state, 1, 1));
    assertSame(state.getGameBoard().getPlayer(), ScenarioTestSupport.entityAt(state, 1, 4));
    assertEquals(1, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(3, state.getNumLives());
    assertEquals(1, state.getMoveStack().getMoves().size());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertEquals(34, state.getScore());

    assertTrue(controller.processUndo());
    assertEquals(1, state.getMoveStack().getPopCount());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(1, state.getNumMoves());
    assertSame(state.getGameBoard().getPlayer(), ScenarioTestSupport.entityAt(state, 1, 1));
    assertTrue(ScenarioTestSupport.entityAt(state, 1, 2) instanceof Gem);
    assertTrue(ScenarioTestSupport.entityAt(state, 1, 4) instanceof Gem);
    ScenarioTestSupport.assertPosition(1, 1, ((EntityCell) state.getGameBoard().getPlayer().getOwner()).getPosition());
    assertEquals(2, state.getNumGems());
    assertFalse(state.hasWon());
    assertEquals(12, state.getScore());

    assertFalse(controller.processUndo());
    assertEquals(1, state.getMoveStack().getPopCount());
  }
}
