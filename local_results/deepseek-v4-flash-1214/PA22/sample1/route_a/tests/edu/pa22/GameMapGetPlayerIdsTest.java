package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class GameMapGetPlayerIdsTest {

  @Test
  void test06_gamemap_get_player_ids_01_duplicatePlayerId() {
    PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
    GameMap map = helper.createGameMap1(4, 2, TestFixtures.noPositions(), 1);
    Position firstPosition = TestFixtures.pos(0, 0);
    map.putEntity(firstPosition, TestFixtures.player(0));
    Position secondPosition = TestFixtures.pos(1, 0);
    map.putEntity(secondPosition, TestFixtures.player(1));

    Position duplicatePosition = TestFixtures.pos(2, 1);
    Player duplicate = TestFixtures.player(0);
    map.putEntity(duplicatePosition, duplicate);

    assertEquals(0, ((Player) map.getMap().get(duplicatePosition)).getId());
    assertTrue(map.getMap().containsKey(duplicatePosition));

    EList<Integer> ids = map.getPlayerIds();
    assertEquals(2, ids.size());
    assertEquals(1, ids.stream().filter(id -> id == 0).count());
    assertTrue(ids.contains(0));
    assertTrue(ids.contains(1));
  }

  @Test
  void test06_gamemap_get_player_ids_02_twoDistinctPlayers() {
    PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
    GameMap map = helper.createGameMap1(4, 2, TestFixtures.noPositions(), 1);
    map.putEntity(TestFixtures.pos(0, 0), TestFixtures.player(0));
    map.putEntity(TestFixtures.pos(1, 0), TestFixtures.player(1));

    EList<Integer> ids = map.getPlayerIds();
    assertEquals(2, ids.size());
    assertTrue(ids.contains(0));
    assertTrue(ids.contains(1));
    assertFalse(ids.get(0).equals(ids.get(1)));
  }

  @Test
  void test06_gamemap_get_player_ids_03_noPlayers() {
    PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
    GameMap map = helper.createGameMap1(4, 2, TestFixtures.noPositions(), 1);
    map.putEntity(TestFixtures.pos(0, 0), TestFixtures.wall());

    EList<Integer> ids = map.getPlayerIds();
    assertTrue(ids.isEmpty());
  }
}
