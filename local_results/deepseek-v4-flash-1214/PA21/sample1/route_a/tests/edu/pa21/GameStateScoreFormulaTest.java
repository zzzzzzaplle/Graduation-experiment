package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GameStateScoreFormulaTest {

  @Test
  void test13_game_state_score_formula_01() {
    final GameState state = Fixtures.stateWith(Fixtures.emptyBoard(2, 2));
    state.setInitialNumOfGems(0);
    state.setNumMoves(10);
    state.setNumDeaths(5);
    state.getMoveStack().setPopCount(3);

    assertEquals(-32, state.getScore());
    assertEquals(10, state.getNumMoves());
    assertEquals(5, state.getNumDeaths());
    assertEquals(3, state.getMoveStack().getPopCount());
  }

  @Test
  void test13_game_state_score_formula_02() {
    final GameState state = Fixtures.stateWith(Fixtures.emptyBoard(4, 4));
    state.setInitialNumOfGems(2);
    state.setNumMoves(3);
    state.setNumDeaths(1);
    state.getMoveStack().setPopCount(1);

    assertEquals(27, state.getScore());
    assertEquals(3, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertEquals(1, state.getMoveStack().getPopCount());
  }
}
