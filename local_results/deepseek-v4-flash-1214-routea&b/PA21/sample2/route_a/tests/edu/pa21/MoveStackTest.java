package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MoveStackTest {

  private Pa21Factory factory;

  @BeforeEach
  void setUp() {
    factory = Pa21Factory.eINSTANCE;
  }

  @Test
  void isEmpty_trueForNewStack() {
    MoveStack stack = factory.createMoveStack();

    assertTrue(stack.isEmpty());
  }

  @Test
  void push_addsMoveToStackWithoutChangingPopCount() {
    MoveStack stack = factory.createMoveStack();
    Alive move = factory.createAlive();

    stack.push(move);

    assertFalse(stack.isEmpty());
    assertSame(move, stack.peek());
    assertEquals(0, stack.getPopCount());
  }

  @Test
  void peek_returnsMostRecentlyPushedMoveAndDoesNotRemoveIt() {
    MoveStack stack = factory.createMoveStack();
    Alive first = factory.createAlive();
    Alive second = factory.createAlive();
    stack.push(first);

    stack.push(second);

    assertSame(second, stack.peek());
    assertSame(second, stack.peek());
    assertEquals(2, stack.getMoves().size());
    assertEquals(0, stack.getPopCount());
  }

  @Test
  void pop_returnsMostRecentlyPushedMoveAndIncrementsPopCount() {
    MoveStack stack = factory.createMoveStack();
    Alive first = factory.createAlive();
    Alive second = factory.createAlive();
    stack.push(first);
    stack.push(second);

    MoveResult poppedSecond = stack.pop();
    MoveResult poppedFirst = stack.pop();

    assertSame(second, poppedSecond);
    assertSame(first, poppedFirst);
    assertTrue(stack.isEmpty());
    assertEquals(2, stack.getPopCount());
  }

  @Test
  void pushAfterPop_maintainsStackOrder() {
    MoveStack stack = factory.createMoveStack();
    Alive first = factory.createAlive();
    Alive second = factory.createAlive();
    stack.push(first);
    stack.push(second);

    stack.pop();
    stack.push(first);

    assertSame(first, stack.peek());
    assertSame(first, stack.pop());
    assertEquals(2, stack.getPopCount());
    assertTrue(stack.isEmpty());
  }
}
