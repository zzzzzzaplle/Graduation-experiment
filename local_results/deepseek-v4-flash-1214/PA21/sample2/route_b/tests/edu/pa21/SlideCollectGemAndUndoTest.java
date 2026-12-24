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

class SlideCollectGemAndUndoTest
{
  @Test
  void slideCollectsGemWinsAndUndoRestoresBoard()
  {
    GameState state = newState(3,
        "WWWWW",
        "WP.G.",
        "WWWWW");
    GameBoard board = state.getGameBoard();
    GameController controller = newController(state);

    assertEquals(1, state.getNumGems());
    assertFalse(state.hasWon());
    assertEquals(15, state.getScore());

    MoveResult result = controller.processMove(Direction.RIGHT);
    assertInstanceOf(Alive.class, result);
    Alive alive = (Alive) result;
    assertPos(alive.getOrigPosition(), 1, 1);
    assertPos(alive.getNewPosition(), 1, 4);
    assertEquals(1, alive.getCollectedGems().size());
    assertPos(alive.getCollectedGems().get(0), 1, 3);
    assertTrue(alive.getCollectedExtraLives().isEmpty());

    Player player = board.getPlayer();
    assertSame(player, TestSupport.entityCellAt(board, 1, 4).getEntity());
    assertCellEmpty(board, 1, 1);
    assertCellEmpty(board, 1, 3);

    assertEquals(1, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(3, state.getNumLives());
    assertEquals(1, state.getMoveStack().getMoves().size());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertEquals(0, state.getNumGems());
    assertTrue(state.hasWon());
    assertFalse(state.hasLost());
    assertEquals(24, state.getScore());

    assertTrue(controller.processUndo());

    assertSame(player, TestSupport.entityCellAt(board, 1, 1).getEntity());
    assertCellEmpty(board, 1, 4);
    assertCellHasEntity(board, 1, 3, Gem.class);

    assertEquals(1, state.getNumMoves());
    assertEquals(3, state.getNumLives());
    assertEquals(1, state.getMoveStack().getPopCount());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(1, state.getNumGems());
    assertFalse(state.hasWon());
    assertEquals(12, state.getScore());

    assertFalse(controller.processUndo());
    assertEquals(1, state.getMoveStack().getPopCount());
    assertSame(player, TestSupport.entityCellAt(board, 1, 1).getEntity());
    assertCellHasEntity(board, 1, 3, Gem.class);
  }
}
