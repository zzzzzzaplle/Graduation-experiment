package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class CellStackTest
{
  private FillableCell newCell(int row, int col)
  {
    FillableCell cell = Pa19Factory.eINSTANCE.createFillableCell();
    Coordinate coord = Pa19Factory.eINSTANCE.createCoordinate();
    coord.setRow(row);
    coord.setCol(col);
    cell.setCoord(coord);
    return cell;
  }

  @Test
  public void pushAddsCellOnTopAndLeavesCountUnchanged()
  {
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
    FillableCell c1 = newCell(1, 1);
    FillableCell c2 = newCell(1, 2);

    stack.push(c1);
    assertEquals(1, stack.getStack().size());
    assertSame(c1, stack.getStack().get(0));
    assertEquals(0, stack.getUndoCount());

    stack.push(c2);
    assertEquals(2, stack.getStack().size());
    assertSame(c2, stack.getStack().get(1));
    assertEquals(0, stack.getUndoCount());
    assertEquals(0, stack.getCount());
  }

  @Test
  public void popReturnsMostRecentlyPushedCellAndIncrementsUndoCount()
  {
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
    FillableCell c1 = newCell(1, 1);
    FillableCell c2 = newCell(1, 2);
    FillableCell c3 = newCell(1, 3);
    stack.push(c1);
    stack.push(c2);
    stack.push(c3);

    assertSame(c3, stack.pop());
    assertEquals(2, stack.getStack().size());
    assertEquals(1, stack.getUndoCount());

    assertSame(c2, stack.pop());
    assertEquals(1, stack.getStack().size());
    assertEquals(2, stack.getUndoCount());

    assertSame(c1, stack.pop());
    assertTrue(stack.getStack().isEmpty());
    assertEquals(3, stack.getUndoCount());
    assertEquals(3, stack.getCount());
  }

  @Test
  public void popOnEmptyStackReturnsNullAndChangesNothing()
  {
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();

    assertNull(stack.pop());
    assertTrue(stack.getStack().isEmpty());
    assertEquals(0, stack.getUndoCount());
    assertEquals(0, stack.getCount());
  }

  @Test
  public void getUndoCountReturnsCountAttributeAndDoesNotModifyState()
  {
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
    stack.setCount(4);
    FillableCell c1 = newCell(2, 2);
    stack.push(c1);

    assertEquals(4, stack.getUndoCount());
    assertEquals(4, stack.getCount());
    assertEquals(1, stack.getStack().size());

    assertSame(c1, stack.pop());
    assertEquals(5, stack.getUndoCount());
  }
}
