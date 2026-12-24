package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class FillableCellTest
{
  @Test
  public void emptyCellRendersDot()
  {
    FillableCell cell = Pa19Factory.eINSTANCE.createFillableCell();
    assertEquals('.', cell.toSingleChar());
  }

  @Test
  public void unfilledPipeRendersUnfilledPattern()
  {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(PipeShape.HORIZONTAL);
    pipe.setFilled(false);
    FillableCell cell = Pa19Factory.eINSTANCE.createFillableCell();
    cell.setPipe(pipe);
    assertEquals(PipePatterns.Unfilled.HORIZONTAL, cell.toSingleChar());
    assertEquals(pipe.toSingleChar(), cell.toSingleChar());
  }

  @Test
  public void filledPipeRendersFilledPattern()
  {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(PipeShape.VERTICAL);
    pipe.setFilled(true);
    FillableCell cell = Pa19Factory.eINSTANCE.createFillableCell();
    cell.setPipe(pipe);
    assertEquals(PipePatterns.Filled.VERTICAL, cell.toSingleChar());
    assertEquals(pipe.toSingleChar(), cell.toSingleChar());
  }

  @Test
  public void toSingleCharDoesNotChangeState()
  {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(PipeShape.CROSS);
    pipe.setFilled(false);
    FillableCell cell = Pa19Factory.eINSTANCE.createFillableCell();
    cell.setPipe(pipe);
    cell.toSingleChar();
    assertSame(pipe, cell.getPipe());
    assertFalse(pipe.isFilled());
  }
}
