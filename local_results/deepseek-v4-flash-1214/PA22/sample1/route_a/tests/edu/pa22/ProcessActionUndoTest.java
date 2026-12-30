package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ProcessActionUndoTest {

  @Test
  void test16_process_action_undo_01_zeroQuota() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.player(0));
    TestFixtures.put(entities, 2, 1, TestFixtures.empty());
    GameState state = TestFixtures.state(4, 3, 0, entities, TestFixtures.pos(3, 2));
    state.move(TestFixtures.pos(1, 1), TestFixtures.pos(2, 1));
    TerminalSokobanGame game = TestFixtures.game(state);
    Map<Position, Entity> beforeEntities = new HashMap<>(state.getEntities());
    Map<Position, Position> beforeMoves = new HashMap<>(TestFixtures.moves(state));
    Undo action = TestFixtures.undo(0);

    ActionResult result = game.processAction(action);

    assertInstanceOf(Failed.class, result);
    assertFalse(((Failed) result).getReason().isEmpty());
    assertSame(action, result.getAction());
    assertEquals(0, state.getUndoQuota());
    assertEquals(beforeEntities, state.getEntities());
    assertTrue(state.getHistory().isEmpty());
    assertEquals(beforeMoves, TestFixtures.moves(state));
  }

  @Test
  void test16_process_action_undo_02_positiveQuotaWithCheckpoint() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    Box box = TestFixtures.box(0);
    Player player = TestFixtures.player(0);
    TestFixtures.put(entities, 1, 1, player);
    TestFixtures.put(entities, 2, 1, box);
    TestFixtures.put(entities, 3, 1, TestFixtures.empty());
    GameState state = TestFixtures.state(5, 3, 2, entities, TestFixtures.pos(4, 2));
    state.move(TestFixtures.pos(2, 1), TestFixtures.pos(3, 1));
    state.move(TestFixtures.pos(1, 1), TestFixtures.pos(2, 1));
    state.checkpoint();
    TerminalSokobanGame game = TestFixtures.game(state);
    Undo action = TestFixtures.undo(0);

    ActionResult result = game.processAction(action);

    assertInstanceOf(Success.class, result);
    assertSame(action, result.getAction());
    assertSame(box, state.getEntity(TestFixtures.pos(2, 1)));
    assertSame(player, state.getEntity(TestFixtures.pos(1, 1)));
    assertTrue(state.getHistory().isEmpty());
    assertEquals(1, state.getUndoQuota());
  }

  @Test
  void test16_process_action_undo_03_positiveQuotaNoCheckpoint() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    Player player = TestFixtures.player(0);
    TestFixtures.put(entities, 1, 1, player);
    TestFixtures.put(entities, 2, 1, TestFixtures.empty());
    GameState state = TestFixtures.state(4, 3, 2, entities, TestFixtures.pos(3, 2));
    state.move(TestFixtures.pos(1, 1), TestFixtures.pos(2, 1));
    TerminalSokobanGame game = TestFixtures.game(state);
    Undo action = TestFixtures.undo(0);

    ActionResult result = game.processAction(action);

    assertInstanceOf(Success.class, result);
    assertSame(action, result.getAction());
    assertSame(player, state.getEntity(TestFixtures.pos(1, 1)));
    assertTrue(state.getHistory().isEmpty());
    assertEquals(2, state.getUndoQuota());
  }
}
