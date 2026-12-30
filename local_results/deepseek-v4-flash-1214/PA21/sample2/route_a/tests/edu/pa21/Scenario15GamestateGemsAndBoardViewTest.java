package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

public class Scenario15GamestateGemsAndBoardViewTest {

  @Test
  void test15_gamestate_gems_and_board_view_01() {
    // 15_gamestate_gems_and_board_view-01
    Cell[][] cells = new Cell[2][2];
    for (int r = 0; r < 2; r++) {
      for (int c = 0; c < 2; c++) {
        cells[r][c] = TestSupport.entityCell(r, c, null);
      }
    }
    cells[0][0] = TestSupport.entityCell(0, 0, TestSupport.F.createGem());
    cells[1][1] = TestSupport.entityCell(1, 1, TestSupport.F.createGem());
    GameBoard board = TestSupport.board(2, 2, cells);
    GameState gameState = TestSupport.state(board, 3);

    assertEquals(2, gameState.getNumGems());
    assertEquals(board.getNumGems(), gameState.getNumGems());

    GameBoardView view = gameState.getGameBoardView();
    assertNotNull(view);
    assertSame(gameState.getGameBoard(), view.getGameBoard());
    assertEquals(2, gameState.getNumGems());
    assertSame(board, gameState.getGameBoard());
  }
}
