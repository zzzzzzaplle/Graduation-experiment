package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PipeConnectionsAndCellRenderingTest {

  private Pa19Helper helper;

  @BeforeEach
  void setUp() {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
  }

  private List<Direction> expectedConnections(PipeShape shape) {
    switch (shape) {
      case HORIZONTAL:
        return Arrays.asList(Direction.LEFT, Direction.RIGHT);
      case VERTICAL:
        return Arrays.asList(Direction.UP, Direction.DOWN);
      case TOP_LEFT:
        return Arrays.asList(Direction.UP, Direction.LEFT);
      case TOP_RIGHT:
        return Arrays.asList(Direction.UP, Direction.RIGHT);
      case BOTTOM_LEFT:
        return Arrays.asList(Direction.DOWN, Direction.LEFT);
      case BOTTOM_RIGHT:
        return Arrays.asList(Direction.DOWN, Direction.RIGHT);
      case CROSS:
        return Arrays.asList(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT);
      default:
        throw new IllegalStateException("Unknown shape: " + shape);
    }
  }

  private Pipe newPipe(PipeShape shape, boolean filled) {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(shape);
    pipe.setFilled(filled);
    return pipe;
  }

  @Test
  void test_06_pipe_connections_and_cell_rendering_01() {
    for (PipeShape shape : PipeShape.VALUES) {
      Pipe pipe = newPipe(shape, false);
      EList<Direction> connections = pipe.getConnections();
      assertNotNull(connections);
      List<Direction> expected = expectedConnections(shape);
      if (shape == PipeShape.CROSS) {
        assertEquals(4, connections.size());
      } else {
        assertEquals(2, connections.size());
      }
      assertEquals(expected.size(), connections.size());
      for (Direction dir : expected) {
        assertTrue(connections.contains(dir));
      }
      assertFalse(pipe.isFilled());
    }

    Coordinate coord = Pa19Factory.eINSTANCE.createCoordinate();
    coord.setRow(1);
    coord.setCol(1);
    FillableCell cell = helper.createFillableCell(coord, null);
    assertNull(cell.getPipe());
    assertEquals('.', cell.toSingleChar());
    assertNull(cell.getPipe());
  }

  @Test
  void test_06_pipe_connections_and_cell_rendering_02() {
    for (PipeShape shape : PipeShape.VALUES) {
      for (boolean filled : new boolean[] {false, true}) {
        Pipe pipe = newPipe(shape, filled);
        Coordinate coord = Pa19Factory.eINSTANCE.createCoordinate();
        coord.setRow(1);
        coord.setCol(1);
        FillableCell cell = helper.createFillableCell(coord, pipe);
        char rendered = cell.toSingleChar();
        assertEquals(pipe.toSingleChar(), rendered);
        assertEquals(shape.getCharByState(filled), rendered);
      }
    }
    assertEquals(PipePatterns.Unfilled.HORIZONTAL,
        newPipe(PipeShape.HORIZONTAL, false).toSingleChar());
    assertEquals(PipePatterns.Filled.CROSS,
        newPipe(PipeShape.CROSS, true).toSingleChar());
  }
}
