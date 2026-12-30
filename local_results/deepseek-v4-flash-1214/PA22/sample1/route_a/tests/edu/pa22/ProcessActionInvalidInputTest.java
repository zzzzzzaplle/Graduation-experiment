package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ProcessActionInvalidInputTest {

  private void assertInvalidInputFails(String message) {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.player(0));
    TestFixtures.put(entities, 2, 1, TestFixtures.empty());
    GameState state = TestFixtures.state(4, 3, 1, entities, TestFixtures.pos(3, 2));
    TerminalSokobanGame game = TestFixtures.game(state);
    Map<Position, Entity> beforeEntities = new HashMap<>(state.getEntities());
    InvalidInput action = TestFixtures.invalid(message);

    ActionResult result = game.processAction(action);

    assertInstanceOf(Failed.class, result);
    assertFalse(((Failed) result).getReason().isEmpty());
    assertSame(action, result.getAction());
    assertFalse(game.isIsExitSpecified());
    assertEquals(beforeEntities, state.getEntities());
    assertTrue(state.getHistory().isEmpty());
    assertTrue(TestFixtures.hasNoMoves(state));
  }

  @Test
  void test18_process_action_invalid_input_01_emptyMessage() {
    assertInvalidInputFails("");
  }

  @Test
  void test18_process_action_invalid_input_02_nonEmptyMessage() {
    assertInvalidInputFails("bogus");
  }
}
