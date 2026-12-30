package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class MultiMoveUndoLifoTest
{
  @Test
  public void aliveMovesArePushedInvalidIgnoredAndUndoPopsLifo()
  {
    final GameState state = ScenarioTestSupport.loadState(3,
        "WWWWW",
        "WPG.W",
        "WWWWW");
    assertEquals(1, state.getInitialNumOfGems());
    final GameController controller = ScenarioTestSupport.controllerFor(state);

    final MoveResult first = controller.processMove(Direction.RIGHT);
    assertTrue(first instanceof Alive);
    final Alive alive1 = (Alive) first;
    ScenarioTestSupport.assertPosition(1, 1, alive1.getOrigPosition());
    ScenarioTestSupport.assertPosition(1, 3, alive1.getNewPosition());
    assertEquals(1, alive1.getCollectedGems().size());
    ScenarioTestSupport.assertPosition(1, 2, alive1.getCollectedGems().get(0));
    assertEquals(1, state.getNumMoves());
    assertEquals(0, state.getNumGems());
    assertTrue(state.hasWon());
    assertEquals(1, state.getMoveStack().getMoves().size());
    assertEquals(24, state.getScore());

    final MoveResult second = controller.processMove(Direction.LEFT);
    assertTrue(second instanceof Alive);
    final Alive alive2 = (Alive) second;
    ScenarioTestSupport.assertPosition(1, 3, alive2.getOrigPosition());
    ScenarioTestSupport.assertPosition(1, 1, alive2.getNewPosition());
    assertTrue(alive2.getCollectedGems().isEmpty());
    assertEquals(2, state.getNumMoves());
    assertEquals(2, state.getMoveStack().getMoves().size());
    assertEquals(23, state.getScore());

    final MoveResult third = controller.processMove(Direction.UP);
    assertTrue(third instanceof Invalid);
    assertEquals(2, state.getNumMoves());
    assertEquals(2, state.getMoveStack().getMoves().size());
    assertEquals(23, state.getScore());

    assertTrue(controller.processUndo());
    assertSame(state.getGameBoard().getPlayer(), ScenarioTestSupport.entityAt(state, 1, 3));
    assertNull(ScenarioTestSupport.entityAt(state, 1, 1));
    assertEquals(1, state.getMoveStack().getMoves().size());
    assertEquals(1, state.getMoveStack().getPopCount());
    assertEquals(2, state.getNumMoves());
    assertEquals(0, state.getNumGems());
    assertEquals(21, state.getScore());

    assertTrue(controller.processUndo());
    assertSame(state.getGameBoard().getPlayer(), ScenarioTestSupport.entityAt(state, 1, 1));
    assertTrue(ScenarioTestSupport.entityAt(state, 1, 2) instanceof Gem);
    assertEquals(1, state.getNumGems());
    assertFalse(state.hasWon());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(2, state.getMoveStack().getPopCount());
    assertEquals(2, state.getNumMoves());
    assertEquals(9, state.getScore());

    assertFalse(controller.processUndo());
    assertEquals(2, state.getMoveStack().getPopCount());
  }
}
