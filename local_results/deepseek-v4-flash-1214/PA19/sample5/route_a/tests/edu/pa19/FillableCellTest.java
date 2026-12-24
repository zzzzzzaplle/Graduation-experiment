package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class FillableCellTest
{
  private FillableCell newCell()
  {
    return Pa19Factory.eINSTANCE.createFillableCell();
  }

  private Pipe newPipe(PipeShape shape, boolean filled)
  {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(shape);
    pipe.setFilled(filled);
    return pipe;
  }

  @Test
  public void toSingleCharReturnsDotWhenEmpty()
  {
    FillableCell cell = newCell();
    assertNull(cell.getPipe());
    assertEquals('.', cell.toSingleChar());
    assertNull(cell.getPipe());
  }

  @Test
  public void toSingleCharReturnsUnfilledPipeCharacter()
  {
    FillableCell cell = newCell();
    Pipe pipe = newPipe(PipeShape.HORIZONTAL, false);
    cell.setPipe(pipe);

    assertEquals(PipePatterns.Unfilled.HORIZONTAL, cell.toSingleChar());
    assertSame(pipe, cell.getPipe());
    assertFalse(pipe.isFilled());
  }

  @Test
  public void toSingleCharReturnsFilledPipeCharacter()
  {
    FillableCell cell = newCell();
    Pipe pipe = newPipe(PipeShape.CROSS, true);
    cell.setPipe(pipe);

    assertEquals(PipePatterns.Filled.CROSS, cell.toSingleChar());
    assertSame(pipe, cell.getPipe());
    assertTrue(pipe.isFilled());
  }

  @Test
  public void toSingleCharReflectsShapeAndFilledStateForAllShapes()
  {
    for (PipeShape shape : PipeShape.VALUES)
    {
      FillableCell emptyStateCell = newCell();
      emptyStateCell.setPipe(newPipe(shape, false));
      assertEquals(shape.getCharByState(false), emptyStateCell.toSingleChar());

      FillableCell filledStateCell = newCell();
      filledStateCell.setPipe(newPipe(shape, true));
      assertEquals(shape.getCharByState(true), filledStateCell.toSingleChar());
    }
  }
}
