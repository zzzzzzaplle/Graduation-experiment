package edu.pa21;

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

class InvalidMoveUnchangedTest
{
  @Test
  void blockedMoveReturnsInvalidAndDoesNotChangeState()
  {
    GameState state = newState(3,
        "WWWWW",
        "WPWGW",
        "WWWWW");
    GameBoard board = state.getGameBoard();
    GameController controller = newController(state);
    Player player = board.getPlayer();

    MoveResult left = controller.processMove(Direction.LEFT);
    assertInstanceOf(Invalid.class, left);
    assertPos(left.getNewPosition(), 1, 1);

    MoveResult right = controller.processMove(Direction.RIGHT);
    assertInstanceOf(Invalid.class, right);
    assertPos(right.getNewPosition(), 1, 1);

    MoveResult up = controller.processMove(Direction.UP);
    assertInstanceOf(Invalid.class, up);
    assertPos(up.getNewPosition(), 1, 1);

    assertSame(player, TestSupport.entityCellAt(board, 1, 1).getEntity());
    assertCellHasEntity(board, 1, 3, Gem.class);
    assertEquals(1, state.getNumGems());
    assertEquals(0, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(3, state.getNumLives());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertEquals(15, state.getScore());
    assertFalse(state.hasWon());
    assertFalse(state.hasLost());

    assertFalse(controller.processUndo());
    assertEquals(0, state.getMoveStack().getPopCount());
  }
}
