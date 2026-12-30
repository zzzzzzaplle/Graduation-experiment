package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class StopCellExtraLifeUndoTest
{
  @Test
  public void aliveMoveStopsOnStopCellCollectsExtraLifeAndUndoReversesIt()
  {
    final GameState state = ScenarioTestSupport.loadState(2,
        "WWWWW",
        "WPL.S",
        "WWWWW");
    final GameController controller = ScenarioTestSupport.controllerFor(state);

    final MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    final Alive alive = (Alive) result;

    ScenarioTestSupport.assertPosition(1, 1, alive.getOrigPosition());
    ScenarioTestSupport.assertPosition(1, 4, alive.getNewPosition());
    assertEquals(1, alive.getCollectedExtraLives().size());
    ScenarioTestSupport.assertPosition(1, 2, alive.getCollectedExtraLives().get(0));
    assertTrue(alive.getCollectedGems().isEmpty());

    assertNull(ScenarioTestSupport.entityAt(state, 1, 1));
    assertNull(ScenarioTestSupport.entityAt(state, 1, 2));
    assertTrue(state.getGameBoard().getCell1(1, 4) instanceof StopCell);
    assertSame(state.getGameBoard().getPlayer(), ScenarioTestSupport.entityAt(state, 1, 4));
    assertSame(state.getGameBoard().getCell1(1, 4), state.getGameBoard().getPlayer().getOwner());
    assertEquals(3, state.getNumLives());
    assertEquals(3, state.getnumLives());
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getMoveStack().getMoves().size());
    assertEquals(14, state.getScore());

    assertTrue(controller.processUndo());
    assertSame(state.getGameBoard().getPlayer(), ScenarioTestSupport.entityAt(state, 1, 1));
    assertSame(state.getGameBoard().getCell1(1, 1), state.getGameBoard().getPlayer().getOwner());
    assertTrue(ScenarioTestSupport.entityAt(state, 1, 2) instanceof ExtraLife);
    assertNull(ScenarioTestSupport.entityAt(state, 1, 4));
    assertEquals(2, state.getNumLives());
    assertEquals(2, state.getnumLives());
    assertEquals(1, state.getNumMoves());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(1, state.getMoveStack().getPopCount());
    assertEquals(12, state.getScore());
  }
}
