package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ProcessActionMoveTest {

  @Test
  void test14_process_action_move_01_validPlainMove() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.player(0));
    TestFixtures.put(entities, 2, 1, TestFixtures.empty());
    GameState state = TestFixtures.state(4, 3, 2, entities, TestFixtures.pos(3, 2));
    TerminalSokobanGame game = TestFixtures.game(state);
    Move action = TestFixtures.right(0);

    ActionResult result = game.processAction(action);

    assertInstanceOf(Success.class, result);
    assertSame(action, result.getAction());
    assertEquals(TestFixtures.pos(2, 1), state.getPlayerPositionById(0));
    assertEquals(TestFixtures.pos(2, 1), TestFixtures.moves(state).get(TestFixtures.pos(1, 1)));
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  void test14_process_action_move_02_targetWall() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.player(0));
    TestFixtures.put(entities, 2, 1, TestFixtures.wall());
    GameState state = TestFixtures.state(4, 3, 2, entities, TestFixtures.pos(3, 2));
    TerminalSokobanGame game = TestFixtures.game(state);
    Move action = TestFixtures.right(0);

    ActionResult result = game.processAction(action);

    assertInstanceOf(Failed.class, result);
    assertFalse(((Failed) result).getReason().isEmpty());
    assertSame(action, result.getAction());
    assertEquals(TestFixtures.pos(1, 1), state.getPlayerPositionById(0));
    assertTrue(TestFixtures.hasNoMoves(state));
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  void test14_process_action_move_03_missingInitiator() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.player(0));
    TestFixtures.put(entities, 2, 1, TestFixtures.empty());
    GameState state = TestFixtures.state(4, 3, 2, entities, TestFixtures.pos(3, 2));
    TerminalSokobanGame game = TestFixtures.game(state);
    Map<Position, Entity> before = new HashMap<>(state.getEntities());
    Move action = TestFixtures.right(5);

    ActionResult result = game.processAction(action);

    assertInstanceOf(Failed.class, result);
    assertNotNull(((Failed) result).getReason());
    assertFalse(((Failed) result).getReason().isEmpty());
    assertSame(action, result.getAction());
    assertEquals(before, state.getEntities());
    assertTrue(TestFixtures.hasNoMoves(state));
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  void test14_process_action_move_04_targetOtherPlayer() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.player(0));
    TestFixtures.put(entities, 2, 1, TestFixtures.player(1));
    GameState state = TestFixtures.state(4, 3, 2, entities, TestFixtures.pos(3, 2));
    TerminalSokobanGame game = TestFixtures.game(state);
    Move action = TestFixtures.right(0);

    ActionResult result = game.processAction(action);

    assertInstanceOf(Failed.class, result);
    assertFalse(((Failed) result).getReason().isEmpty());
    assertEquals(TestFixtures.pos(1, 1), state.getPlayerPositionById(0));
    assertEquals(TestFixtures.pos(2, 1), state.getPlayerPositionById(1));
    assertTrue(TestFixtures.hasNoMoves(state));
    assertTrue(state.getHistory().isEmpty());
  }
}
