package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

class ProcessActionInvalidAndExitTest {

  private TerminalSokobanGame newGame(GameState state) {
    TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
    game.setState(state);
    return game;
  }

  private GameState baseState() {
    GameState state = TestFixtures.state(5, 5, 2);
    Position d1 = TestFixtures.pos(1, 1);
    Position d2 = TestFixtures.pos(3, 1);
    state.getDestinations().add(d1);
    state.getDestinations().add(d2);
    TestFixtures.put(state, TestFixtures.pos(2, 2), TestFixtures.player(0));
    TestFixtures.put(state, d1, TestFixtures.box(0));
    TestFixtures.put(state, d2, TestFixtures.empty());
    return state;
  }

  // 06_process_action_invalid_and_exit-01
  @Test
  void testInvalidInputFailsWithoutStateChange() {
    GameState state = baseState();
    TerminalSokobanGame game = newGame(state);
    Map<Position, Entity> before = TestFixtures.snapshot(state);
    int historyBefore = state.getHistory().size();
    int quotaBefore = state.getUndoQuota();

    InvalidInput action = Pa22Factory.eINSTANCE.createInvalidInput();
    action.setInitiator(-1);
    action.setMessage(StringResources.INVALID_INPUT_MESSAGE);

    ActionResult result = game.processAction(action);

    assertInstanceOf(Failed.class, result);
    String reason = ((Failed) result).getReason();
    assertNotNull(reason);
    assertFalse(reason.isEmpty());
    assertSame(action, result.getAction());
    assertFalse(game.isIsExitSpecified());
    assertEquals(before, state.getEntities());
    assertEquals(historyBefore, state.getHistory().size());
    assertEquals(quotaBefore, state.getUndoQuota());

    assertFalse(game.shouldStop());
  }

  // 06_process_action_invalid_and_exit-02
  @Test
  void testExitSucceedsAndStopsGame() {
    GameState state = baseState();
    TerminalSokobanGame game = newGame(state);
    Map<Position, Entity> before = TestFixtures.snapshot(state);
    int quotaBefore = state.getUndoQuota();
    Exit action = Pa22Factory.eINSTANCE.createExit();

    ActionResult result = game.processAction(action);

    assertInstanceOf(Success.class, result);
    assertSame(action, result.getAction());
    assertTrue(game.isIsExitSpecified());
    assertEquals(before, state.getEntities());
    assertEquals(quotaBefore, state.getUndoQuota());

    assertTrue(game.shouldStop());
  }
}
