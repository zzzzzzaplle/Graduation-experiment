package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class PipeTest
{
  private static void assertConnections(final PipeShape shape, final Direction... expected)
  {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(shape);

    EList<Direction> connections = pipe.getConnections();

    assertNotNull(connections);
    assertEquals(expected.length, connections.size(), "Unexpected connection count for " + shape);
    for (Direction direction : expected)
    {
      assertTrue(connections.contains(direction), shape + " should connect to " + direction);
    }
    assertEquals(shape, pipe.getShape(), "getConnections must not change the pipe");
    assertFalse(pipe.isFilled());
  }

  @Test
  void getConnections_horizontalOpensLeftAndRight()
  {
    assertConnections(PipeShape.HORIZONTAL, Direction.LEFT, Direction.RIGHT);
  }

  @Test
  void getConnections_verticalOpensUpAndDown()
  {
    assertConnections(PipeShape.VERTICAL, Direction.UP, Direction.DOWN);
  }

  @Test
  void getConnections_cornerShapesOpenTowardTheirNamedSides()
  {
    assertConnections(PipeShape.TOP_LEFT, Direction.UP, Direction.LEFT);
    assertConnections(PipeShape.TOP_RIGHT, Direction.UP, Direction.RIGHT);
    assertConnections(PipeShape.BOTTOM_LEFT, Direction.DOWN, Direction.LEFT);
    assertConnections(PipeShape.BOTTOM_RIGHT, Direction.DOWN, Direction.RIGHT);
  }

  @Test
  void getConnections_crossOpensInAllFourDirections()
  {
    assertConnections(PipeShape.CROSS, Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT);
  }

  @Test
  void getConnections_doesNotModifyPipeOrShareStateBetweenCalls()
  {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(PipeShape.CROSS);
    pipe.setFilled(true);

    EList<Direction> first = pipe.getConnections();
    EList<Direction> second = pipe.getConnections();

    assertEquals(4, first.size());
    assertEquals(4, second.size());
    assertTrue(pipe.isFilled());
    assertEquals(PipeShape.CROSS, pipe.getShape());
    if (first != second)
    {
      first.clear();
      assertEquals(4, second.size());
    }
  }
}
