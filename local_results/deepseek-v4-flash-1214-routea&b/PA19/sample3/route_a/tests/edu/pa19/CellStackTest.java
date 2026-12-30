package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class CellStackTest
{
  private final Pa19Factory factory = Pa19Factory.eINSTANCE;

  private FillableCell newCell(int row, int col)
  {
    Coordinate coord = factory.createCoordinate();
    coord.setRow(row);
    coord.setCol(col);
    FillableCell cell = factory.createFillableCell();
    cell.setCoord(coord);
    return cell;
  }

  @Test
  void pushAppendsOnTopAndIncrementsUndoCount()
  {
    CellStack stack = factory.createCellStack();
    FillableCell first = newCell(1, 1);
    FillableCell second = newCell(1, 2);

    stack.push(first);
    stack.push(second);

    assertEquals(2, stack.getStack().size());
    assertSame(first, stack.getStack().get(0));
    assertSame(second, stack.getStack().get(1));
    assertEquals(2, stack.getCount());
    assertEquals(2, stack.getUndoCount());
  }

  @Test
  void popReturnsMostRecentFirstAndLeavesUndoCountUnchanged()
  {
    CellStack stack = factory.createCellStack();
    FillableCell first = newCell(1, 1);
    FillableCell second = newCell(1, 2);
    stack.push(first);
    stack.push(second);
    int undoCountBeforePop = stack.getUndoCount();

    assertSame(second, stack.pop());
    assertEquals(1, stack.getStack().size());
    assertSame(first, stack.pop());
    assertTrue(stack.getStack().isEmpty());
    assertEquals(undoCountBeforePop, stack.getUndoCount());
    assertEquals(undoCountBeforePop, stack.getCount());
  }

  @Test
  void popOnEmptyStackReturnsNullWithoutThrowing()
  {
    CellStack stack = factory.createCellStack();

    assertNull(stack.pop());
    assertNull(stack.pop());
    assertTrue(stack.getStack().isEmpty());
    assertEquals(0, stack.getUndoCount());
  }

  @Test
  void getUndoCountReturnsCountValueUnchanged()
  {
    CellStack stack = factory.createCellStack();
    stack.setCount(4);

    assertEquals(4, stack.getUndoCount());
    assertEquals(4, stack.getCount());
  }
}
