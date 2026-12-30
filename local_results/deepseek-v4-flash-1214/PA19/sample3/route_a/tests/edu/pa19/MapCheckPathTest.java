package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class MapCheckPathTest {

  @Test
  void test01_unfilledHorizontalConnects() {
    // 19_map_check_path-01
    Map map = map(4, 4, MAP_4_WATER);
    assertEquals(Direction.RIGHT, map.getSourceCell().getPointingTo());
    assertEquals(Direction.RIGHT, map.getSinkCell().getPointingTo());
    assertNull(fillable(map, 1, 2).getPipe());

    Pipe pipe = pipe("HZ");
    assertFalse(pipe.isFilled());
    assertTrue(map.tryPlacePipe(1, 2, pipe));
    assertSame(pipe, fillable(map, 1, 2).getPipe());

    assertTrue(map.checkPath());
    assertSame(pipe, fillable(map, 1, 2).getPipe());
    assertFalse(pipe.isFilled());
    assertTrue(map.getFilledTiles().isEmpty());
  }

  @Test
  void test02_filledHorizontalConnects() {
    // 19_map_check_path-02
    Map map = map(4, 4, MAP_4_WATER);
    assertNull(fillable(map, 1, 2).getPipe());

    Pipe pipe = pipe("HZ");
    assertEquals(PipeShape.HORIZONTAL, pipe.getShape());
    pipe.setFilled(true);
    assertTrue(pipe.isFilled());
    assertTrue(map.tryPlacePipe(1, 2, pipe));
    assertSame(pipe, fillable(map, 1, 2).getPipe());

    assertTrue(map.checkPath());
    assertSame(pipe, fillable(map, 1, 2).getPipe());
    assertTrue(pipe.isFilled());
    assertTrue(map.getFilledTiles().isEmpty());
  }

  @Test
  void test03_emptyIntermediateCell() {
    // 19_map_check_path-03
    Map map = map(4, 4, MAP_4_WATER);
    assertNull(fillable(map, 1, 2).getPipe());
    assertNull(fillable(map, 1, 2).getPipe());

    assertFalse(map.checkPath());
    assertNull(fillable(map, 1, 2).getPipe());
    assertTrue(map.getFilledTiles().isEmpty());
  }

  @Test
  void test04_verticalPipeCannotConnect() {
    // 19_map_check_path-04
    Map map = map(4, 4, MAP_4_WATER);
    assertNull(fillable(map, 1, 2).getPipe());

    Pipe pipe = pipe("VT");
    assertFalse(pipe.isFilled());
    assertTrue(map.tryPlacePipe(1, 2, pipe));
    assertSame(pipe, fillable(map, 1, 2).getPipe());

    assertFalse(map.checkPath());
    assertSame(pipe, fillable(map, 1, 2).getPipe());
    assertFalse(pipe.isFilled());
    assertTrue(map.getFilledTiles().isEmpty());
  }
}
