package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class MapFillTilesConnectionsTest {

  @Test
  void test01_bothHorizontalConnect() {
    // 18_map_fill_tiles_connections-01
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
  }

  @Test
  void test02_firstPipeDoesNotOpenToSource() {
    // 18_map_fill_tiles_connections-02
    Map map = map(5, 5, MAP_5_WATER);
    assertEquals(Direction.RIGHT, map.getSourceCell().getPointingTo());

    Pipe pipe1 = pipe("VT");
    Pipe pipe2 = pipe("HZ");
    assertTrue(map.tryPlacePipe(1, 2, pipe1));
    assertTrue(map.tryPlacePipe(1, 3, pipe2));

    map.fillBeginTile();
    assertTrue(map.getSourceCell().isFilled());
    map.fillTiles(2);
    assertFalse(pipe1.isFilled());
    assertFalse(pipe2.isFilled());
    assertTrue(map.getFilledTiles().isEmpty());
  }

  @Test
  void test03_secondPipeMisoriented() {
    // 18_map_fill_tiles_connections-03
    Map map = map(5, 5, MAP_5_WATER);
    assertEquals(Direction.RIGHT, map.getSourceCell().getPointingTo());

    Pipe pipe1 = pipe("HZ");
    Pipe pipe2 = pipe("VT");
    assertTrue(map.tryPlacePipe(1, 2, pipe1));
    assertTrue(map.tryPlacePipe(1, 3, pipe2));

    map.fillBeginTile();
    assertTrue(map.getSourceCell().isFilled());
    map.fillTiles(2);
    assertTrue(pipe1.isFilled());
    assertFalse(pipe2.isFilled());
    EList<Coordinate> filled = map.getFilledTiles();
    assertTrue(filled.contains(coord(1, 2)));
    assertFalse(filled.contains(coord(1, 3)));
  }
}
