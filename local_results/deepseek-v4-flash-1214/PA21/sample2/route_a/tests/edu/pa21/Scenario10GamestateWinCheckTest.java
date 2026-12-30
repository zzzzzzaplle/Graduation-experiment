package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class Scenario10GamestateWinCheckTest {

  @Test
  void test10_gamestate_win_check_01() {
    // 10_gamestate_win_check-01
    Cell[][] cells = new Cell[2][2];
    for (int r = 0; r < 2; r++) {
      for (int c = 0; c < 2; c++) {
        cells[r][c] = TestSupport.entityCell(r, c, null);
      }
    }
    cells[0][0] = TestSupport.entityCell(0, 0, TestSupport.F.createGem());
    GameBoard board = TestSupport.board(2, 2, cells);
    GameState gameState = TestSupport.state(board, 3);
    int gemsBefore = board.getNumGems();

    assertFalse(gameState.hasWon());
    assertEquals(gemsBefore, board.getNumGems());
    assertEquals(3, gameState.getNumLives());
  }

  @Test
  void test10_gamestate_win_check_02() {
    // 10_gamestate_win_check-02
    GameBoard board = TestSupport.emptyBoard(2, 2);
    GameState gameState = TestSupport.state(board, 3);
    int gemsBefore = board.getNumGems();

    assertTrue(gameState.hasWon());
    assertEquals(gemsBefore, board.getNumGems());
    assertEquals(0, board.getNumGems());
    assertEquals(3, gameState.getNumLives());
  }
}
