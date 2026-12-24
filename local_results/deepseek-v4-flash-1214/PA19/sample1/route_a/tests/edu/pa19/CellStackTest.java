package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

public class CellStackTest
{
  private CellStack stack()
  {
    return Pa19Factory.eINSTANCE.createCellStack();
  }

  private FillableCell cell()
  {
    return Pa19Factory.eINSTANCE.createFillableCell();
  }

  @Test
  public void pushAddsToStack()
  {
    CellStack cs = stack();
    FillableCell c1 = cell();
    FillableCell c2 = cell();
    cs.push(c1);
    cs.push(c2);
    assertEquals(2, cs.getStack().size());
    assertTrue(cs.getStack().contains(c1));
    assertTrue(cs.getStack().contains(c2));
  }

  @Test
  public void popIsLifo()
  {
    CellStack cs = stack();
    FillableCell c1 = cell();
    FillableCell c2 = cell();
    FillableCell c3 = cell();
    cs.push(c1);
    cs.push(c2);
    cs.push(c3);
    assertSame(c3, cs.pop());
    assertSame(c2, cs.pop());
    assertSame(c1, cs.pop());
  }

  @Test
  public void popEmptyReturnsNullWithoutThrowing()
  {
    CellStack cs = stack();
    assertNull(cs.pop());
    assertEquals(0, cs.getStack().size());
  }

  @Test
  public void popRemovesElementFromStack()
  {
    CellStack cs = stack();
    cs.push(cell());
    cs.push(cell());
    cs.pop();
    assertEquals(1, cs.getStack().size());
    cs.pop();
    assertEquals(0, cs.getStack().size());
    assertNull(cs.pop());
  }

  @Test
  public void getUndoCountReturnsStoredCount()
  {
    CellStack cs = stack();
    assertEquals(0, cs.getUndoCount());
    cs.setCount(4);
    assertEquals(4, cs.getUndoCount());
  }

  @Test
  public void pushAndPopDoNotChangeUndoCount()
  {
    CellStack cs = stack();
    cs.setCount(2);
    cs.push(cell());
    assertEquals(2, cs.getUndoCount());
    cs.pop();
    assertEquals(2, cs.getUndoCount());
  }
}
