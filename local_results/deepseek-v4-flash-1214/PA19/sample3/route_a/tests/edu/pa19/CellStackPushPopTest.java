package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CellStackPushPopTest {

  @Test
  void test01_popEmptyHistory() {
    // 14_cell_stack_push_pop-01
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
    assertTrue(stack.getStack().isEmpty());
    assertEquals(0, stack.getCount());

    assertNull(stack.pop());
    assertTrue(stack.getStack().isEmpty());
    assertEquals(0, stack.getCount());
    assertEquals(0, stack.getUndoCount());
  }

  @Test
  void test02_pushAndPopHistory() {
    // 14_cell_stack_push_pop-02
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
    assertTrue(stack.getStack().isEmpty());
    assertEquals(0, stack.getCount());

    FillableCell cell1 = Pa19Factory.eINSTANCE.createFillableCell();
    FillableCell cell2 = Pa19Factory.eINSTANCE.createFillableCell();

    stack.push(cell1);
    assertEquals(1, stack.getStack().size());
    assertSame(cell1, stack.getStack().get(0));
    assertEquals(0, stack.getCount());

    stack.push(cell2);
    assertEquals(2, stack.getStack().size());
    assertSame(cell2, stack.getStack().get(1));
    assertEquals(0, stack.getCount());
    assertEquals(0, stack.getUndoCount());

    assertSame(cell2, stack.pop());
    assertEquals(1, stack.getStack().size());
    assertSame(cell1, stack.getStack().get(0));
    assertEquals(1, stack.getCount());

    assertSame(cell1, stack.pop());
    assertTrue(stack.getStack().isEmpty());
    assertEquals(2, stack.getCount());
    assertEquals(2, stack.getUndoCount());
  }
}
