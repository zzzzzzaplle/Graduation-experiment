package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class GameBoardTest
{
  @Test
  void getRowReturnsCellsInColumnOrder()
  {
    final GameBoard gb = TestFixtures.boardFromRows(
        "WWW",
        "P.G",
        "WWW");
    final Cell[][] board = gb.getBoard();

    final EList<Cell> row = gb.getRow(1);

    assertNotNull(row);
    assertEquals(3, row.size());
    assertSame(board[1][0], row.get(0));
    assertSame(board[1][1], row.get(1));
    assertSame(board[1][2], row.get(2));
  }

  @Test
  void getRowSupportsFirstAndLastRows()
  {
    final GameBoard gb = TestFixtures.boardFromRows(
        "WWW",
        "P.G",
        "WWW");
    final Cell[][] board = gb.getBoard();

    final EList<Cell> first = gb.getRow(0);
    final EList<Cell> last = gb.getRow(2);

    assertEquals(3, first.size());
    assertSame(board[0][0], first.get(0));
    assertSame(board[0][2], first.get(2));
    assertEquals(3, last.size());
    assertSame(board[2][0], last.get(0));
    assertSame(board[2][2], last.get(2));
  }

  @Test
  void getColReturnsCellsInRowOrder()
  {
    final GameBoard gb = TestFixtures.boardFromRows(
        "WWW",
        "P.G",
        "WWW");
    final Cell[][] board = gb.getBoard();

    final EList<Cell> col = gb.getCol(2);

    assertNotNull(col);
    assertEquals(3, col.size());
    assertSame(board[0][2], col.get(0));
    assertSame(board[1][2], col.get(1));
    assertSame(board[2][2], col.get(2));
  }

  @Test
  void getCell1ReturnsCellAtCoordinates()
  {
    final GameBoard gb = TestFixtures.boardFromRows(
        "WWW",
        "P.G",
        "WWW");
    final Cell[][] board = gb.getBoard();

    assertSame(board[0][0], gb.getCell1(0, 0));
    assertSame(board[1][1], gb.getCell1(1, 1));
    assertSame(board[1][2], gb.getCell1(1, 2));
    assertSame(board[2][2], gb.getCell1(2, 2));
  }

  @Test
  void getCell2ReturnsCellAtPosition()
  {
    final GameBoard gb = TestFixtures.boardFromRows(
        "WWW",
        "P.G",
        "WWW");
    final Cell[][] board = gb.getBoard();

    assertSame(board[0][1], gb.getCell2(TestFixtures.position(0, 1)));
    assertSame(board[1][0], gb.getCell2(TestFixtures.position(1, 0)));
    assertSame(board[2][1], gb.getCell2(TestFixtures.position(2, 1)));
  }

  @Test
  void getEntityCell2ReturnsEntityCellOrNull()
  {
    final GameBoard gb = TestFixtures.boardFromRows(
        "WGW",
        "P.M",
        "WWW");
    final Cell[][] board = gb.getBoard();

    assertSame(board[0][1], gb.getEntityCell2(0, 1));
    assertSame(board[1][0], gb.getEntityCell2(1, 0));
    assertSame(board[1][1], gb.getEntityCell2(1, 1));
    assertSame(board[1][2], gb.getEntityCell2(1, 2));

    assertNull(gb.getEntityCell2(0, 0));
    assertNull(gb.getEntityCell2(0, 2));
    assertNull(gb.getEntityCell2(-1, 0));
    assertNull(gb.getEntityCell2(0, -1));
    assertNull(gb.getEntityCell2(3, 0));
    assertNull(gb.getEntityCell2(0, 3));
  }

  @Test
  void getEntityCell1ReturnsEntityCellOrNull()
  {
    final GameBoard gb = TestFixtures.boardFromRows(
        "WGW",
        "P.M",
        "WWW");
    final Cell[][] board = gb.getBoard();

    assertSame(board[0][1], gb.getEntityCell1(TestFixtures.position(0, 1)));
    assertSame(board[1][0], gb.getEntityCell1(TestFixtures.position(1, 0)));
    assertSame(board[1][2], gb.getEntityCell1(TestFixtures.position(1, 2)));

    assertNull(gb.getEntityCell1(TestFixtures.position(0, 0)));
    assertNull(gb.getEntityCell1(TestFixtures.position(0, 2)));
    assertNull(gb.getEntityCell1(TestFixtures.position(-1, 1)));
    assertNull(gb.getEntityCell1(TestFixtures.position(1, -1)));
    assertNull(gb.getEntityCell1(TestFixtures.position(3, 1)));
    assertNull(gb.getEntityCell1(TestFixtures.position(1, 3)));
  }

  @Test
  void getNumGemsCountsOnlyGems()
  {
    final GameBoard gb = TestFixtures.boardFromRows(
        "GML",
        "P..",
        "G.W");

    assertEquals(2, gb.getNumGems());

    ((EntityCell) gb.getBoard()[0][0]).setEntity(null);
    assertEquals(1, gb.getNumGems());

    ((EntityCell) gb.getBoard()[2][0]).setEntity(null);
    assertEquals(0, gb.getNumGems());
  }

  @Test
  void getNumGemsReturnsZeroWhenNoGems()
  {
    final GameBoard gb = TestFixtures.boardFromRows(
        "WM.",
        "P..",
        "LLW");

    assertEquals(0, gb.getNumGems());
  }
}
