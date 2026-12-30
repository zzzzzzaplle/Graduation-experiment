package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class GameMapTest
{
  @Test
  void getPlayerIdsReturnsDistinctPlayerIdsOnly()
  {
    final Map<Position, Entity> map = new HashMap<>();
    map.put(TestFixtures.pos(0, 0), TestFixtures.player(0));
    map.put(TestFixtures.pos(1, 0), TestFixtures.player(2));
    map.put(TestFixtures.pos(2, 0), TestFixtures.box(0));
    map.put(TestFixtures.pos(0, 1), TestFixtures.wall());
    map.put(TestFixtures.pos(1, 1), TestFixtures.empty());

    final GameMap gameMap = Pa22Factory.eINSTANCE.createPA22Helper()
        .createGameMap1(3, 2, null, 0);
    gameMap.setMap(map);

    final EList<Integer> ids = gameMap.getPlayerIds();
    final Set<Integer> unique = new HashSet<>(ids);
    assertEquals(2, ids.size());
    assertEquals(Set.of(0, 2), unique);
  }

  @Test
  void getPlayerIdsDeduplicatesPlayersWithSameId()
  {
    final Map<Position, Entity> map = new HashMap<>();
    map.put(TestFixtures.pos(0, 0), TestFixtures.player(1));
    map.put(TestFixtures.pos(1, 0), TestFixtures.player(1));
    map.put(TestFixtures.pos(2, 0), TestFixtures.player(3));

    final GameMap gameMap = Pa22Factory.eINSTANCE.createPA22Helper()
        .createGameMap1(3, 1, null, 0);
    gameMap.setMap(map);

    final EList<Integer> ids = gameMap.getPlayerIds();
    assertEquals(2, ids.size());
    assertEquals(Set.of(1, 3), new HashSet<>(ids));
  }

  @Test
  void getPlayerIdsIsEmptyWhenNoPlayerExists()
  {
    final Map<Position, Entity> map = new HashMap<>();
    map.put(TestFixtures.pos(0, 0), TestFixtures.wall());
    map.put(TestFixtures.pos(1, 0), TestFixtures.box(0));

    final GameMap gameMap = Pa22Factory.eINSTANCE.createPA22Helper()
        .createGameMap1(2, 1, null, 0);
    gameMap.setMap(map);

    assertTrue(gameMap.getPlayerIds().isEmpty());
  }

  @Test
  void putEntityStoresEntityAtPositionAndOverwritesIt()
  {
    final GameMap gameMap = Pa22Factory.eINSTANCE.createPA22Helper()
        .createGameMap1(3, 2, null, 0);
    final Position p = TestFixtures.pos(1, 1);
    final Position other = TestFixtures.pos(0, 0);
    final Player player = TestFixtures.player(0);
    final Wall wall = TestFixtures.wall();
    final Box box = TestFixtures.box(0);

    gameMap.putEntity(other, wall);
    gameMap.putEntity(p, player);
    assertSame(player, gameMap.getMap().get(p));
    assertSame(wall, gameMap.getMap().get(other));

    gameMap.putEntity(p, box);
    assertSame(box, gameMap.getMap().get(p));
    assertSame(wall, gameMap.getMap().get(other));
    assertEquals(2, gameMap.getMap().size());
  }

  @Test
  void putEntityAcceptsNullToDenoteAbsentCell()
  {
    final GameMap gameMap = Pa22Factory.eINSTANCE.createPA22Helper()
        .createGameMap1(2, 1, null, 0);
    final Position p = TestFixtures.pos(0, 0);
    final Player player = TestFixtures.player(0);
    gameMap.putEntity(p, player);
    assertSame(player, gameMap.getMap().get(p));

    gameMap.putEntity(p, null);
    assertNull(gameMap.getMap().get(p));
  }
}
