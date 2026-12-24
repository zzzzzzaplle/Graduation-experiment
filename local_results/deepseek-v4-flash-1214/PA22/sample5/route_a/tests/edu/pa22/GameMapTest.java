package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.eclipse.emf.common.util.EList;

import org.junit.jupiter.api.Test;

class GameMapTest {
  @Test
  void getPlayerIdsReturnsDistinctIdsSortedAscending() {
    GameMap map = TestFixtures.HELPER.parseGameMap("-1\nA@aC@c\n");

    EList<Integer> ids = map.getPlayerIds();

    assertEquals(Arrays.asList(0, 2), ids);
    assertEquals(0, ids.get(0));
    assertEquals(2, ids.get(1));
  }

  @Test
  void getPlayerIdsDeduplicatesAndSortsPlayersWithSameId() {
    GameMap map = TestFixtures.HELPER.createGameMap1(3, 1, null, 0);
    map.getMap().put(TestFixtures.pos(0, 0), TestFixtures.player(5));
    map.getMap().put(TestFixtures.pos(1, 0), TestFixtures.player(1));
    map.getMap().put(TestFixtures.pos(2, 0), TestFixtures.player(5));

    assertEquals(Arrays.asList(1, 5), map.getPlayerIds());
    assertEquals(3, map.getMap().size());
  }

  @Test
  void getPlayerIdsReturnsEmptyListWhenNoPlayersPresent() {
    GameMap map = TestFixtures.HELPER.createGameMap1(2, 2, null, 0);
    map.putEntity(TestFixtures.pos(0, 0), Pa22Factory.eINSTANCE.createWall());
    map.putEntity(TestFixtures.pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());

    assertTrue(map.getPlayerIds().isEmpty());
  }

  @Test
  void putEntityStoresAndReplacesEntityAtPosition() {
    GameMap map = TestFixtures.HELPER.createGameMap1(3, 2, null, 0);
    Position p = TestFixtures.pos(1, 1);
    Player player = TestFixtures.player(0);
    Box box = TestFixtures.box(1);

    map.putEntity(p, player);

    assertSame(player, map.getMap().get(TestFixtures.pos(1, 1)));
    assertEquals(1, map.getMap().size());

    Position other = TestFixtures.pos(2, 1);
    map.putEntity(other, box);

    assertSame(box, map.getMap().get(TestFixtures.pos(2, 1)));
    assertSame(player, map.getMap().get(TestFixtures.pos(1, 1)));
    assertEquals(2, map.getMap().size());

    Entity replacement = Pa22Factory.eINSTANCE.createEmpty();
    map.putEntity(other, replacement);
    assertSame(replacement, map.getMap().get(TestFixtures.pos(2, 1)));
    assertEquals(2, map.getMap().size());
  }

  @Test
  void putEntityWithNullClearsPositionAndLeavesOthersUnchanged() {
    GameMap map = TestFixtures.HELPER.createGameMap1(3, 2, null, 0);
    Position first = TestFixtures.pos(0, 0);
    Position second = TestFixtures.pos(2, 1);
    Player player = TestFixtures.player(3);
    Wall wall = Pa22Factory.eINSTANCE.createWall();

    map.putEntity(first, player);
    map.putEntity(second, wall);

    map.putEntity(first, null);

    assertNull(map.getMap().get(TestFixtures.pos(0, 0)));
    assertSame(wall, map.getMap().get(TestFixtures.pos(2, 1)));
  }

  @Test
  void putEntityStoresAtBoundaryPositions() {
    GameMap map = TestFixtures.HELPER.createGameMap1(2, 2, null, 0);
    Player topLeft = TestFixtures.player(0);
    Player bottomRight = TestFixtures.player(1);

    map.putEntity(TestFixtures.pos(0, 0), topLeft);
    map.putEntity(TestFixtures.pos(1, 1), bottomRight);

    assertSame(topLeft, map.getMap().get(TestFixtures.pos(0, 0)));
    assertSame(bottomRight, map.getMap().get(TestFixtures.pos(1, 1)));
  }

  @Test
  void getPlayerIdsDoesNotModifyMapStorage() {
    GameMap map = TestFixtures.HELPER.createGameMap1(2, 1, null, 0);
    Map<Position, Entity> before = new HashMap<>(map.getMap());
    map.getMap().put(TestFixtures.pos(0, 0), TestFixtures.player(4));
    before = new HashMap<>(map.getMap());

    map.getPlayerIds();

    assertEquals(before, map.getMap());
    assertEquals(1, map.getMap().size());
  }
}
