package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GameStateHasLostTest {

  @Test
  void test12_game_state_has_lost_01() {
    final GameState state = Fixtures.stateWith(Fixtures.emptyBoard(2, 2));
    state.setNumLives(2);
    assertFalse(state.hasLost());
  }

  @Test
  void test12_game_state_has_lost_02() {
    final GameState state = Fixtures.stateWith(Fixtures.emptyBoard(2, 2));
    state.setNumLives(0);
    assertTrue(state.hasLost());
  }

  @Test
  void test12_game_state_has_lost_03() {
    final GameState state = Fixtures.stateWith(Fixtures.emptyBoard(2, 2));
    state.setNumLives(-1);
    assertFalse(state.hasLost());
  }
}
