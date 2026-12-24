package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class FillableCellTest
{
  @Test
  void toSingleChar_emptyCellRendersAsDot()
  {
    FillableCell cell = Pa19Factory.eINSTANCE.createFillableCell();

    assertNull(cell.getPipe());
    assertEquals('.', cell.toSingleChar());
    assertNull(cell.getPipe());
  }

  @Test
  void toSingleChar_unfilledPipeUsesUnfilledPattern()
  {
    FillableCell cell = Pa19Factory.eINSTANCE.createFillableCell();
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(PipeShape.HORIZONTAL);
    pipe.setFilled(false);
    cell.setPipe(pipe);

    assertEquals(PipePatterns.Unfilled.HORIZONTAL, cell.toSingleChar());
    assertSame(pipe, cell.getPipe());
    assertEquals(PipeShape.HORIZONTAL, pipe.getShape());
    assertEquals(false, pipe.isFilled());
  }

  @Test
  void toSingleChar_filledPipeUsesFilledPattern()
  {
    FillableCell cell = Pa19Factory.eINSTANCE.createFillableCell();
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(PipeShape.HORIZONTAL);
    pipe.setFilled(true);
    cell.setPipe(pipe);

    assertEquals(PipePatterns.Filled.HORIZONTAL, cell.toSingleChar());
    assertSame(pipe, cell.getPipe());
    assertEquals(true, pipe.isFilled());
  }

  @Test
  void toSingleChar_usesPipeShapeAndStateForEveryShape()
  {
    for (PipeShape shape : PipeShape.VALUES)
    {
      FillableCell cell = Pa19Factory.eINSTANCE.createFillableCell();
      Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
      pipe.setShape(shape);
      cell.setPipe(pipe);

      pipe.setFilled(false);
      assertEquals(shape.getCharByState(false), cell.toSingleChar(), "unfilled " + shape);

      pipe.setFilled(true);
      assertEquals(shape.getCharByState(true), cell.toSingleChar(), "filled " + shape);
    }
  }
}
