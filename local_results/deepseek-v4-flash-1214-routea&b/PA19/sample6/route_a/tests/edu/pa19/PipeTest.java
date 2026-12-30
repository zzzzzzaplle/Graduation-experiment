package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import java.util.EnumSet;
import java.util.Set;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PipeTest
{
  private Pa19Helper helper;

  @BeforeEach
  void setUp()
  {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
  }

  private Pipe pipe(PipeShape shape)
  {
    Pipe p = Pa19Factory.eINSTANCE.createPipe();
    p.setShape(shape);
    return p;
  }

  private void assertConnections(PipeShape shape, Direction... expected)
  {
    Pipe p = pipe(shape);
    EList<Direction> connections = p.getConnections();

    assertNotNull(connections);
    assertEquals(expected.length, connections.size());
    Set<Direction> expectedSet = EnumSet.noneOf(Direction.class);
    for (Direction d : expected)
    {
      expectedSet.add(d);
    }
    assertTrue(connections.containsAll(expectedSet), "Missing connections for " + shape);
    assertEquals(expectedSet.size(), EnumSet.copyOf(connections).size());
    assertSame(shape, p.getShape());
  }

  @Test
  void getConnections_horizontal_opensLeftAndRight()
  {
    assertConnections(PipeShape.HORIZONTAL, Direction.LEFT, Direction.RIGHT);
  }

  @Test
  void getConnections_vertical_opensUpAndDown()
  {
    assertConnections(PipeShape.VERTICAL, Direction.UP, Direction.DOWN);
  }

  @Test
  void getConnections_corners_openTowardTheirNamedSides()
  {
    assertConnections(PipeShape.TOP_LEFT, Direction.UP, Direction.LEFT);
    assertConnections(PipeShape.TOP_RIGHT, Direction.UP, Direction.RIGHT);
    assertConnections(PipeShape.BOTTOM_LEFT, Direction.DOWN, Direction.LEFT);
    assertConnections(PipeShape.BOTTOM_RIGHT, Direction.DOWN, Direction.RIGHT);
  }

  @Test
  void getConnections_cross_opensInAllFourDirections()
  {
    assertConnections(PipeShape.CROSS, Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT);
  }

  @Test
  void getConnections_doesNotModifyPipeState()
  {
    Pipe p = pipe(PipeShape.CROSS);
    p.setFilled(true);

    p.getConnections();

    assertSame(PipeShape.CROSS, p.getShape());
    assertTrue(p.isFilled());
  }
}
