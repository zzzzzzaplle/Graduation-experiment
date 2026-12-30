package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class MapTryPlacePipeTest {

  @Test
  void test01_occupiedCell() {
    // 15_map_try_place_pipe-01
    Map map = map(4, 4, MAP_4_STD);
    assertNull(fillable(map, 1, 2).getPipe());

    Pipe pipe1 = pipe("HZ");
    Pipe pipe2 = pipe("VT");
    assertEquals(PipeShape.HORIZONTAL, pipe1.getShape());
    assertEquals(PipeShape.VERTICAL, pipe2.getShape());

    assertTrue(map.tryPlacePipe(1, 2, pipe1));
    assertEquals(PipeShape.HORIZONTAL, fillable(map, 1, 2).getPipe().getShape());

    assertFalse(map.tryPlacePipe(1, 2, pipe2));
    assertSame(pipe1, fillable(map, 1, 2).getPipe());
    assertFalse(pipe2.isFilled());
    boolean attached = false;
    for (int r = 0; r < map.getRows(); r++) {
      for (int c = 0; c < map.getCols(); c++) {
        Cell cell = map.getCell()[r][c];
        if (cell instanceof FillableCell && ((FillableCell) cell).getPipe() == pipe2) {
          attached = true;
        }
      }
    }
    assertFalse(attached);
  }

  @Test
  void test02_outsidePlayableArea() {
    // 15_map_try_place_pipe-02
    Map map = map(4, 4, MAP_4_STD);
    assertTrue(map.getCell()[1][2] instanceof FillableCell);
    assertNull(fillable(map, 1, 2).getPipe());

    Pipe pipe = pipe("HZ");
    assertFalse(pipe.isFilled());
    assertEquals(PipeShape.HORIZONTAL, pipe.getShape());

    assertFalse(map.tryPlacePipe(0, 1, pipe));
    assertTrue(map.getCell()[0][1] instanceof TerminationCell);
    assertNull(fillable(map, 1, 2).getPipe());
  }

  @Test
  void test03_boundaryWall() {
    // 15_map_try_place_pipe-03
    Map map = map(4, 4, MAP_4_STD);
    assertTrue(map.getCell()[1][0] instanceof Wall);

    Pipe pipe = pipe("HZ");
    assertFalse(pipe.isFilled());
    assertEquals(PipeShape.HORIZONTAL, pipe.getShape());

    assertFalse(map.tryPlacePipe(1, 0, pipe));
    assertTrue(map.getCell()[1][0] instanceof Wall);
    boolean found = false;
    for (int r = 0; r < map.getRows(); r++) {
      for (int c = 0; c < map.getCols(); c++) {
        Cell cell = map.getCell()[r][c];
        if (cell instanceof FillableCell && ((FillableCell) cell).getPipe() == pipe) {
          found = true;
        }
      }
    }
    assertFalse(found);
  }

  @Test
  void test04_terminationCell() {
    // 15_map_try_place_pipe-04
    Map map = map(4, 4, MAP_4_STD);
    Cell target = map.getCell()[2][2];
    assertTrue(target instanceof TerminationCell);
    assertEquals(TerminationType.SOURCE, ((TerminationCell) target).getType());

    Pipe pipe = pipe("HZ");
    assertFalse(pipe.isFilled());
    assertEquals(PipeShape.HORIZONTAL, pipe.getShape());

    assertFalse(map.tryPlacePipe(2, 2, pipe));
    assertTrue(map.getCell()[2][2] instanceof TerminationCell);
    assertEquals(TerminationType.SOURCE, ((TerminationCell) map.getCell()[2][2]).getType());
  }

  @Test
  void test05_emptyFillableCell() {
    // 15_map_try_place_pipe-05
    Map map = map(4, 4, MAP_4_STD);
    assertNull(fillable(map, 1, 2).getPipe());

    Pipe pipe = pipe("HZ");
    assertEquals(PipeShape.HORIZONTAL, pipe.getShape());
    assertFalse(pipe.isFilled());

    assertTrue(map.tryPlacePipe(1, 2, pipe));
    Cell target = map.getCell()[1][2];
    assertTrue(target instanceof FillableCell);
    assertSame(pipe, ((FillableCell) target).getPipe());
    assertEquals(1, target.getCoord().getRow());
    assertEquals(2, target.getCoord().getCol());
    assertFalse(pipe.isFilled());
    assertNull(fillable(map, 1, 1).getPipe());
  }
}
