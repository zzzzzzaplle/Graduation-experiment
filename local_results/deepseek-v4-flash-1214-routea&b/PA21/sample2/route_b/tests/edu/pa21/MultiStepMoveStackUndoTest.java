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

class MultiStepMoveStackUndoTest
{
  private static final String[] ROWS = {
      "WWWWW",
      "WP.G.",
      "WWWW.",
      "WWW.G",
      "WWWW."
  };

  @Test
  void twoMovesThenUndoTwiceRestoresGemsAndPositions()
  {
    GameState state = newState(2, ROWS);
    GameBoard board = state.getGameBoard();
    GameController controller = newController(state);
    MoveStack stack = state.getMoveStack();
    Player player = board.getPlayer();

    assertEquals(2, state.getNumGems());
    assertEquals(25, state.getScore());

    MoveResult r1 = controller.processMove(Direction.RIGHT);
    assertInstanceOf(Alive.class, r1);
    Alive a1 = (Alive) r1;
    assertPos(a1.getOrigPosition(), 1, 1);
    assertPos(a1.getNewPosition(), 1, 4);
    assertEquals(1, a1.getCollectedGems().size());
    assertPos(a1.getCollectedGems().get(0), 1, 3);
    assertSame(player, TestSupport.entityCellAt(board, 1, 4).getEntity());
    assertCellEmpty(board, 1, 3);
    assertEquals(1, state.getNumMoves());
    assertEquals(1, stack.getMoves().size());
    assertEquals(1, state.getNumGems());
    assertFalse(state.hasWon());
    assertEquals(25 + 10 - 1, state.getScore());

    MoveResult r2 = controller.processMove(Direction.DOWN);
    assertInstanceOf(Alive.class, r2);
    Alive a2 = (Alive) r2;
    assertPos(a2.getOrigPosition(), 1, 4);
    assertPos(a2.getNewPosition(), 4, 4);
    assertEquals(1, a2.getCollectedGems().size());
    assertPos(a2.getCollectedGems().get(0), 3, 4);
    assertSame(player, TestSupport.entityCellAt(board, 4, 4).getEntity());
    assertCellEmpty(board, 3, 4);
    assertEquals(2, state.getNumMoves());
    assertEquals(2, stack.getMoves().size());
    assertEquals(0, state.getNumGems());
    assertTrue(state.hasWon());
    assertEquals(25 + 20 - 2, state.getScore());

    assertSame(r2, stack.peek());
    assertEquals(2, stack.getMoves().size());
    assertEquals(0, stack.getPopCount());

    assertTrue(controller.processUndo());
    assertSame(player, TestSupport.entityCellAt(board, 1, 4).getEntity());
    assertCellEmpty(board, 4, 4);
    assertCellHasEntity(board, 3, 4, Gem.class);
    assertCellEmpty(board, 1, 3);
    assertEquals(1, stack.getPopCount());
    assertEquals(1, stack.getMoves().size());
    assertEquals(2, state.getNumMoves());
    assertEquals(1, state.getNumGems());
    assertFalse(state.hasWon());
    assertEquals(25 + 10 - 2 - 2, state.getScore());

    assertTrue(controller.processUndo());
    assertSame(player, TestSupport.entityCellAt(board, 1, 1).getEntity());
    assertCellEmpty(board, 1, 4);
    assertCellHasEntity(board, 1, 3, Gem.class);
    assertCellHasEntity(board, 3, 4, Gem.class);
    assertEquals(2, stack.getPopCount());
    assertTrue(stack.isEmpty());
    assertEquals(2, state.getNumMoves());
    assertEquals(2, state.getNumGems());
    assertFalse(state.hasWon());
    assertEquals(25 - 2 - 4, state.getScore());

    assertFalse(controller.processUndo());
    assertEquals(2, stack.getPopCount());
    assertTrue(stack.isEmpty());
    assertSame(player, TestSupport.entityCellAt(board, 1, 1).getEntity());
  }

  @Test
  void moveStackPushPeekPopSemantics()
  {
    MoveStack stack = Pa21Factory.eINSTANCE.createMoveStack();
    Alive a1 = Pa21Factory.eINSTANCE.createAlive();
    a1.setNewPosition(TestSupport.position(0, 1));
    Alive a2 = Pa21Factory.eINSTANCE.createAlive();
    a2.setNewPosition(TestSupport.position(0, 2));

    assertTrue(stack.isEmpty());
    assertEquals(0, stack.getPopCount());

    stack.push(a1);
    assertFalse(stack.isEmpty());
    assertEquals(1, stack.getMoves().size());
    assertSame(a1, stack.peek());
    assertEquals(0, stack.getPopCount());

    stack.push(a2);
    assertEquals(2, stack.getMoves().size());
    assertSame(a2, stack.peek());
    assertEquals(0, stack.getPopCount());

    assertSame(a2, stack.pop());
    assertEquals(1, stack.getMoves().size());
    assertEquals(1, stack.getPopCount());

    assertSame(a1, stack.pop());
    assertTrue(stack.isEmpty());
    assertEquals(2, stack.getPopCount());
  }
}
