package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GameStateGetEntityTest {

  @Test
  void test13_gamestate_get_entity_01_occupiedPosition() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    Player player = TestFixtures.player(0);
    TestFixtures.put(entities, 1, 1, player);
    GameState state = TestFixtures.state(3, 3, 1, entities);
    Map<Position, Entity> before = new HashMap<>(state.getEntities());
    Position position = TestFixtures.pos(1, 1);

    Entity entity = state.getEntity(position);

    assertSame(player, entity);
    assertEquals(before, state.getEntities());
  }

  @Test
  void test13_gamestate_get_entity_02_absentPositionInsideBoard() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.player(0));
    GameState state = TestFixtures.state(3, 3, 1, entities);

    assertNull(state.getEntity(TestFixtures.pos(0, 0)));
  }

  @Test
  void test13_gamestate_get_entity_03_nullAndOutOfBounds() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 0, 0, TestFixtures.player(0));
    GameState state = TestFixtures.state(3, 3, 1, entities);

    assertNull(state.getEntity(null));
    assertNull(state.getEntity(TestFixtures.pos(-1, 0)));
    assertNull(state.getEntity(TestFixtures.pos(0, -1)));
    assertNull(state.getEntity(TestFixtures.pos(3, 0)));
    assertNull(state.getEntity(TestFixtures.pos(0, 3)));
    assertNull(state.getEntity(TestFixtures.pos(3, 2)));
  }
}
