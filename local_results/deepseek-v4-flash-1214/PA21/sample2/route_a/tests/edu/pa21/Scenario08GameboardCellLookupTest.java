package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

public class Scenario08GameboardCellLookupTest {

  private GameBoard createBoard() {
    Cell[][] cells = new Cell[3][4];
    for (int r = 0; r < 3; r++) {
      for (int c = 0; c < 4; c++) {
        cells[r][c] = TestSupport.entityCell(r, c, null);
      }
    }
    cells[0][0] = TestSupport.wall(0, 0);
    cells[0][1] = TestSupport.entityCell(0, 1, TestSupport.F.createGem());
    cells[1][1] = TestSupport.entityCell(1, 1, null);
    return TestSupport.board(3, 4, cells);
  }

  @Test
  void test08_gameboard_cell_lookup_01() {
    // 08_gameboard_cell_lookup-01
    GameBoard board = createBoard();
    Cell expectedCell = board.getBoard()[1][1];

    Cell cell = board.getCell1(1, 1);
    assertSame(expectedCell, cell);

    Cell cellByPosition = board.getCell2(TestSupport.pos(1, 1));
    assertSame(cell, cellByPosition);

    EntityCell entityCell = board.getEntityCell2(0, 0);
    assertNull(entityCell);
    assertSame(expectedCell, board.getBoard()[1][1]);
  }

  @Test
  void test08_gameboard_cell_lookup_02() {
    // 08_gameboard_cell_lookup-02
    GameBoard board = createBoard();
    Cell expectedCell = board.getBoard()[1][1];

    Cell cell = board.getCell1(1, 1);
    assertSame(expectedCell, cell);

    Cell cellByPosition = board.getCell2(TestSupport.pos(1, 1));
    assertSame(cell, cellByPosition);

    EntityCell entityCell = board.getEntityCell2(1, 1);
    assertSame(expectedCell, entityCell);
  }

  @Test
  void test08_gameboard_cell_lookup_03() {
    // 08_gameboard_cell_lookup-03
    GameBoard board = createBoard();
    Cell expectedCell = board.getBoard()[1][1];

    Cell cell = board.getCell1(1, 1);
    assertSame(expectedCell, cell);

    Cell cellByPosition = board.getCell2(TestSupport.pos(1, 1));
    assertSame(cell, cellByPosition);

    EntityCell entityCell = board.getEntityCell2(-1, 5);
    assertNull(entityCell);
    assertSame(expectedCell, board.getBoard()[1][1]);
  }
}
