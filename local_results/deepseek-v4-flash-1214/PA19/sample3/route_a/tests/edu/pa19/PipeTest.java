package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class PipeTest
{
  private final Pa19Factory factory = Pa19Factory.eINSTANCE;

  private Pipe pipeWithShape(PipeShape shape)
  {
    Pipe pipe = factory.createPipe();
    pipe.setShape(shape);
    return pipe;
  }

  private void assertConnections(PipeShape shape, Direction... expected)
  {
    Pipe pipe = pipeWithShape(shape);
    EList<Direction> actual = pipe.getConnections();

    assertNotNull(actual);
    assertEquals(expected.length, actual.size());
    Set<Direction> expectedSet = new HashSet<>(Arrays.asList(expected));
    Set<Direction> actualSet = new HashSet<>(actual);
    assertEquals(expectedSet, actualSet);
    assertEquals(shape, pipe.getShape());
  }

  @Test
  void horizontalConnectsLeftAndRight()
  {
    assertConnections(PipeShape.HORIZONTAL, Direction.LEFT, Direction.RIGHT);
  }

  @Test
  void verticalConnectsUpAndDown()
  {
    assertConnections(PipeShape.VERTICAL, Direction.UP, Direction.DOWN);
  }

  @Test
  void topLeftConnectsUpAndLeft()
  {
    assertConnections(PipeShape.TOP_LEFT, Direction.UP, Direction.LEFT);
  }

  @Test
  void topRightConnectsUpAndRight()
  {
    assertConnections(PipeShape.TOP_RIGHT, Direction.UP, Direction.RIGHT);
  }

  @Test
  void bottomLeftConnectsDownAndLeft()
  {
    assertConnections(PipeShape.BOTTOM_LEFT, Direction.DOWN, Direction.LEFT);
  }

  @Test
  void bottomRightConnectsDownAndRight()
  {
    assertConnections(PipeShape.BOTTOM_RIGHT, Direction.DOWN, Direction.RIGHT);
  }

  @Test
  void crossConnectsAllDirections()
  {
    assertConnections(PipeShape.CROSS, Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT);
  }
}
