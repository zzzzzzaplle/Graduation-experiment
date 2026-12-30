package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GameStateHasWonTest {

  @Test
  void test11_game_state_has_won_01() {
    final GameBoard board = Fixtures.emptyBoard(2, 2);
    Fixtures.placeGem(board, 0, 0);
    final GameState state = Fixtures.stateWith(board);

    assertFalse(state.hasWon());
  }

  @Test
  void test11_game_state_has_won_02() {
    final GameBoard board = Fixtures.emptyBoard(2, 2);
    final GameState state = Fixtures.stateWith(board);

    assertTrue(state.hasWon());
  }
}
