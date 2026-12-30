package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

public class Scenario09GameboardEntitycellAndGemsTest {

  private GameBoard createBoard() {
    Cell[][] cells = new Cell[3][4];
    for (int r = 0; r < 3; r++) {
      for (int c = 0; c < 4; c++) {
        cells[r][c] = TestSupport.entityCell(r, c, null);
      }
    }
    cells[0][0] = TestSupport.wall(0, 0);
    cells[0][1] = TestSupport.entityCell(0, 1, TestSupport.F.createGem());
    cells[1][2] = TestSupport.entityCell(1, 2, TestSupport.F.createGem());
    return TestSupport.board(3, 4, cells);
  }

  @Test
  void test09_gameboard_entitycell_and_gems_01() {
    // 09_gameboard_entitycell_and_gems-01
    GameBoard board = createBoard();
    assertEquals(2, board.getNumGems());
    assertNull(board.getEntityCell1(TestSupport.pos(0, 0)));
  }

  @Test
  void test09_gameboard_entitycell_and_gems_02() {
    // 09_gameboard_entitycell_and_gems-02
    GameBoard board = createBoard();
    assertEquals(2, board.getNumGems());
    EntityCell entityCell = board.getEntityCell1(TestSupport.pos(0, 1));
    assertSame(board.getBoard()[0][1], entityCell);
  }

  @Test
  void test09_gameboard_entitycell_and_gems_03() {
    // 09_gameboard_entitycell_and_gems-03
    GameBoard board = createBoard();
    assertEquals(2, board.getNumGems());
    assertNull(board.getEntityCell1(TestSupport.pos(9, 9)));
  }
}
