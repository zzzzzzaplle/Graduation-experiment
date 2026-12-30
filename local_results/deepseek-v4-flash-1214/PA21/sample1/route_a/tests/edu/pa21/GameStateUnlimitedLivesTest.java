package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GameStateUnlimitedLivesTest {

  @Test
  void test14_game_state_unlimited_lives_01() {
    final GameState state = Fixtures.stateWith(Fixtures.emptyBoard(2, 2));
    state.setNumLives(-1);

    assertTrue(state.hasUnlimitedLives());
    assertEquals(Integer.MAX_VALUE, state.getnumLives());
    assertTrue(state.getNumLives() < 0);

    assertEquals(-1, state.increaseNumLives(2));
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());

    assertEquals(-1, state.decreaseNumLives(2));
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());

    assertEquals(-1, state.decrementNumLives());
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());
  }
}
