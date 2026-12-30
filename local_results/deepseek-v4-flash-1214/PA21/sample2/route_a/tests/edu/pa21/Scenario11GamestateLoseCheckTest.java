package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class Scenario11GamestateLoseCheckTest {

  @Test
  void test11_gamestate_lose_check_01() {
    // 11_gamestate_lose_check-01
    GameState gameState = TestSupport.state(TestSupport.emptyBoard(2, 2), 0);

    assertTrue(gameState.hasLost());
    assertEquals(0, gameState.getNumLives());
    assertEquals(0, gameState.getNumMoves());
    assertEquals(0, gameState.getNumDeaths());
  }

  @Test
  void test11_gamestate_lose_check_02() {
    // 11_gamestate_lose_check-02
    GameState gameState = TestSupport.state(TestSupport.emptyBoard(2, 2), 3);

    assertFalse(gameState.hasLost());
    assertEquals(3, gameState.getNumLives());
    assertEquals(0, gameState.getNumMoves());
    assertEquals(0, gameState.getNumDeaths());
  }

  @Test
  void test11_gamestate_lose_check_03() {
    // 11_gamestate_lose_check-03
    GameState gameState = TestSupport.state(TestSupport.emptyBoard(2, 2), -1);

    assertFalse(gameState.hasLost());
    assertEquals(-1, gameState.getNumLives());
    assertEquals(0, gameState.getNumMoves());
    assertEquals(0, gameState.getNumDeaths());
  }
}
