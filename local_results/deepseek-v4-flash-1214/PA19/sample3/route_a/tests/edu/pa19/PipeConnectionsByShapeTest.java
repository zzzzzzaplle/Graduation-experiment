package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class PipeConnectionsByShapeTest {

  private static void assertConnections(String rep, PipeShape shape, Direction... expected) {
    Pipe pipe = pipe(rep);
    assertEquals(shape, pipe.getShape());
    EList<Direction> connections = pipe.getConnections();
    assertEquals(expected.length, connections.size());
    for (Direction d : expected) {
      assertTrue(connections.contains(d), "expected connection " + d);
    }
    assertFalse(connections.contains(null));
  }

  @Test
  void test01_cross() {
    // 08_pipe_connections_by_shape-01
    assertConnections("CR", PipeShape.CROSS, Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT);
  }

  @Test
  void test02_vertical() {
    // 08_pipe_connections_by_shape-02
    assertConnections("VT", PipeShape.VERTICAL, Direction.UP, Direction.DOWN);
    EList<Direction> c = pipe("VT").getConnections();
    assertFalse(c.contains(Direction.LEFT));
    assertFalse(c.contains(Direction.RIGHT));
  }

  @Test
  void test03_topRight() {
    // 08_pipe_connections_by_shape-03
    assertConnections("TR", PipeShape.TOP_RIGHT, Direction.UP, Direction.RIGHT);
    EList<Direction> c = pipe("TR").getConnections();
    assertFalse(c.contains(Direction.DOWN));
    assertFalse(c.contains(Direction.LEFT));
  }

  @Test
  void test04_topLeft() {
    // 08_pipe_connections_by_shape-04
    assertConnections("TL", PipeShape.TOP_LEFT, Direction.UP, Direction.LEFT);
    EList<Direction> c = pipe("TL").getConnections();
    assertFalse(c.contains(Direction.DOWN));
    assertFalse(c.contains(Direction.RIGHT));
  }

  @Test
  void test05_bottomRight() {
    // 08_pipe_connections_by_shape-05
    assertConnections("BR", PipeShape.BOTTOM_RIGHT, Direction.DOWN, Direction.RIGHT);
    EList<Direction> c = pipe("BR").getConnections();
    assertFalse(c.contains(Direction.UP));
    assertFalse(c.contains(Direction.LEFT));
  }

  @Test
  void test06_bottomLeft() {
    // 08_pipe_connections_by_shape-06
    assertConnections("BL", PipeShape.BOTTOM_LEFT, Direction.DOWN, Direction.LEFT);
    EList<Direction> c = pipe("BL").getConnections();
    assertFalse(c.contains(Direction.UP));
    assertFalse(c.contains(Direction.RIGHT));
  }

  @Test
  void test07_horizontal() {
    // 08_pipe_connections_by_shape-07
    assertConnections("HZ", PipeShape.HORIZONTAL, Direction.LEFT, Direction.RIGHT);
    EList<Direction> c = pipe("HZ").getConnections();
    assertFalse(c.contains(Direction.UP));
    assertFalse(c.contains(Direction.DOWN));
  }
}
