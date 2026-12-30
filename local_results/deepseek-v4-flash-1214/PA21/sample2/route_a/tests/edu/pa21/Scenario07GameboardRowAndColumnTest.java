package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class Scenario07GameboardRowAndColumnTest {

  @Test
  void test07_gameboard_row_and_column_01() {
    // 07_gameboard_row_and_column-01
    Cell[][] cells = new Cell[3][4];
    for (int r = 0; r < 3; r++) {
      for (int c = 0; c < 4; c++) {
        cells[r][c] = TestSupport.entityCell(r, c, null);
      }
    }
    GameBoard board = TestSupport.board(3, 4, cells);

    EList<Cell> row = board.getRow(0);
    assertEquals(4, row.size());
    for (int c = 0; c < 4; c++) {
      assertSame(cells[0][c], row.get(c));
    }
    for (int r = 0; r < 3; r++) {
      for (int c = 0; c < 4; c++) {
        assertSame(cells[r][c], board.getBoard()[r][c]);
      }
    }

    EList<Cell> col = board.getCol(1);
    assertEquals(3, col.size());
    for (int r = 0; r < 3; r++) {
      assertSame(cells[r][1], col.get(r));
    }
    for (int r = 0; r < 3; r++) {
      for (int c = 0; c < 4; c++) {
        assertSame(cells[r][c], board.getBoard()[r][c]);
      }
    }
  }
}
