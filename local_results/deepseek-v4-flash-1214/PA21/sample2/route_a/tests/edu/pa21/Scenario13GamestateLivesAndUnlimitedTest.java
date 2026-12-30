package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class Scenario13GamestateLivesAndUnlimitedTest {

  @Test
  void test13_gamestate_lives_and_unlimited_01() {
    // 13_gamestate_lives_and_unlimited-01
    GameState gameState = TestSupport.state(TestSupport.emptyBoard(2, 2), 3);

    assertEquals(5, gameState.increaseNumLives(2));
    assertEquals(5, gameState.getNumLives());
    assertFalse(gameState.hasUnlimitedLives());
    assertEquals(5, gameState.getnumLives());
    assertEquals(3, gameState.decreaseNumLives(2));
    assertEquals(2, gameState.decrementNumLives());
    assertEquals(0, gameState.decreaseNumLives(10));
    assertEquals(0, gameState.getNumLives());
  }

  @Test
  void test13_gamestate_lives_and_unlimited_02() {
    // 13_gamestate_lives_and_unlimited-02
    GameState gameState = TestSupport.state(TestSupport.emptyBoard(2, 2), -1);

    assertEquals(-1, gameState.increaseNumLives(2));
    assertEquals(-1, gameState.decreaseNumLives(2));
    assertEquals(-1, gameState.decrementNumLives());
    assertTrue(gameState.hasUnlimitedLives());
    assertEquals(Integer.MAX_VALUE, gameState.getnumLives());
    assertEquals(-1, gameState.getNumLives());
  }
}
