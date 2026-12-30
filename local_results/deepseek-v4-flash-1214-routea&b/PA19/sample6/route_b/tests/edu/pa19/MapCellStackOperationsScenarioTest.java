package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MapCellStackOperationsScenarioTest
{
  private Pa19Helper helper;

  @BeforeEach
  void setUp()
  {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
  }

  private Coordinate coordinate(final int row, final int col)
  {
    Coordinate coord = Pa19Factory.eINSTANCE.createCoordinate();
    coord.setRow(row);
    coord.setCol(col);
    return coord;
  }

  private void assertConnections(final PipeShape shape, final Direction... expected)
  {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(shape);
    EList<Direction> actual = pipe.getConnections();
    assertEquals(expected.length, actual.size());
    assertEquals(actual.size(), new HashSet<Direction>(actual).size());
    for (Direction dir : expected)
    {
      assertTrue(actual.contains(dir));
    }
  }

  @Test
  public void mapTryPlacePipeValidationAndUndo()
  {
    Map map = helper.mapFromString(3, 5, "#####\n#>..<\n#####");
    Pipe horizontal = helper.pipeFromString("HZ");
    Pipe vertical = helper.pipeFromString("VT");

    assertFalse(map.tryPlacePipe(0, 2, horizontal));
    assertFalse(map.tryPlacePipe(1, 1, horizontal));
    assertFalse(map.tryPlacePipe(1, 4, horizontal));
    assertFalse(map.tryPlacePipe(1, 5, horizontal));
    assertFalse(map.tryPlacePipe(1, 0, horizontal));
    assertFalse(map.tryPlacePipe(-1, 2, horizontal));
    assertNull(((FillableCell) map.getCell()[1][2]).getPipe());

    assertTrue(map.tryPlacePipe(1, 2, horizontal));
    FillableCell target = (FillableCell) map.getCell()[1][2];
    assertSame(horizontal, target.getPipe());

    assertFalse(map.tryPlacePipe(1, 2, vertical));
    assertSame(horizontal, target.getPipe());

    assertTrue(map.tryPlacePipe(1, 3, horizontal));
    FillableCell other = (FillableCell) map.getCell()[1][3];
    assertNotNull(other.getPipe());

    map.undo(target.getCoord());

    assertNull(target.getPipe());
    assertNotNull(other.getPipe());
  }

  @Test
  public void fillableCellRenderingEmptyAndPipeStates()
  {
    FillableCell emptyCell = Pa19Factory.eINSTANCE.createFillableCell();
    emptyCell.setCoord(coordinate(1, 2));
    assertEquals('.', emptyCell.toSingleChar());

    for (PipeShape shape : PipeShape.VALUES)
    {
      Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
      pipe.setShape(shape);
      pipe.setFilled(false);
      FillableCell cell = helper.createFillableCell(coordinate(1, 2), pipe);

      assertEquals(PipePatterns.Filled.HORIZONTAL, PipeShape.HORIZONTAL.getCharByState(true));
      assertEquals(PipePatterns.Unfilled.HORIZONTAL, PipeShape.HORIZONTAL.getCharByState(false));
      assertEquals(PipePatterns.Filled.CROSS, PipeShape.CROSS.getCharByState(true));
      assertEquals(PipePatterns.Unfilled.CROSS, PipeShape.CROSS.getCharByState(false));

      assertEquals(shape.getCharByState(false), cell.toSingleChar());
      assertTrue(cell.toSingleChar() != '.');

      pipe.setFilled(true);
      assertEquals(shape.getCharByState(true), cell.toSingleChar());
      assertTrue(cell.toSingleChar() != '.');
    }
  }

  @Test
  public void pipeConnectionsForAllShapes()
  {
    assertConnections(PipeShape.HORIZONTAL, Direction.LEFT, Direction.RIGHT);
    assertConnections(PipeShape.VERTICAL, Direction.UP, Direction.DOWN);
    assertConnections(PipeShape.TOP_LEFT, Direction.UP, Direction.LEFT);
    assertConnections(PipeShape.TOP_RIGHT, Direction.UP, Direction.RIGHT);
    assertConnections(PipeShape.BOTTOM_LEFT, Direction.DOWN, Direction.LEFT);
    assertConnections(PipeShape.BOTTOM_RIGHT, Direction.DOWN, Direction.RIGHT);
    assertConnections(PipeShape.CROSS, Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT);
  }

  @Test
  public void cellStackPushPopHistoryAndUndoCount()
  {
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
    FillableCell cell1 = helper.createFillableCell(coordinate(1, 2), helper.pipeFromString("HZ"));
    FillableCell cell2 = helper.createFillableCell(coordinate(1, 3), helper.pipeFromString("VT"));

    stack.push(cell1);
    assertEquals(1, stack.getStack().size());
    assertEquals(0, stack.getUndoCount());

    stack.push(cell2);
    assertEquals(2, stack.getStack().size());
    assertEquals(0, stack.getUndoCount());

    FillableCell popped2 = stack.pop();
    assertSame(cell2, popped2);
    assertEquals(1, stack.getStack().size());
    assertEquals(1, stack.getUndoCount());

    FillableCell popped1 = stack.pop();
    assertSame(cell1, popped1);
    assertEquals(0, stack.getStack().size());
    assertEquals(2, stack.getUndoCount());

    assertNull(stack.pop());
    assertEquals(0, stack.getStack().size());
    assertEquals(2, stack.getUndoCount());
  }

  @Test
  public void coordinateAddEqualsAndHashCodeSupportMapQueries()
  {
    Coordinate a = coordinate(1, 2);
    Coordinate b = coordinate(2, 3);
    Coordinate sum = a.add(b);

    assertEquals(3, sum.getRow());
    assertEquals(5, sum.getCol());
    assertTrue(coordinate(1, 2).equals(a));
    assertEquals(coordinate(1, 2).hashCode(), a.hashCode());
    assertFalse(coordinate(1, 3).equals(a));
  }
}
