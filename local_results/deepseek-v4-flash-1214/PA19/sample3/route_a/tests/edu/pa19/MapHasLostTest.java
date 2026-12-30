package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class MapHasLostTest {

  @Test
  void test01_latestFlowFilledNoNewPipe() {
    // 20_map_has_lost-01
    Map map = map(4, 4, MAP_4_WATER);
    Pipe pipe = pipe("HZ");
    assertFalse(pipe.isFilled());
    assertTrue(map.tryPlacePipe(1, 2, pipe));
    assertFalse(map.getSourceCell().isFilled());

    map.fillBeginTile();
    assertTrue(map.getSourceCell().isFilled());
    map.fillTiles(1);
    assertTrue(pipe.isFilled());
    assertEquals(1, map.getFilledTiles().size());

    map.fillTiles(1);
    assertEquals(1, map.getFilledTiles().size());

    assertTrue(map.hasLost());
    assertTrue(map.getSourceCell().isFilled());
    assertTrue(pipe.isFilled());
    assertEquals(1, map.getFilledTiles().size());
  }

  @Test
  void test02_sourceFilledButNoFlowUpdate() {
    // 20_map_has_lost-02
    Map map = map(4, 4, MAP_4_WATER);
    assertFalse(map.getSourceCell().isFilled());
    Pipe pipe = pipe("HZ");
    assertFalse(pipe.isFilled());
    assertTrue(map.tryPlacePipe(1, 2, pipe));

    map.fillBeginTile();
    assertTrue(map.getSourceCell().isFilled());

    assertFalse(map.hasLost());
    assertTrue(map.getSourceCell().isFilled());
    assertTrue(map.getFilledTiles().isEmpty());
  }

  @Test
  void test03_latestFlowFilledNewPipe() {
    // 20_map_has_lost-03
    Map map = map(4, 4, MAP_4_WATER);
    assertFalse(map.getSourceCell().isFilled());
    Pipe pipe = pipe("HZ");
    assertFalse(pipe.isFilled());
    assertTrue(map.tryPlacePipe(1, 2, pipe));

    map.fillBeginTile();
    assertTrue(map.getSourceCell().isFilled());
    map.fillTiles(1);
    assertTrue(pipe.isFilled());
    assertTrue(map.getFilledTiles().contains(coord(1, 2)));

    assertFalse(map.hasLost());
    assertEquals(1, map.getFilledTiles().size());
  }

  @Test
  void test04_waterHasNotStarted() {
    // 20_map_has_lost-04
    Map map = map(4, 4, MAP_4_WATER);
    assertFalse(map.getSourceCell().isFilled());
    Pipe pipe = pipe("HZ");
    assertFalse(pipe.isFilled());
    assertTrue(map.tryPlacePipe(1, 2, pipe));

    assertFalse(map.hasLost());
    assertFalse(map.getSourceCell().isFilled());
    assertTrue(map.getFilledTiles().isEmpty());
  }
}
