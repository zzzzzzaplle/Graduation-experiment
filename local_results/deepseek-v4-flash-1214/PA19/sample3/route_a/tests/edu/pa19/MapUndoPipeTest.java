package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class MapUndoPipeTest {

  @Test
  void test01_undoFilledPipe() {
    // 16_map_undo_pipe-01
    Map map = map(5, 5, MAP_5_WATER);
    assertNull(fillable(map, 1, 2).getPipe());
    assertNull(fillable(map, 1, 3).getPipe());

    Pipe pipe = pipe("HZ");
    assertFalse(pipe.isFilled());
    assertTrue(map.tryPlacePipe(1, 2, pipe));
    assertSame(pipe, fillable(map, 1, 2).getPipe());

    map.fillBeginTile();
    assertTrue(map.getSourceCell().isFilled());
    map.fillTiles(1);
    assertTrue(pipe.isFilled());
    assertTrue(map.getFilledTiles().contains(coord(1, 2)));

    map.undo(coord(1, 2));
    assertNull(fillable(map, 1, 2).getPipe());
    assertFalse(pipe.isFilled());
    assertFalse(map.getFilledTiles().contains(coord(1, 2)));
    assertTrue(map.getFilledTiles().isEmpty());
  }

  @Test
  void test02_undoUnfilledPipe() {
    // 16_map_undo_pipe-02
    Map map = map(5, 5, MAP_5_WATER);
    assertNull(fillable(map, 1, 2).getPipe());
    assertNull(fillable(map, 1, 3).getPipe());

    Pipe pipe1 = pipe("HZ");
    Pipe pipe2 = pipe("VT");
    assertFalse(pipe1.isFilled());
    assertFalse(pipe2.isFilled());
    assertTrue(map.tryPlacePipe(1, 2, pipe1));
    assertSame(pipe1, fillable(map, 1, 2).getPipe());
    assertTrue(map.tryPlacePipe(1, 3, pipe2));
    assertSame(pipe2, fillable(map, 1, 3).getPipe());

    map.undo(coord(1, 2));
    assertNull(fillable(map, 1, 2).getPipe());
    assertFalse(pipe1.isFilled());
    assertFalse(map.getFilledTiles().contains(coord(1, 2)));
    assertSame(pipe2, fillable(map, 1, 3).getPipe());
  }
}
