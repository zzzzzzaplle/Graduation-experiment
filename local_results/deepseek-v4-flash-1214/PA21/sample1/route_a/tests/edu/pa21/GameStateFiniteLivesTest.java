package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class GameStateFiniteLivesTest {

  private GameState stateWithLives(final int lives) {
    final GameState state = Fixtures.stateWith(Fixtures.emptyBoard(2, 2));
    state.setNumLives(lives);
    return state;
  }

  @Test
  void test15_game_state_finite_lives_01() {
    final GameState state = stateWithLives(2);
    assertFalse(state.hasUnlimitedLives());
    assertEquals(2, state.getnumLives());
  }

  @Test
  void test15_game_state_finite_lives_02() {
    final GameState state = stateWithLives(3);
    assertEquals(1, state.decreaseNumLives(2));
    assertEquals(1, state.getNumLives());
  }

  @Test
  void test15_game_state_finite_lives_03() {
    final GameState state = stateWithLives(0);
    assertEquals(0, state.decrementNumLives());
    assertEquals(0, state.getNumLives());
  }

  @Test
  void test15_game_state_finite_lives_04() {
    final GameState state = stateWithLives(2);
    assertEquals(1, state.decrementNumLives());
    assertEquals(1, state.getNumLives());
  }

  @Test
  void test15_game_state_finite_lives_05() {
    final GameState state = stateWithLives(2);
    assertEquals(0, state.decreaseNumLives(10));
    assertEquals(0, state.getNumLives());
  }

  @Test
  void test15_game_state_finite_lives_06() {
    final GameState state = stateWithLives(2);
    assertEquals(5, state.increaseNumLives(3));
    assertEquals(5, state.getNumLives());
  }
}
