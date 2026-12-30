package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class GameStateUndoTest {

  private GameState pushedState(int quota) {
    Map<Position, Entity> entities = TestFixtures.newMap();
    Box box = TestFixtures.box(0);
    Player player = TestFixtures.player(0);
    TestFixtures.put(entities, 1, 1, player);
    TestFixtures.put(entities, 2, 1, box);
    TestFixtures.put(entities, 3, 1, TestFixtures.empty());
    GameState state = TestFixtures.state(4, 3, quota, entities, TestFixtures.pos(3, 2));
    state.move(TestFixtures.pos(2, 1), TestFixtures.pos(3, 1));
    state.move(TestFixtures.pos(1, 1), TestFixtures.pos(2, 1));
    state.checkpoint();
    return state;
  }

  private void assertPushReverted(GameState state, Box box, Player player) {
    assertSame(box, state.getEntity(TestFixtures.pos(2, 1)));
    assertSame(player, state.getEntity(TestFixtures.pos(1, 1)));
    assertInstanceOf(Empty.class, state.getEntity(TestFixtures.pos(3, 1)));
  }

  @Test
  void test09_gamestate_undo_01_positiveQuotaWithCheckpoint() {
    GameState state = pushedState(2);
    Box box = (Box) state.getEntity(TestFixtures.pos(3, 1));
    Player player = (Player) state.getEntity(TestFixtures.pos(2, 1));
    assertEquals(1, state.getHistory().size());

    state.undo();

    assertPushReverted(state, box, player);
    assertTrue(state.getHistory().isEmpty());
    assertTrue(TestFixtures.hasNoMoves(state));
    assertEquals(1, state.getUndoQuota());
  }

  @Test
  void test09_gamestate_undo_02_unlimitedQuotaWithCheckpoint() {
    GameState state = pushedState(-1);
    Box box = (Box) state.getEntity(TestFixtures.pos(3, 1));
    Player player = (Player) state.getEntity(TestFixtures.pos(2, 1));
    assertEquals(1, state.getHistory().size());

    state.undo();

    assertPushReverted(state, box, player);
    assertTrue(state.getHistory().isEmpty());
    assertTrue(TestFixtures.hasNoMoves(state));
    assertEquals(-1, state.getUndoQuota());
  }

  @Test
  void test09_gamestate_undo_03_positiveQuotaNoCheckpoint() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    Player player = TestFixtures.player(0);
    Box box = TestFixtures.box(0);
    TestFixtures.put(entities, 1, 1, player);
    TestFixtures.put(entities, 2, 1, TestFixtures.empty());
    TestFixtures.put(entities, 0, 1, box);
    GameState state = TestFixtures.state(3, 3, 2, entities, TestFixtures.pos(2, 2));
    Position playerFrom = TestFixtures.pos(1, 1);
    Position emptyPosition = TestFixtures.pos(2, 1);
    state.move(playerFrom, emptyPosition);
    assertSame(player, state.getEntity(emptyPosition));

    state.undo();

    assertSame(player, state.getEntity(playerFrom));
    assertInstanceOf(Empty.class, state.getEntity(emptyPosition));
    assertSame(box, state.getEntity(TestFixtures.pos(0, 1)));
    assertTrue(state.getHistory().isEmpty());
    assertTrue(TestFixtures.hasNoMoves(state));
    assertEquals(2, state.getUndoQuota());
  }
}
