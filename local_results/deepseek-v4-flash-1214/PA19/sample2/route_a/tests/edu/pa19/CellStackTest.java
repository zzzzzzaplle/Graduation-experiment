package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CellStackTest
{
  private Pa19Factory factory;

  @BeforeEach
  public void setUp()
  {
    factory = Pa19Factory.eINSTANCE;
  }

  @Test
  public void pushAddsCellToTopOfStack()
  {
    CellStack stack = factory.createCellStack();
    FillableCell first = factory.createFillableCell();
    FillableCell second = factory.createFillableCell();

    stack.push(first);
    assertEquals(1, stack.getStack().size());
    assertTrue(stack.getStack().contains(first));

    stack.push(second);
    assertEquals(2, stack.getStack().size());
    assertTrue(stack.getStack().contains(second));
  }

  @Test
  public void popReturnsElementsInLifoOrder()
  {
    CellStack stack = factory.createCellStack();
    FillableCell first = factory.createFillableCell();
    FillableCell second = factory.createFillableCell();
    stack.push(first);
    stack.push(second);

    assertSame(second, stack.pop());
    assertEquals(1, stack.getStack().size());
    assertSame(first, stack.pop());
    assertTrue(stack.getStack().isEmpty());
  }

  @Test
  public void popOnEmptyStackReturnsNullWithoutThrowing()
  {
    CellStack stack = factory.createCellStack();

    FillableCell result = assertDoesNotThrow(stack::pop);

    assertNull(result);
    assertTrue(stack.getStack().isEmpty());
    assertEquals(0, stack.getCount());
  }

  @Test
  public void getUndoCountMatchesCountAndDoesNotModifyStack()
  {
    CellStack stack = factory.createCellStack();
    assertEquals(0, stack.getUndoCount());
    assertEquals(stack.getCount(), stack.getUndoCount());

    FillableCell cell = factory.createFillableCell();
    stack.push(cell);
    int expected = stack.getCount();
    int sizeBefore = stack.getStack().size();

    int undoCount = stack.getUndoCount();

    assertEquals(expected, undoCount);
    assertTrue(undoCount >= 0);
    assertEquals(sizeBefore, stack.getStack().size());
    assertSame(cell, stack.getStack().get(0));
  }
}
