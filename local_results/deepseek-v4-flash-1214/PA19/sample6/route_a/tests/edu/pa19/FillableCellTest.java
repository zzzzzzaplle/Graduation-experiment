package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FillableCellTest
{
  private Pa19Helper helper;
  private Coordinate coord;

  @BeforeEach
  void setUp()
  {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
    coord = Pa19Factory.eINSTANCE.createCoordinate();
    coord.setRow(1);
    coord.setCol(1);
  }

  @Test
  void toSingleChar_emptyCell_returnsDot()
  {
    FillableCell cell = helper.createFillableCell(coord, null);

    assertEquals('.', cell.toSingleChar());
    assertNull(cell.getPipe());
  }

  @Test
  void toSingleChar_withUnfilledPipe_delegatesToPipeRendering()
  {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(PipeShape.HORIZONTAL);
    pipe.setFilled(false);

    FillableCell cell = helper.createFillableCell(coord, pipe);
    char result = cell.toSingleChar();

    assertEquals(PipePatterns.Unfilled.HORIZONTAL, result);
    assertSame(pipe, cell.getPipe());
    assertFalse(pipe.isFilled());
  }

  @Test
  void toSingleChar_withFilledPipe_delegatesToPipeRendering()
  {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(PipeShape.TOP_LEFT);
    pipe.setFilled(true);

    FillableCell cell = helper.createFillableCell(coord, pipe);
    char result = cell.toSingleChar();

    assertEquals(PipePatterns.Filled.TOP_LEFT, result);
    assertSame(pipe, cell.getPipe());
    assertTrue(pipe.isFilled());
  }

  @Test
  void toSingleChar_allShapesAndStates_matchPatterns()
  {
    for (PipeShape shape : PipeShape.VALUES)
    {
      Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
      pipe.setShape(shape);
      FillableCell cell = helper.createFillableCell(coord, pipe);

      pipe.setFilled(false);
      assertEquals(shape.getCharByState(false), cell.toSingleChar());
      pipe.setFilled(true);
      assertEquals(shape.getCharByState(true), cell.toSingleChar());
    }
  }
}
