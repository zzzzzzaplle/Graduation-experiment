package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class InvalidMoveTest
{
  @Test
  public void invalidWallBlockedMovesDoNotChangeState()
  {
    final GameState state = ScenarioTestSupport.loadState(3,
        "WWWWW",
        "WWPWW",
        "WWWWW",
        "WWGWW",
        "WWWWW");
    final GameController controller = ScenarioTestSupport.controllerFor(state);

    for (final Direction direction : Direction.VALUES)
    {
      final MoveResult result = controller.processMove(direction);
      assertTrue(result instanceof Invalid);
      ScenarioTestSupport.assertPosition(1, 2, result.getNewPosition());
      assertSame(state.getGameBoard().getPlayer(), ScenarioTestSupport.entityAt(state, 1, 2));
      assertTrue(ScenarioTestSupport.entityAt(state, 3, 2) instanceof Gem);
    }

    assertEquals(0, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(3, state.getNumLives());
    assertEquals(1, state.getNumGems());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertEquals(25, state.getScore());
  }

  @Test
  public void invalidBoundaryBlockedMovesDoNotChangeState()
  {
    final GameState state = ScenarioTestSupport.loadState(3, "P");
    final GameController controller = ScenarioTestSupport.controllerFor(state);

    for (final Direction direction : Direction.VALUES)
    {
      final MoveResult result = controller.processMove(direction);
      assertTrue(result instanceof Invalid);
      ScenarioTestSupport.assertPosition(0, 0, result.getNewPosition());
      assertSame(state.getGameBoard().getPlayer(), ScenarioTestSupport.entityAt(state, 0, 0));
    }

    assertEquals(0, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(3, state.getNumLives());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(1, state.getScore());
  }
}
