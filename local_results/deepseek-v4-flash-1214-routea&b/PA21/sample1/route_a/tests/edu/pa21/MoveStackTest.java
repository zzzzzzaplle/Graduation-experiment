package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MoveStackTest
{
  private Pa21Factory factory;
  private MoveStack stack;

  @BeforeEach
  public void setUp()
  {
    factory = Pa21Factory.eINSTANCE;
    stack = factory.createMoveStack();
  }

  @Test
  public void isEmptyIsTrueInitiallyAndFalseAfterPush()
  {
    assertTrue(stack.isEmpty());

    stack.push(factory.createAlive());

    assertFalse(stack.isEmpty());
    assertEquals(1, stack.getMoves().size());
  }

  @Test
  public void pushAddsMoveToTopWithoutChangingPopCount()
  {
    stack.setPopCount(2);
    Alive first = factory.createAlive();
    Alive second = factory.createAlive();

    stack.push(first);
    stack.push(second);

    assertEquals(2, stack.getMoves().size());
    assertSame(first, stack.getMoves().get(0));
    assertSame(second, stack.getMoves().get(1));
    assertEquals(2, stack.getPopCount());
  }

  @Test
  public void peekReturnsTopWithoutRemovingOrCountingPop()
  {
    Alive first = factory.createAlive();
    Alive second = factory.createAlive();
    stack.push(first);
    stack.push(second);

    assertSame(second, stack.peek());
    assertEquals(2, stack.getMoves().size());
    assertEquals(0, stack.getPopCount());
  }

  @Test
  public void popRemovesTopAndIncrementsPopCount()
  {
    Alive first = factory.createAlive();
    Alive second = factory.createAlive();
    stack.push(first);
    stack.push(second);

    MoveResult popped = stack.pop();

    assertSame(second, popped);
    assertEquals(1, stack.getMoves().size());
    assertEquals(1, stack.getPopCount());
    assertSame(first, stack.peek());

    MoveResult poppedAgain = stack.pop();

    assertSame(first, poppedAgain);
    assertEquals(0, stack.getMoves().size());
    assertEquals(2, stack.getPopCount());
    assertTrue(stack.isEmpty());
  }
}
