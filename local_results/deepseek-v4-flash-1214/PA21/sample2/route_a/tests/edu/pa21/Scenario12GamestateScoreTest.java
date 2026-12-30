package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class Scenario12GamestateScoreTest {

  private GameBoard threeByFourBoard(int gemCount) {
    Cell[][] cells = new Cell[3][4];
    int placed = 0;
    for (int r = 0; r < 3; r++) {
      for (int c = 0; c < 4; c++) {
        if (placed < gemCount) {
          cells[r][c] = TestSupport.entityCell(r, c, TestSupport.F.createGem());
          placed++;
        } else {
          cells[r][c] = TestSupport.entityCell(r, c, null);
        }
      }
    }
    return TestSupport.board(3, 4, cells);
  }

  @Test
  void test12_gamestate_score_01() {
    // 12_gamestate_score-01
    GameBoard board = threeByFourBoard(1);
    GameState gameState = TestSupport.state(board, 3, 2);
    gameState.setNumMoves(3);
    gameState.setNumDeaths(1);
    gameState.getMoveStack().setPopCount(2);

    int score = gameState.getScore();
    assertEquals(11, score);
    assertEquals(3, gameState.getNumMoves());
    assertEquals(1, gameState.getNumDeaths());
    assertEquals(2, gameState.getMoveStack().getPopCount());
    assertEquals(1, board.getNumGems());
  }

  @Test
  void test12_gamestate_score_02() {
    // 12_gamestate_score-02
    GameBoard board = threeByFourBoard(2);
    GameState gameState = TestSupport.state(board, 3, 2);

    int score = gameState.getScore();
    assertEquals(12, score);
    assertEquals(0, gameState.getNumMoves());
    assertEquals(0, gameState.getNumDeaths());
    assertEquals(0, gameState.getMoveStack().getPopCount());
    assertEquals(2, board.getNumGems());
  }
}
