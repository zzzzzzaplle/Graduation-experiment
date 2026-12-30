package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MoveStackTest
{
  private Alive aliveMove()
  {
    return Pa21Factory.eINSTANCE.createAlive();
  }

  @Test
  void isEmptyIsTrueForNewStack()
  {
    MoveStack stack = Pa21Factory.eINSTANCE.createMoveStack();

    assertTrue(stack.isEmpty());
    assertEquals(0, stack.getMoves().size());
  }

  @Test
  void pushAppendsMoveOnTopAndDoesNotChangePopCount()
  {
    MoveStack stack = Pa21Factory.eINSTANCE.createMoveStack();
    stack.setPopCount(2);
    Alive move = aliveMove();

    stack.push(move);

    assertFalse(stack.isEmpty());
    assertEquals(1, stack.getMoves().size());
    assertSame(move, stack.getMoves().get(0));
    assertEquals(2, stack.getPopCount());
  }

  @Test
  void peekReturnsTopWithoutRemovingOrIncrementingPopCount()
  {
    MoveStack stack = Pa21Factory.eINSTANCE.createMoveStack();
    Alive first = aliveMove();
    Alive second = aliveMove();
    stack.push(first);
    stack.push(second);

    MoveResult top = stack.peek();

    assertSame(second, top);
    assertEquals(2, stack.getMoves().size());
    assertEquals(0, stack.getPopCount());
  }

  @Test
  void popRemovesTopAndIncrementsPopCount()
  {
    MoveStack stack = Pa21Factory.eINSTANCE.createMoveStack();
    Alive first = aliveMove();
    Alive second = aliveMove();
    stack.push(first);
    stack.push(second);

    MoveResult popped = stack.pop();

    assertSame(second, popped);
    assertEquals(1, stack.getMoves().size());
    assertSame(first, stack.getMoves().get(0));
    assertEquals(1, stack.getPopCount());
  }

  @Test
  void popUntilEmptyPreservesOrderAndCountsPops()
  {
    MoveStack stack = Pa21Factory.eINSTANCE.createMoveStack();
    Alive first = aliveMove();
    Alive second = aliveMove();
    Alive third = aliveMove();
    stack.push(first);
    stack.push(second);
    stack.push(third);

    assertSame(third, stack.pop());
    assertSame(second, stack.pop());
    assertSame(first, stack.pop());

    assertTrue(stack.isEmpty());
    assertEquals(3, stack.getPopCount());
  }

  @Test
  void pushAcceptsAnyMoveResultType()
  {
    MoveStack stack = Pa21Factory.eINSTANCE.createMoveStack();
    Invalid invalid = Pa21Factory.eINSTANCE.createInvalid();

    stack.push(invalid);

    assertEquals(1, stack.getMoves().size());
    assertSame(invalid, stack.peek());
  }

  @Test
  void popOnEmptyStackThrowsException()
  {
    MoveStack stack = Pa21Factory.eINSTANCE.createMoveStack();

    assertThrows(RuntimeException.class, stack::pop);
  }

  @Test
  void peekOnEmptyStackThrowsException()
  {
    MoveStack stack = Pa21Factory.eINSTANCE.createMoveStack();

    assertThrows(RuntimeException.class, stack::peek);
  }
}
