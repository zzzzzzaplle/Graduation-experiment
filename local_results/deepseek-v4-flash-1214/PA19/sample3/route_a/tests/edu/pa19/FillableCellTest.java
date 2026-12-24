package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class FillableCellTest
{
  private final Pa19Factory factory = Pa19Factory.eINSTANCE;

  @Test
  void emptyFillableCellRendersDot()
  {
    FillableCell cell = factory.createFillableCell();
    assertNull(cell.getPipe());
    assertEquals('.', cell.toSingleChar());
  }

  @Test
  void fillableCellWithUnfilledPipeRendersPipeChar()
  {
    FillableCell cell = factory.createFillableCell();
    Pipe pipe = factory.createPipe();
    pipe.setShape(PipeShape.HORIZONTAL);
    pipe.setFilled(false);
    cell.setPipe(pipe);

    assertEquals(PipePatterns.Unfilled.HORIZONTAL, cell.toSingleChar());
  }

  @Test
  void fillableCellWithFilledPipeRendersFilledPipeChar()
  {
    FillableCell cell = factory.createFillableCell();
    Pipe pipe = factory.createPipe();
    pipe.setShape(PipeShape.TOP_LEFT);
    pipe.setFilled(true);
    cell.setPipe(pipe);

    assertEquals(PipePatterns.Filled.TOP_LEFT, cell.toSingleChar());
  }

  @Test
  void toSingleCharDoesNotModifyCellOrPipe()
  {
    FillableCell cell = factory.createFillableCell();
    Pipe pipe = factory.createPipe();
    pipe.setShape(PipeShape.CROSS);
    pipe.setFilled(false);
    cell.setPipe(pipe);

    cell.toSingleChar();

    assertSame(pipe, cell.getPipe());
    assertFalse(pipe.isFilled());
    assertEquals(PipeShape.CROSS, pipe.getShape());
  }
}
