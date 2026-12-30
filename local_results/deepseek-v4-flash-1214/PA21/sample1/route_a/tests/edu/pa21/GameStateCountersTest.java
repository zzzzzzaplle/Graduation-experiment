package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GameStateCountersTest {

  @Test
  void test16_game_state_counters_01() {
    final GameState state = Fixtures.stateWith(Fixtures.emptyBoard(2, 2));
    state.setNumMoves(0);
    state.setNumDeaths(0);

    assertEquals(1, state.incrementNumMoves());
    assertEquals(1, state.getNumMoves());

    assertEquals(1, state.incrementNumDeaths());
    assertEquals(1, state.getNumDeaths());
    assertEquals(1, state.getNumMoves());
  }

  @Test
  void test16_game_state_counters_02() {
    final GameState state = Fixtures.stateWith(Fixtures.emptyBoard(2, 2));
    state.setNumMoves(3);
    state.setNumDeaths(2);

    assertEquals(4, state.incrementNumMoves());
    assertEquals(4, state.getNumMoves());

    assertEquals(3, state.incrementNumDeaths());
    assertEquals(3, state.getNumDeaths());
    assertEquals(4, state.getNumMoves());
  }
}
