package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class GameStateGetAllPlayerPositionsTest {

  @Test
  void test12_gamestate_get_all_player_positions_01_twoPlayers() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.player(0));
    TestFixtures.put(entities, 2, 2, TestFixtures.player(1));
    GameState state = TestFixtures.state(4, 4, 1, entities);

    EList<Position> positions = state.getAllPlayerPositions();

    assertEquals(2, positions.size());
    assertTrue(positions.contains(TestFixtures.pos(1, 1)));
    assertTrue(positions.contains(TestFixtures.pos(2, 2)));
  }

  @Test
  void test12_gamestate_get_all_player_positions_02_onePlayer() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.player(0));
    TestFixtures.put(entities, 2, 1, TestFixtures.box(0));
    GameState state = TestFixtures.state(4, 4, 1, entities);

    EList<Position> positions = state.getAllPlayerPositions();

    assertEquals(1, positions.size());
    assertTrue(positions.contains(TestFixtures.pos(1, 1)));
  }

  @Test
  void test12_gamestate_get_all_player_positions_03_noPlayers() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 0, 0, TestFixtures.wall());
    GameState state = TestFixtures.state(4, 4, 1, entities);

    EList<Position> positions = state.getAllPlayerPositions();

    assertTrue(positions.isEmpty());
  }
}
