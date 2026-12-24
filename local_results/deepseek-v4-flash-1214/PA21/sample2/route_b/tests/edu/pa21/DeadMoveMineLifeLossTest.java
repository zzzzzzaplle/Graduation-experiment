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

class DeadMoveMineLifeLossTest
{
  @Test
  void deadMoveOnMineLeavesBoardUnchangedAndConsumesLife()
  {
    GameState state = newState(2,
        "WWWWW",
        "WPMGW",
        "WWWWW");
    GameBoard board = state.getGameBoard();
    GameController controller = newController(state);
    Player player = board.getPlayer();

    MoveResult result = controller.processMove(Direction.RIGHT);
    assertInstanceOf(Dead.class, result);
    Dead dead = (Dead) result;
    assertPos(dead.getOrigPosition(), 1, 1);
    assertPos(dead.getMinePosition(), 1, 2);

    assertSame(player, TestSupport.entityCellAt(board, 1, 1).getEntity());
    assertCellHasEntity(board, 1, 2, Mine.class);
    assertCellHasEntity(board, 1, 3, Gem.class);
    assertEquals(1, state.getNumGems());
    assertFalse(state.hasWon());
    assertFalse(state.hasLost());

    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertEquals(1, state.getNumLives());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertEquals(15 + 0 - 1 - 0 - 4, state.getScore());

    assertFalse(controller.processUndo());
    assertEquals(0, state.getMoveStack().getPopCount());

    MoveResult second = controller.processMove(Direction.RIGHT);
    assertInstanceOf(Dead.class, second);
    assertEquals(2, state.getNumMoves());
    assertEquals(2, state.getNumDeaths());
    assertEquals(0, state.getNumLives());
    assertTrue(state.hasLost());
    assertTrue(state.getMoveStack().isEmpty());
    assertSame(player, TestSupport.entityCellAt(board, 1, 1).getEntity());
    assertCellHasEntity(board, 1, 2, Mine.class);
    assertCellHasEntity(board, 1, 3, Gem.class);
    assertEquals(15 + 0 - 2 - 0 - 8, state.getScore());
  }
}
