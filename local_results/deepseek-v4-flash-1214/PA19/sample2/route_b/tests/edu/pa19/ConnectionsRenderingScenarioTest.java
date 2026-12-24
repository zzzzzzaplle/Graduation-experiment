package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ConnectionsRenderingScenarioTest
{
  private Pa19Helper helper;

  @BeforeEach
  void setUp()
  {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
  }

  @Test
  void pipeConnectionsMatchShape()
  {
    assertConnections("HZ", Arrays.asList(Direction.LEFT, Direction.RIGHT));
    assertConnections("VT", Arrays.asList(Direction.UP, Direction.DOWN));
    assertConnections("TL", Arrays.asList(Direction.UP, Direction.LEFT));
    assertConnections("TR", Arrays.asList(Direction.UP, Direction.RIGHT));
    assertConnections("BL", Arrays.asList(Direction.DOWN, Direction.LEFT));
    assertConnections("BR", Arrays.asList(Direction.DOWN, Direction.RIGHT));
    assertConnections("CR", Arrays.asList(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT));
  }

  private void assertConnections(String rep, List<Direction> expected)
  {
    Pipe pipe = helper.pipeFromString(rep);
    EList<Direction> connections = pipe.getConnections();
    assertEquals(expected.size(), connections.size());
    assertTrue(connections.containsAll(expected));
  }

  @Test
  void fillableCellRendersEmptyAndPipeByFilledState()
  {
    Coordinate coord = Pa19Factory.eINSTANCE.createCoordinate();
    FillableCell cell = helper.createFillableCell(coord, null);
    assertEquals('.', cell.toSingleChar());

    Pipe horizontal = helper.pipeFromString("HZ");
    cell.setPipe(horizontal);
    assertEquals(PipePatterns.Unfilled.HORIZONTAL, cell.toSingleChar());

    horizontal.setFilled(true);
    assertEquals(PipePatterns.Filled.HORIZONTAL, cell.toSingleChar());
  }

  @Test
  void pipeRenderingUsesSharedPatternsForAllShapes()
  {
    assertPipeChar("HZ", PipePatterns.Unfilled.HORIZONTAL, PipePatterns.Filled.HORIZONTAL);
    assertPipeChar("VT", PipePatterns.Unfilled.VERTICAL, PipePatterns.Filled.VERTICAL);
    assertPipeChar("TL", PipePatterns.Unfilled.TOP_LEFT, PipePatterns.Filled.TOP_LEFT);
    assertPipeChar("TR", PipePatterns.Unfilled.TOP_RIGHT, PipePatterns.Filled.TOP_RIGHT);
    assertPipeChar("BL", PipePatterns.Unfilled.BOTTOM_LEFT, PipePatterns.Filled.BOTTOM_LEFT);
    assertPipeChar("BR", PipePatterns.Unfilled.BOTTOM_RIGHT, PipePatterns.Filled.BOTTOM_RIGHT);
    assertPipeChar("CR", PipePatterns.Unfilled.CROSS, PipePatterns.Filled.CROSS);
  }

  private void assertPipeChar(String rep, char unfilled, char filled)
  {
    Pipe pipe = helper.pipeFromString(rep);
    assertFalse(pipe.isFilled());
    assertEquals(unfilled, pipe.toSingleChar());
    pipe.setFilled(true);
    assertEquals(filled, pipe.toSingleChar());
  }

  @Test
  void terminationCellRenderingReflectsFilledState()
  {
    Coordinate coord = Pa19Factory.eINSTANCE.createCoordinate();
    TerminationCell source = helper.createTerminationCell(coord, TerminationType.SOURCE, Direction.RIGHT);
    assertEquals(PipePatterns.Unfilled.RIGHT_ARROW, source.toSingleChar());

    source.setFilled(true);
    assertEquals(PipePatterns.Filled.RIGHT_ARROW, source.toSingleChar());
  }
}
