package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CellStackTest
{
  private FillableCell cell(int row, int col)
  {
    Coordinate coord = Pa19Factory.eINSTANCE.createCoordinate();
    coord.setRow(row);
    coord.setCol(col);
    return Pa19Factory.eINSTANCE.createFillableCell();
  }

  private FillableCell cellAt(int row, int col)
  {
    Coordinate coord = Pa19Factory.eINSTANCE.createCoordinate();
    coord.setRow(row);
    coord.setCol(col);
    FillableCell c = Pa19Factory.eINSTANCE.createFillableCell();
    c.setCoord(coord);
    return c;
  }

  @Test
  void push_addsCellToHistoryWithoutChangingCount()
  {
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
    stack.setCount(2);
    FillableCell c1 = cellAt(1, 1);

    stack.push(c1);

    assertEquals(1, stack.getStack().size());
    assertSame(c1, stack.getStack().get(0));
    assertEquals(2, stack.getUndoCount());
    assertEquals(2, stack.getCount());
  }

  @Test
  void push_andPop_followLifoOrder()
  {
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
    FillableCell c1 = cellAt(1, 1);
    FillableCell c2 = cellAt(1, 2);
    FillableCell c3 = cellAt(2, 1);

    stack.push(c1);
    stack.push(c2);
    stack.push(c3);

    assertEquals(3, stack.getStack().size());

    assertSame(c3, stack.pop());
    assertEquals(2, stack.getStack().size());
    assertSame(c2, stack.pop());
    assertEquals(1, stack.getStack().size());
    assertSame(c1, stack.pop());
    assertTrue(stack.getStack().isEmpty());
    assertEquals(3, stack.getUndoCount());
  }

  @Test
  void pop_emptyHistory_returnsNullWithoutThrowingOrIncrementingCount()
  {
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();

    assertDoesNotThrow(() -> assertNull(stack.pop()));
    assertTrue(stack.getStack().isEmpty());
    assertEquals(0, stack.getUndoCount());
    assertEquals(0, stack.getCount());
  }

  @Test
  void getUndoCount_returnsCumulativeCountWithoutModifyingState()
  {
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
    assertEquals(0, stack.getUndoCount());

    stack.setCount(4);
    assertEquals(4, stack.getUndoCount());
    assertEquals(4, stack.getCount());

    stack.push(cellAt(1, 1));
    stack.pop();
    assertEquals(5, stack.getUndoCount());
    assertEquals(5, stack.getCount());
    assertEquals(0, stack.getStack().size());
  }
}
