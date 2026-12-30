package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ProcessActionExitTest {

  @Test
  void test17_process_action_exit_01_winningState() {
    GameState state = TestFixtures.winningState(1);
    TerminalSokobanGame game = TestFixtures.game(state);
    Map<Position, Entity> before = new HashMap<>(state.getEntities());
    Exit action = TestFixtures.exit();

    ActionResult result = game.processAction(action);

    assertInstanceOf(Success.class, result);
    assertSame(action, result.getAction());
    assertTrue(game.isIsExitSpecified());
    assertTrue(game.shouldStop());
    assertEquals(before, state.getEntities());
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  void test17_process_action_exit_02_notWonState() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.player(0));
    TestFixtures.put(entities, 2, 1, TestFixtures.empty());
    GameState state = TestFixtures.state(4, 3, 1, entities, TestFixtures.pos(3, 2));
    TerminalSokobanGame game = TestFixtures.game(state);
    Map<Position, Entity> before = new HashMap<>(state.getEntities());
    Exit action = TestFixtures.exit();

    ActionResult result = game.processAction(action);

    assertInstanceOf(Success.class, result);
    assertSame(action, result.getAction());
    assertTrue(game.isIsExitSpecified());
    assertTrue(game.shouldStop());
    assertEquals(before, state.getEntities());
    assertTrue(state.getHistory().isEmpty());
  }
}
