package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GameStateGetPlayerPositionByIdTest {

  @Test
  void test11_gamestate_get_player_position_by_id_01_playerAbsent() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.player(0));
    GameState state = TestFixtures.state(3, 3, 1, entities);
    Map<Position, Entity> before = new HashMap<>(state.getEntities());

    assertNull(state.getPlayerPositionById(5));
    assertEquals(before, state.getEntities());
  }

  @Test
  void test11_gamestate_get_player_position_by_id_02_playerPresent() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.player(0));
    GameState state = TestFixtures.state(3, 3, 1, entities);
    Map<Position, Entity> before = new HashMap<>(state.getEntities());

    Position position = state.getPlayerPositionById(0);

    assertEquals(1, position.getX());
    assertEquals(1, position.getY());
    assertEquals(before, state.getEntities());
  }
}
