package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MapPlaceAndUndoPipeTest {

  private Pa19Helper helper;

  private static final String GRID =
      "#####\n"
      + "W...#\n"
      + "W>..<\n"
      + "W...#\n"
      + "#####";

  private static final String GRID_WALL_TARGET =
      "#####\n"
      + "WW..#\n"
      + "W>..<\n"
      + "W...#\n"
      + "#####";

  @BeforeEach
  void setUp() {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
  }

  private Cell[][] snapshotCells(Map map) {
    Cell[][] copy = new Cell[map.getRows()][map.getCols()];
    for (int r = 0; r < map.getRows(); r++) {
      for (int c = 0; c < map.getCols(); c++) {
        copy[r][c] = map.getCell()[r][c];
      }
    }
    return copy;
  }

  private Coordinate coord(int row, int col) {
    Coordinate coordinate = Pa19Factory.eINSTANCE.createCoordinate();
    coordinate.setRow(row);
    coordinate.setCol(col);
    return coordinate;
  }

  @Test
  void test_08_map_place_and_undo_pipe_01() {
    Map map = Pa19Factory.eINSTANCE.createMap();
    map.setRows(2);
    map.setCols(2);
    Cell[][] cells = new Cell[2][2];
    for (int r = 0; r < 2; r++) {
      for (int c = 0; c < 2; c++) {
        cells[r][c] = helper.createWall(coord(r, c));
      }
    }
    map.setCell(cells);
    Cell[][] before = snapshotCells(map);
    Pipe pipe = helper.pipeFromString("HZ");

    boolean placed = map.tryPlacePipe(1, 1, pipe);

    assertFalse(placed);
    assertSame(cells, map.getCell());
    for (int r = 0; r < 2; r++) {
      for (int c = 0; c < 2; c++) {
        assertSame(before[r][c], map.getCell()[r][c]);
      }
    }
  }

  @Test
  void test_08_map_place_and_undo_pipe_02() {
    Map map = helper.mapFromString(5, 5, GRID);
    Cell[][] before = snapshotCells(map);
    assertTrue(map.getCell()[1][1] instanceof FillableCell);
    Pipe pipe = helper.pipeFromString("HZ");

    boolean placed = map.tryPlacePipe(1, 1, pipe);

    assertTrue(placed);
    Cell target = map.getCell()[1][1];
    assertTrue(target instanceof FillableCell);
    assertSame(pipe, ((FillableCell) target).getPipe());
    for (int r = 0; r < 5; r++) {
      for (int c = 0; c < 5; c++) {
        if (r == 1 && c == 1) {
          continue;
        }
        assertSame(before[r][c], map.getCell()[r][c]);
      }
    }

    map.undo(coord(1, 1));

    assertNull(((FillableCell) map.getCell()[1][1]).getPipe());
    for (int r = 0; r < 5; r++) {
      for (int c = 0; c < 5; c++) {
        if (r == 1 && c == 1) {
          continue;
        }
        assertSame(before[r][c], map.getCell()[r][c]);
      }
    }
    boolean pipeStillOnBoard = false;
    for (int r = 0; r < 5; r++) {
      for (int c = 0; c < 5; c++) {
        Cell cell = map.getCell()[r][c];
        if (cell instanceof FillableCell && ((FillableCell) cell).getPipe() == pipe) {
          pipeStillOnBoard = true;
        }
      }
    }
    assertFalse(pipeStillOnBoard);
  }

  @Test
  void test_08_map_place_and_undo_pipe_03() {
    Map map = helper.mapFromString(5, 5, GRID_WALL_TARGET);
    Cell[][] before = snapshotCells(map);
    assertTrue(map.getCell()[1][1] instanceof Wall);
    Pipe pipe = helper.pipeFromString("HZ");

    boolean placed = map.tryPlacePipe(1, 1, pipe);

    assertFalse(placed);
    assertSame(before[1][1], map.getCell()[1][1]);
    for (int r = 0; r < 5; r++) {
      for (int c = 0; c < 5; c++) {
        assertSame(before[r][c], map.getCell()[r][c]);
      }
    }

    map.undo(coord(1, 1));

    assertSame(before[1][1], map.getCell()[1][1]);
    for (int r = 0; r < 5; r++) {
      for (int c = 0; c < 5; c++) {
        assertSame(before[r][c], map.getCell()[r][c]);
      }
    }
    assertEquals(5, map.getRows());
    assertEquals(5, map.getCols());
  }
}
