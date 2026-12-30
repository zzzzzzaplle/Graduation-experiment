package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class ShouldStopTest {

  @Test
  void test19_should_stop_01_winningState() {
    GameState state = TestFixtures.winningState(1);
    TerminalSokobanGame game = TestFixtures.game(state);

    assertTrue(state.isWin());
    assertTrue(game.shouldStop());
  }

  @Test
  void test19_should_stop_02_afterExit() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.player(0));
    TestFixtures.put(entities, 2, 1, TestFixtures.empty());
    GameState state = TestFixtures.state(4, 3, 1, entities, TestFixtures.pos(3, 2));
    TerminalSokobanGame game = TestFixtures.game(state);
    Exit action = TestFixtures.exit();

    ActionResult result = game.processAction(action);

    assertInstanceOf(Success.class, result);
    assertTrue(game.isIsExitSpecified());
    assertTrue(game.shouldStop());
  }

  @Test
  void test19_should_stop_03_neither() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.player(0));
    TestFixtures.put(entities, 2, 1, TestFixtures.empty());
    GameState state = TestFixtures.state(4, 3, 1, entities, TestFixtures.pos(3, 2));
    TerminalSokobanGame game = TestFixtures.game(state);

    assertFalse(state.isWin());
    assertFalse(game.isIsExitSpecified());
    assertFalse(game.shouldStop());
  }
}
