package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;

import org.junit.jupiter.api.Test;

class CellStackTest
{
  @Test
  void push_addsCellAtTopWithoutChangingUndoCount()
  {
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
    FillableCell first = Pa19Factory.eINSTANCE.createFillableCell();
    FillableCell second = Pa19Factory.eINSTANCE.createFillableCell();

    stack.push(first);
    stack.push(second);

    List<FillableCell> items = stack.getStack();
    assertEquals(2, items.size());
    assertSame(first, items.get(0));
    assertSame(second, items.get(1));
    assertEquals(0, stack.getUndoCount());
    assertEquals(0, stack.getCount());
  }

  @Test
  void pop_returnsMostRecentCellAndIncrementsUndoCount()
  {
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
    FillableCell first = Pa19Factory.eINSTANCE.createFillableCell();
    FillableCell second = Pa19Factory.eINSTANCE.createFillableCell();
    stack.push(first);
    stack.push(second);

    FillableCell poppedSecond = stack.pop();
    assertSame(second, poppedSecond);
    assertEquals(1, stack.getStack().size());
    assertSame(first, stack.getStack().get(0));
    assertEquals(1, stack.getUndoCount());

    FillableCell poppedFirst = stack.pop();
    assertSame(first, poppedFirst);
    assertEquals(0, stack.getStack().size());
    assertEquals(2, stack.getUndoCount());
  }

  @Test
  void pop_emptyStackReturnsNullWithoutChangingCount()
  {
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();

    assertNull(stack.pop());
    assertNull(stack.pop());

    assertEquals(0, stack.getUndoCount());
    assertEquals(0, stack.getStack().size());
  }

  @Test
  void getUndoCount_isCumulativeAcrossPushAndPopAndDoesNotModifyStack()
  {
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
    FillableCell cell = Pa19Factory.eINSTANCE.createFillableCell();

    assertEquals(0, stack.getUndoCount());
    stack.push(cell);
    assertEquals(0, stack.getUndoCount());

    assertNotNull(stack.pop());
    assertEquals(1, stack.getUndoCount());
    assertEquals(1, stack.getCount());

    stack.push(cell);
    assertEquals(1, stack.getUndoCount());
    assertEquals(1, stack.getStack().size());
  }
}
