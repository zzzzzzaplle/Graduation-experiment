package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class GameBoardRowColCellsTest {

  private GameBoard board() {
    final GameBoard board = Fixtures.emptyBoard(3, 3);
    Fixtures.placeGem(board, 1, 1);
    return board;
  }

  @Test
  void test07_game_board_row_col_cells_01() {
    final GameBoard board = board();
    final Cell[][] before = board.getBoard().clone();

    final EList<Cell> row = board.getRow(1);
    assertEquals(3, row.size());
    for (int c = 0; c < 3; c++) {
      assertSame(board.getBoard()[1][c], row.get(c));
    }
    assertSame(before[1][1], board.getBoard()[1][1]);

    final EList<Cell> col = board.getCol(2);
    assertEquals(3, col.size());
    for (int r = 0; r < 3; r++) {
      assertSame(board.getBoard()[r][2], col.get(r));
    }
    assertSame(before[1][1], board.getBoard()[1][1]);

    final Cell cell = board.getCell1(1, 1);
    assertSame(board.getBoard()[1][1], cell);
  }

  @Test
  void test07_game_board_row_col_cells_02() {
    final GameBoard board = board();
    final Cell[][] before = board.getBoard().clone();

    final EList<Cell> row = board.getRow(1);
    assertEquals(3, row.size());
    for (int c = 0; c < 3; c++) {
      assertSame(board.getBoard()[1][c], row.get(c));
    }
    assertSame(before[1][1], board.getBoard()[1][1]);

    final EList<Cell> col = board.getCol(2);
    assertEquals(3, col.size());
    for (int r = 0; r < 3; r++) {
      assertSame(board.getBoard()[r][2], col.get(r));
    }
    assertSame(before[1][1], board.getBoard()[1][1]);

    final Cell cell = board.getCell2(Fixtures.pos(0, 0));
    assertSame(board.getBoard()[0][0], cell);
  }
}
