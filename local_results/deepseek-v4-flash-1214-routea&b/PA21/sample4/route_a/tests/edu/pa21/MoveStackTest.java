package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MoveStackTest
{
  @Test
  void isEmptyIsTrueForNewStackAndFalseAfterPush()
  {
    final MoveStack stack = Pa21Factory.eINSTANCE.createMoveStack();
    final Alive move = Pa21Factory.eINSTANCE.createAlive();

    assertTrue(stack.isEmpty());

    stack.push(move);

    assertFalse(stack.isEmpty());
    assertEquals(1, stack.getMoves().size());
    assertEquals(0, stack.getPopCount());
  }

  @Test
  void pushAddsMoveOnTopWithoutChangingPopCount()
  {
    final MoveStack stack = Pa21Factory.eINSTANCE.createMoveStack();
    final Alive first = Pa21Factory.eINSTANCE.createAlive();
    final Invalid second = Pa21Factory.eINSTANCE.createInvalid();

    stack.push(first);
    assertSame(first, stack.peek());
    stack.push(second);

    assertSame(second, stack.peek());
    assertEquals(2, stack.getMoves().size());
    assertSame(first, stack.getMoves().get(0));
    assertSame(second, stack.getMoves().get(1));
    assertEquals(0, stack.getPopCount());
  }

  @Test
  void peekReturnsTopWithoutChangingStack()
  {
    final MoveStack stack = Pa21Factory.eINSTANCE.createMoveStack();
    final Alive move = Pa21Factory.eINSTANCE.createAlive();
    stack.push(move);

    final MoveResult result = stack.peek();

    assertSame(move, result);
    assertEquals(1, stack.getMoves().size());
    assertEquals(0, stack.getPopCount());
    assertFalse(stack.isEmpty());
  }

  @Test
  void popRemovesTopAndIncrementsPopCount()
  {
    final MoveStack stack = Pa21Factory.eINSTANCE.createMoveStack();
    final Alive first = Pa21Factory.eINSTANCE.createAlive();
    final Alive second = Pa21Factory.eINSTANCE.createAlive();
    stack.push(first);
    stack.push(second);

    final MoveResult popped1 = stack.pop();

    assertSame(second, popped1);
    assertEquals(1, stack.getMoves().size());
    assertEquals(1, stack.getPopCount());
    assertSame(first, stack.peek());

    final MoveResult popped2 = stack.pop();

    assertSame(first, popped2);
    assertEquals(0, stack.getMoves().size());
    assertEquals(2, stack.getPopCount());
    assertTrue(stack.isEmpty());
  }

  @Test
  void pushAfterPopDoesNotResetPopCount()
  {
    final MoveStack stack = Pa21Factory.eINSTANCE.createMoveStack();
    final Alive first = Pa21Factory.eINSTANCE.createAlive();
    final Alive second = Pa21Factory.eINSTANCE.createAlive();
    stack.push(first);
    stack.pop();

    stack.push(second);

    assertEquals(1, stack.getPopCount());
    assertEquals(1, stack.getMoves().size());
    assertSame(second, stack.peek());
  }
}
