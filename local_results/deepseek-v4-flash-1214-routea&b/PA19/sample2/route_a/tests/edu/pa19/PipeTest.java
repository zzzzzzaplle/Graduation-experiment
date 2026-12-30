package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class PipeTest
{
  private static Pipe pipeWithShape(PipeShape shape)
  {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(shape);
    return pipe;
  }

  @Test
  public void horizontalConnectsLeftAndRight()
  {
    EList<Direction> connections = pipeWithShape(PipeShape.HORIZONTAL).getConnections();
    assertEquals(2, connections.size());
    assertTrue(connections.contains(Direction.LEFT));
    assertTrue(connections.contains(Direction.RIGHT));
  }

  @Test
  public void verticalConnectsUpAndDown()
  {
    EList<Direction> connections = pipeWithShape(PipeShape.VERTICAL).getConnections();
    assertEquals(2, connections.size());
    assertTrue(connections.contains(Direction.UP));
    assertTrue(connections.contains(Direction.DOWN));
  }

  @Test
  public void topLeftCornerConnectsUpAndLeft()
  {
    EList<Direction> connections = pipeWithShape(PipeShape.TOP_LEFT).getConnections();
    assertEquals(2, connections.size());
    assertTrue(connections.contains(Direction.UP));
    assertTrue(connections.contains(Direction.LEFT));
  }

  @Test
  public void topRightCornerConnectsUpAndRight()
  {
    EList<Direction> connections = pipeWithShape(PipeShape.TOP_RIGHT).getConnections();
    assertEquals(2, connections.size());
    assertTrue(connections.contains(Direction.UP));
    assertTrue(connections.contains(Direction.RIGHT));
  }

  @Test
  public void bottomLeftCornerConnectsDownAndLeft()
  {
    EList<Direction> connections = pipeWithShape(PipeShape.BOTTOM_LEFT).getConnections();
    assertEquals(2, connections.size());
    assertTrue(connections.contains(Direction.DOWN));
    assertTrue(connections.contains(Direction.LEFT));
  }

  @Test
  public void bottomRightCornerConnectsDownAndRight()
  {
    EList<Direction> connections = pipeWithShape(PipeShape.BOTTOM_RIGHT).getConnections();
    assertEquals(2, connections.size());
    assertTrue(connections.contains(Direction.DOWN));
    assertTrue(connections.contains(Direction.RIGHT));
  }

  @Test
  public void crossConnectsAllFourDirections()
  {
    EList<Direction> connections = pipeWithShape(PipeShape.CROSS).getConnections();
    assertEquals(4, connections.size());
    assertTrue(connections.contains(Direction.UP));
    assertTrue(connections.contains(Direction.DOWN));
    assertTrue(connections.contains(Direction.LEFT));
    assertTrue(connections.contains(Direction.RIGHT));
  }

  @Test
  public void getConnectionsDoesNotModifyPipe()
  {
    Pipe pipe = pipeWithShape(PipeShape.CROSS);
    pipe.setFilled(true);
    pipe.getConnections();
    assertTrue(pipe.isFilled());
    assertEquals(PipeShape.CROSS, pipe.getShape());
  }
}
