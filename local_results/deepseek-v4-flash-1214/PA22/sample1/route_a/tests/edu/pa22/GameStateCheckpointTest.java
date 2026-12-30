package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GameStateCheckpointTest {

  @Test
  void test08_gamestate_checkpoint_01_singlePlainMove() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    Player player = TestFixtures.player(0);
    TestFixtures.put(entities, 1, 1, player);
    TestFixtures.put(entities, 2, 1, TestFixtures.empty());
    GameState state = TestFixtures.state(3, 3, 2, entities, TestFixtures.pos(2, 2));
    Position playerFrom = TestFixtures.pos(1, 1);
    Position emptyPosition = TestFixtures.pos(2, 1);

    state.move(playerFrom, emptyPosition);
    assertSame(player, state.getEntity(emptyPosition));
    Map<Position, Entity> afterMove = new HashMap<>(state.getEntities());

    state.checkpoint();

    assertEquals(1, state.getHistory().size());
    GameStateTransition checkpoint = state.getHistory().peek();
    assertEquals(emptyPosition, checkpoint.getMoves().get(playerFrom));
    assertTrue(TestFixtures.hasNoMoves(state));
    assertEquals(afterMove, state.getEntities());
    assertEquals(2, state.getUndoQuota());
  }

  @Test
  void test08_gamestate_checkpoint_02_boxPushTwoMoves() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    Box box = TestFixtures.box(0);
    Player player = TestFixtures.player(0);
    TestFixtures.put(entities, 1, 1, player);
    TestFixtures.put(entities, 2, 1, box);
    TestFixtures.put(entities, 3, 1, TestFixtures.empty());
    GameState state = TestFixtures.state(4, 3, 1, entities, TestFixtures.pos(3, 2));
    Position playerFrom = TestFixtures.pos(1, 1);
    Position boxFrom = TestFixtures.pos(2, 1);
    Position boxTo = TestFixtures.pos(3, 1);
    Position playerTo = TestFixtures.pos(2, 1);

    state.move(boxFrom, boxTo);
    assertSame(box, state.getEntity(boxTo));
    state.move(playerFrom, playerTo);
    assertSame(player, state.getEntity(playerTo));
    Map<Position, Entity> afterMoves = new HashMap<>(state.getEntities());

    state.checkpoint();

    assertEquals(1, state.getHistory().size());
    GameStateTransition checkpoint = state.getHistory().peek();
    assertEquals(boxTo, checkpoint.getMoves().get(boxFrom));
    assertEquals(playerTo, checkpoint.getMoves().get(playerFrom));
    assertTrue(TestFixtures.hasNoMoves(state));
    assertEquals(afterMoves, state.getEntities());
    assertEquals(1, state.getUndoQuota());
  }
}
