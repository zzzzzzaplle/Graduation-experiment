package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class PipeTest
{
  private void assertConnections(PipeShape shape, Direction... expected)
  {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(shape);

    EList<Direction> connections = pipe.getConnections();

    assertNotNull(connections);
    assertEquals(expected.length, connections.size());
    for (Direction d : expected)
    {
      assertTrue(connections.contains(d), "Missing direction " + d + " for " + shape);
    }
    assertEquals(shape, pipe.getShape());
    assertFalse(pipe.isFilled());
  }

  @Test
  public void getConnectionsForHorizontalPipe()
  {
    assertConnections(PipeShape.HORIZONTAL, Direction.LEFT, Direction.RIGHT);
  }

  @Test
  public void getConnectionsForVerticalPipe()
  {
    assertConnections(PipeShape.VERTICAL, Direction.UP, Direction.DOWN);
  }

  @Test
  public void getConnectionsForCornerPipes()
  {
    assertConnections(PipeShape.TOP_LEFT, Direction.UP, Direction.LEFT);
    assertConnections(PipeShape.TOP_RIGHT, Direction.UP, Direction.RIGHT);
    assertConnections(PipeShape.BOTTOM_LEFT, Direction.DOWN, Direction.LEFT);
    assertConnections(PipeShape.BOTTOM_RIGHT, Direction.DOWN, Direction.RIGHT);
  }

  @Test
  public void getConnectionsForCrossPipeReturnsAllFourDirections()
  {
    assertConnections(PipeShape.CROSS, Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT);
  }

  @Test
  public void getConnectionsDoesNotChangePipeFilledState()
  {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(PipeShape.VERTICAL);
    pipe.setFilled(true);

    EList<Direction> connections = pipe.getConnections();

    assertEquals(2, connections.size());
    assertTrue(connections.contains(Direction.UP));
    assertTrue(connections.contains(Direction.DOWN));
    assertTrue(pipe.isFilled());
    assertEquals(PipeShape.VERTICAL, pipe.getShape());
  }

  @Test
  public void getConnectionsIsStableAcrossRepeatedCalls()
  {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(PipeShape.TOP_RIGHT);

    EList<Direction> first = pipe.getConnections();
    EList<Direction> second = pipe.getConnections();

    assertEquals(first, second);
    assertEquals(2, second.size());
  }
}
