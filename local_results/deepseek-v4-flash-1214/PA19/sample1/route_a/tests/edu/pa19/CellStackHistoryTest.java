package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CellStackHistoryTest {

  private Pa19Helper helper;

  @BeforeEach
  void setUp() {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
  }

  @Test
  void test_07_cell_stack_history_01() {
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
    int undoBefore = stack.getUndoCount();

    FillableCell popped = stack.pop();

    assertNull(popped);
    assertTrue(stack.getStack().isEmpty());
    assertEquals(undoBefore, stack.getUndoCount());

    int undoCount = stack.getUndoCount();
    assertEquals(0, undoCount);
    assertEquals(undoBefore, undoCount);
    assertTrue(stack.getStack().isEmpty());
  }

  @Test
  void test_07_cell_stack_history_02() {
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
    Coordinate coord = Pa19Factory.eINSTANCE.createCoordinate();
    coord.setRow(1);
    coord.setCol(1);
    FillableCell cell = helper.createFillableCell(coord, null);
    int undoBefore = stack.getUndoCount();

    stack.push(cell);
    assertEquals(1, stack.getStack().size());
    assertSame(cell, stack.getStack().get(stack.getStack().size() - 1));
    assertEquals(undoBefore, stack.getUndoCount());

    FillableCell topBefore = stack.getStack().get(stack.getStack().size() - 1);
    FillableCell popped = stack.pop();
    assertSame(topBefore, popped);
    assertSame(cell, popped);
    assertEquals(0, stack.getStack().size());
    assertEquals(undoBefore + 1, stack.getUndoCount());

    int undoCount = stack.getUndoCount();
    assertEquals(undoBefore + 1, undoCount);
    assertEquals(1, undoCount);
    assertEquals(0, stack.getStack().size());
    assertNotEquals(stack.getStack().size(), undoCount);
  }
}
