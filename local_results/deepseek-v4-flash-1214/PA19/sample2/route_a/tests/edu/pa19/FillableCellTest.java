package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class FillableCellTest
{
  private Pa19Factory factory;

  @BeforeEach
  public void setUp()
  {
    factory = Pa19Factory.eINSTANCE;
  }

  @Test
  public void emptyCellRendersAsDot()
  {
    FillableCell cell = factory.createFillableCell();
    assertNull(cell.getPipe());
    assertEquals('.', cell.toSingleChar());
  }

  @Test
  public void cellWithUnfilledPipeRendersPipeCharacter()
  {
    FillableCell cell = factory.createFillableCell();
    Pipe pipe = factory.createPipe();
    pipe.setShape(PipeShape.HORIZONTAL);
    pipe.setFilled(false);
    cell.setPipe(pipe);

    assertEquals(PipePatterns.Unfilled.HORIZONTAL, cell.toSingleChar());
  }

  @Test
  public void cellWithFilledPipeRendersFilledPipeCharacter()
  {
    FillableCell cell = factory.createFillableCell();
    Pipe pipe = factory.createPipe();
    pipe.setShape(PipeShape.CROSS);
    pipe.setFilled(true);
    cell.setPipe(pipe);

    assertEquals(PipePatterns.Filled.CROSS, cell.toSingleChar());
  }

  @Test
  public void toSingleCharDoesNotModifyState()
  {
    FillableCell cell = factory.createFillableCell();
    Pipe pipe = factory.createPipe();
    pipe.setShape(PipeShape.TOP_LEFT);
    pipe.setFilled(false);
    cell.setPipe(pipe);

    cell.toSingleChar();

    assertSame(pipe, cell.getPipe());
    assertFalse(pipe.isFilled());
    assertEquals(PipeShape.TOP_LEFT, pipe.getShape());
  }
}
