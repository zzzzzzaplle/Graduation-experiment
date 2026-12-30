package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class MapFillTilesDistanceTest {

  @Test
  void test01_distanceZeroOrNegative() {
    // 17_map_fill_tiles_distance-01
    Map map = map(5, 5, MAP_5_WATER);
    assertEquals(Direction.RIGHT, map.getSourceCell().getPointingTo());

    Pipe pipe1 = pipe("HZ");
    Pipe pipe2 = pipe("HZ");
    assertTrue(map.tryPlacePipe(1, 2, pipe1));
    assertTrue(map.tryPlacePipe(1, 3, pipe2));

    map.fillBeginTile();
    assertTrue(map.getSourceCell().isFilled());
    map.fillTiles(0);
    assertFalse(pipe1.isFilled());
    assertFalse(pipe2.isFilled());
    assertTrue(map.getFilledTiles().isEmpty());
  }

  @Test
  void test02_distanceOne() {
    // 17_map_fill_tiles_distance-02
    Map map = map(5, 5, MAP_5_WATER);
    assertEquals(Direction.RIGHT, map.getSourceCell().getPointingTo());

    Pipe pipe1 = pipe("HZ");
    Pipe pipe2 = pipe("HZ");
    assertTrue(map.tryPlacePipe(1, 2, pipe1));
    assertTrue(map.tryPlacePipe(1, 3, pipe2));

    map.fillBeginTile();
    assertTrue(map.getSourceCell().isFilled());
    map.fillTiles(1);
    assertTrue(pipe1.isFilled());
    assertFalse(pipe2.isFilled());
    EList<Coordinate> filled = map.getFilledTiles();
    assertTrue(filled.contains(coord(1, 2)));
    assertFalse(filled.contains(coord(1, 3)));
    assertEquals(1, filled.size());
    assertEquals(0, map.getPrevFilledTiles());
    assertEquals(Integer.valueOf(1), map.getPrevFilledDistance());
  }

  @Test
  void test03_distanceTwo() {
    // 17_map_fill_tiles_distance-03
    Map map = map(5, 5, MAP_5_WATER);
    assertEquals(Direction.RIGHT, map.getSourceCell().getPointingTo());

    Pipe pipe1 = pipe("HZ");
    Pipe pipe2 = pipe("HZ");
    assertTrue(map.tryPlacePipe(1, 2, pipe1));
    assertTrue(map.tryPlacePipe(1, 3, pipe2));

    map.fillBeginTile();
    assertTrue(map.getSourceCell().isFilled());
    map.fillTiles(2);
    assertTrue(pipe1.isFilled());
    assertTrue(pipe2.isFilled());
    EList<Coordinate> filled = map.getFilledTiles();
    assertTrue(filled.contains(coord(1, 2)));
    assertTrue(filled.contains(coord(1, 3)));
    assertEquals(2, filled.size());
    assertEquals(Integer.valueOf(2), map.getPrevFilledDistance());

    map.fillTiles(2);
    assertEquals(2, map.getFilledTiles().size());
    assertEquals(1, map.getFilledTiles().stream().filter(c -> c.equals(coord(1, 2))).count());
    assertEquals(1, map.getFilledTiles().stream().filter(c -> c.equals(coord(1, 3))).count());
    assertEquals(2, map.getPrevFilledTiles());
    assertEquals(Integer.valueOf(2), map.getPrevFilledDistance());
  }
}
