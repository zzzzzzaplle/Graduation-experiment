package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class ProcessActionPushTest {

  @Test
  void test15_process_action_push_01_validPush() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    Player player = TestFixtures.player(0);
    Box box = TestFixtures.box(0);
    TestFixtures.put(entities, 1, 1, player);
    TestFixtures.put(entities, 2, 1, box);
    TestFixtures.put(entities, 3, 1, TestFixtures.empty());
    GameState state = TestFixtures.state(5, 3, 2, entities, TestFixtures.pos(4, 2));
    TerminalSokobanGame game = TestFixtures.game(state);
    Move action = TestFixtures.right(0);

    ActionResult result = game.processAction(action);

    assertInstanceOf(Success.class, result);
    assertSame(action, result.getAction());
    assertSame(box, state.getEntity(TestFixtures.pos(3, 1)));
    assertSame(player, state.getEntity(TestFixtures.pos(2, 1)));
    assertEquals(1, state.getHistory().size());
    assertTrue(TestFixtures.hasNoMoves(state));
  }

  @Test
  void test15_process_action_push_02_blockedBehindBox() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.player(0));
    TestFixtures.put(entities, 2, 1, TestFixtures.box(0));
    TestFixtures.put(entities, 3, 1, TestFixtures.wall());
    GameState state = TestFixtures.state(5, 3, 2, entities, TestFixtures.pos(4, 2));
    TerminalSokobanGame game = TestFixtures.game(state);
    Move action = TestFixtures.right(0);

    ActionResult result = game.processAction(action);

    assertInstanceOf(Failed.class, result);
    assertFalse(((Failed) result).getReason().isEmpty());
    assertEquals(TestFixtures.pos(1, 1), state.getPlayerPositionById(0));
    assertInstanceOf(Box.class, state.getEntity(TestFixtures.pos(2, 1)));
    assertTrue(state.getHistory().isEmpty());
    assertTrue(TestFixtures.hasNoMoves(state));
  }

  @Test
  void test15_process_action_push_03_boxOfAnotherPlayer() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.player(0));
    TestFixtures.put(entities, 2, 1, TestFixtures.box(1));
    TestFixtures.put(entities, 3, 1, TestFixtures.empty());
    GameState state = TestFixtures.state(5, 3, 2, entities, TestFixtures.pos(4, 2));
    TerminalSokobanGame game = TestFixtures.game(state);
    Move action = TestFixtures.right(0);

    ActionResult result = game.processAction(action);

    assertInstanceOf(Failed.class, result);
    assertFalse(((Failed) result).getReason().isEmpty());
    assertEquals(TestFixtures.pos(1, 1), state.getPlayerPositionById(0));
    assertInstanceOf(Box.class, state.getEntity(TestFixtures.pos(2, 1)));
    assertEquals(1, ((Box) state.getEntity(TestFixtures.pos(2, 1))).getPlayerId());
    assertTrue(state.getHistory().isEmpty());
    assertTrue(TestFixtures.hasNoMoves(state));
  }
}
