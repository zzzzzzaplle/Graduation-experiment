package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class Scenario14GamestateMoveAndDeathCountersTest {

  @Test
  void test14_gamestate_move_and_death_counters_01() {
    // 14_gamestate_move_and_death_counters-01
    GameState gameState = TestSupport.state(TestSupport.emptyBoard(2, 2), 3);
    int movesBefore = gameState.getNumMoves();

    int deaths = gameState.incrementNumDeaths();
    assertEquals(1, deaths);
    assertEquals(1, gameState.getNumDeaths());
    assertEquals(movesBefore, gameState.getNumMoves());
  }

  @Test
  void test14_gamestate_move_and_death_counters_02() {
    // 14_gamestate_move_and_death_counters-02
    GameState gameState = TestSupport.state(TestSupport.emptyBoard(2, 2), 3);
    int movesBefore = gameState.getNumMoves();

    int moves = gameState.incrementNumMoves();
    assertEquals(movesBefore + 1, moves);
    assertEquals(moves, gameState.getNumMoves());

    int deaths = gameState.incrementNumDeaths();
    assertEquals(1, deaths);
    assertEquals(1, gameState.getNumDeaths());
    assertEquals(moves, gameState.getNumMoves());
  }
}
