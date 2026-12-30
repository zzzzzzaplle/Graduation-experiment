package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class FillableCellRenderTest {

  @Test
  void test01_emptyCell() {
    // 07_fillable_cell_render-01
    FillableCell cell = Pa19Factory.eINSTANCE.createFillableCell();
    assertNull(cell.getPipe());
    assertEquals('.', cell.toSingleChar());
    assertNull(cell.getPipe());
  }

  @Test
  void test02_unfilledTopLeftPipe() {
    // 07_fillable_cell_render-02
    FillableCell cell = Pa19Factory.eINSTANCE.createFillableCell();
    assertNull(cell.getPipe());

    Pipe pipe = pipe("TL");
    assertEquals(PipeShape.TOP_LEFT, pipe.getShape());
    assertFalse(pipe.isFilled());

    cell.setPipe(pipe);
    assertSame(pipe, cell.getPipe());
    assertEquals(PipePatterns.Unfilled.TOP_LEFT, cell.toSingleChar());
    assertFalse(pipe.isFilled());
  }

  @Test
  void test03_filledHorizontalPipe() {
    // 07_fillable_cell_render-03
    FillableCell cell = Pa19Factory.eINSTANCE.createFillableCell();
    assertNull(cell.getPipe());

    Pipe pipe = pipe("HZ");
    assertEquals(PipeShape.HORIZONTAL, pipe.getShape());
    assertFalse(pipe.isFilled());
    pipe.setFilled(true);
    assertTrue(pipe.isFilled());

    cell.setPipe(pipe);
    assertSame(pipe, cell.getPipe());
    assertEquals(PipePatterns.Filled.HORIZONTAL, cell.toSingleChar());
    assertTrue(pipe.isFilled());
  }
}
