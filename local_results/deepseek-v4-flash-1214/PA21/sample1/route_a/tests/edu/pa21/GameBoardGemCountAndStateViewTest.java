package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class GameBoardGemCountAndStateViewTest {

  @Test
  void test10_game_board_gem_count_and_state_view_01() {
    final GameBoard board = Fixtures.emptyBoard(2, 2);
    final GameState state = Fixtures.stateWith(board);

    assertEquals(0, board.getNumGems());
    assertEquals(0, board.getNumGems());
    assertEquals(0, state.getNumGems());
    assertEquals(board.getNumGems(), state.getNumGems());

    final GameBoardView view = state.getGameBoardView();
    assertNotNull(view);
    assertSame(board, view.getGameBoard());
  }

  @Test
  void test10_game_board_gem_count_and_state_view_02() {
    final GameBoard board = Fixtures.emptyBoard(2, 2);
    Fixtures.placeGem(board, 0, 0);
    Fixtures.placeGem(board, 1, 1);
    final GameState state = Fixtures.stateWith(board);

    assertEquals(2, board.getNumGems());
    assertEquals(2, board.getNumGems());
    assertEquals(2, state.getNumGems());
    assertEquals(board.getNumGems(), state.getNumGems());

    final GameBoardView view = state.getGameBoardView();
    assertNotNull(view);
    assertSame(board, view.getGameBoard());
  }
}
