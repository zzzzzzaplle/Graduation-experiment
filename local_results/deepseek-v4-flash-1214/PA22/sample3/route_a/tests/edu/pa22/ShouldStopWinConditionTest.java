package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ShouldStopWinConditionTest {

  private TerminalSokobanGame newGame(GameState state) {
    TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
    game.setState(state);
    return game;
  }

  // 07_should_stop_win_condition-01
  @Test
  void testShouldStopFalseWhenNotWonAndNoExit() {
    GameState state = TestFixtures.state(5, 5, -1);
    Position d1 = TestFixtures.pos(1, 1);
    Position d2 = TestFixtures.pos(3, 1);
    state.getDestinations().add(d1);
    state.getDestinations().add(d2);
    TestFixtures.put(state, d1, TestFixtures.box(0));
    TestFixtures.put(state, d2, TestFixtures.empty());

    TerminalSokobanGame game = newGame(state);
    assertFalse(game.shouldStop());
    assertFalse(game.isIsExitSpecified());
  }

  // 07_should_stop_win_condition-02
  @Test
  void testShouldStopTrueWhenWon() {
    GameState state = TestFixtures.state(5, 5, -1);
    Position d1 = TestFixtures.pos(1, 1);
    Position d2 = TestFixtures.pos(3, 1);
    state.getDestinations().add(d1);
    state.getDestinations().add(d2);
    TestFixtures.put(state, d1, TestFixtures.box(0));
    TestFixtures.put(state, d2, TestFixtures.box(0));

    TerminalSokobanGame game = newGame(state);
    assertTrue(game.shouldStop());
    assertFalse(game.isIsExitSpecified());
  }
}
