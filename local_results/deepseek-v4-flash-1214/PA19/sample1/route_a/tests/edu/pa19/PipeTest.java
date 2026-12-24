package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

public class PipeTest
{
  private Pipe pipeWithShape(PipeShape shape)
  {
    Pipe p = Pa19Factory.eINSTANCE.createPipe();
    p.setShape(shape);
    return p;
  }

  @Test
  public void horizontalConnections()
  {
    EListConnectionsMatch(PipeShape.HORIZONTAL, Direction.LEFT, Direction.RIGHT);
  }

  @Test
  public void verticalConnections()
  {
    EListConnectionsMatch(PipeShape.VERTICAL, Direction.UP, Direction.DOWN);
  }

  @Test
  public void topLeftConnections()
  {
    EListConnectionsMatch(PipeShape.TOP_LEFT, Direction.UP, Direction.LEFT);
  }

  @Test
  public void topRightConnections()
  {
    EListConnectionsMatch(PipeShape.TOP_RIGHT, Direction.UP, Direction.RIGHT);
  }

  @Test
  public void bottomLeftConnections()
  {
    EListConnectionsMatch(PipeShape.BOTTOM_LEFT, Direction.DOWN, Direction.LEFT);
  }

  @Test
  public void bottomRightConnections()
  {
    EListConnectionsMatch(PipeShape.BOTTOM_RIGHT, Direction.DOWN, Direction.RIGHT);
  }

  @Test
  public void crossConnections()
  {
    EListConnectionsMatch(PipeShape.CROSS, Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT);
  }

  private void EListConnectionsMatch(PipeShape shape, Direction... expected)
  {
    Pipe p = pipeWithShape(shape);
    org.eclipse.emf.common.util.EList<Direction> conns = p.getConnections();
    assertNotNull(conns);
    assertEquals(expected.length, conns.size());
    List<Direction> exp = Arrays.asList(expected);
    for (Direction d : expected)
    {
      assertTrue(conns.contains(d), "Missing connection " + d + " for " + shape);
    }
    assertTrue(conns.containsAll(exp));
    assertEquals(shape, p.getShape());
  }
}
