package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MoveStackOperationsTest {

  @Test
  void test17_move_stack_operations_01() {
    final MoveStack stack = Pa21Factory.eINSTANCE.createMoveStack();
    final Alive firstMove = Fixtures.aliveMove();
    final Alive secondMove = Pa21Factory.eINSTANCE.createAlive();
    secondMove.setOrigPosition(Fixtures.pos(1, 0));
    secondMove.setNewPosition(Fixtures.pos(1, 2));

    stack.push(firstMove);
    assertEquals(1, stack.getMoves().size());

    stack.push(secondMove);
    assertEquals(2, stack.getMoves().size());
    assertSame(secondMove, stack.getMoves().get(1));
    assertEquals(0, stack.getPopCount());

    final MoveResult peeked = stack.peek();
    assertSame(secondMove, peeked);
    assertEquals(2, stack.getMoves().size());
    assertEquals(0, stack.getPopCount());

    final MoveResult popped = stack.pop();
    assertSame(secondMove, popped);
    assertEquals(1, stack.getPopCount());
    assertEquals(1, stack.getMoves().size());
    assertSame(firstMove, stack.peek());
  }

  @Test
  void test17_move_stack_operations_02() {
    final MoveStack stack = Pa21Factory.eINSTANCE.createMoveStack();
    final Alive aliveMove = Fixtures.aliveMove();

    assertTrue(stack.isEmpty());

    stack.push(aliveMove);
    assertEquals(1, stack.getMoves().size());
    assertSame(aliveMove, stack.getMoves().get(0));
    assertEquals(0, stack.getPopCount());

    final MoveResult peeked = stack.peek();
    assertSame(aliveMove, peeked);
    assertEquals(1, stack.getMoves().size());
    assertEquals(0, stack.getPopCount());

    final MoveResult popped = stack.pop();
    assertSame(aliveMove, popped);
    assertEquals(1, stack.getPopCount());
    assertEquals(0, stack.getMoves().size());
    assertTrue(stack.isEmpty());
  }
}
