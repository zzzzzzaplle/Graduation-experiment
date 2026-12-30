package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

class ProcessActionUndoTest {

  private TerminalSokobanGame newGame(GameState state) {
    TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
    game.setState(state);
    return game;
  }

  private GameState pushState(int quota) {
    GameState state = TestFixtures.state(5, 5, quota);
    TestFixtures.put(state, TestFixtures.pos(1, 1), TestFixtures.player(0));
    TestFixtures.put(state, TestFixtures.pos(2, 1), TestFixtures.box(0));
    TestFixtures.put(state, TestFixtures.pos(3, 1), TestFixtures.empty());
    return state;
  }

  private Right rightAction() {
    Right action = Pa22Factory.eINSTANCE.createRight();
    action.setInitiator(0);
    return action;
  }

  // 09_process_action_undo-01
  @Test
  void testUndoFailsWhenQuotaIsZero() {
    GameState state = TestFixtures.state(5, 5, 0);
    Position playerPosition = TestFixtures.pos(1, 1);
    Position boxPosition = TestFixtures.pos(2, 1);
    TestFixtures.put(state, playerPosition, TestFixtures.player(0));
    TestFixtures.put(state, boxPosition, TestFixtures.box(0));
    TerminalSokobanGame game = newGame(state);
    Map<Position, Entity> before = TestFixtures.snapshot(state);
    int historyBefore = state.getHistory().size();

    Undo undoAction = Pa22Factory.eINSTANCE.createUndo();
    undoAction.setInitiator(0);

    ActionResult result = game.processAction(undoAction);

    assertInstanceOf(Failed.class, result);
    String reason = ((Failed) result).getReason();
    assertNotNull(reason);
    assertFalse(reason.isEmpty());
    assertSame(undoAction, result.getAction());
    assertEquals(0, state.getUndoQuota());
    assertEquals(before, state.getEntities());
    assertEquals(historyBefore, state.getHistory().size());
  }

  // 09_process_action_undo-02
  @Test
  void testPushThenUndoWithUnlimitedQuota() {
    GameState state = pushState(-1);
    TerminalSokobanGame game = newGame(state);

    ActionResult pushResult = game.processAction(rightAction());
    assertInstanceOf(Success.class, pushResult);
    assertEquals(1, state.getHistory().size());
    assertInstanceOf(Player.class, state.getEntity(TestFixtures.pos(2, 1)));
    assertInstanceOf(Box.class, state.getEntity(TestFixtures.pos(3, 1)));

    Undo undoAction = Pa22Factory.eINSTANCE.createUndo();
    undoAction.setInitiator(0);
    ActionResult undoResult = game.processAction(undoAction);

    assertInstanceOf(Success.class, undoResult);
    assertInstanceOf(Box.class, state.getEntity(TestFixtures.pos(2, 1)));
    assertInstanceOf(Player.class, state.getEntity(TestFixtures.pos(1, 1)));
    assertEquals(-1, state.getUndoQuota());
  }

  // 09_process_action_undo-03
  @Test
  void testPushThenUndoWithPositiveQuota() {
    GameState state = pushState(2);
    TerminalSokobanGame game = newGame(state);

    ActionResult pushResult = game.processAction(rightAction());
    assertInstanceOf(Success.class, pushResult);
    assertEquals(1, state.getHistory().size());
    Entity pushedPlayer = state.getEntity(TestFixtures.pos(2, 1));
    Entity pushedBox = state.getEntity(TestFixtures.pos(3, 1));
    assertInstanceOf(Player.class, pushedPlayer);
    assertInstanceOf(Box.class, pushedBox);

    Undo undoAction = Pa22Factory.eINSTANCE.createUndo();
    undoAction.setInitiator(0);
    ActionResult undoResult = game.processAction(undoAction);

    assertInstanceOf(Success.class, undoResult);
    assertSame(undoAction, undoResult.getAction());
    assertInstanceOf(Box.class, state.getEntity(TestFixtures.pos(2, 1)));
    assertInstanceOf(Player.class, state.getEntity(TestFixtures.pos(1, 1)));
    assertInstanceOf(Empty.class, state.getEntity(TestFixtures.pos(3, 1)));
    assertTrue(state.getHistory().isEmpty());
    assertEquals(1, state.getUndoQuota());
  }
}
