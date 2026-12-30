package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class GameMapPutEntityAndPlayerIdsTest {

  private GameMap newMap() {
    GameMap map = Pa22Factory.eINSTANCE.createGameMap();
    map.setMaxWidth(5);
    map.setMaxHeight(5);
    map.setUndoLimit(2);
    map.setMap(new HashMap<Position, Entity>());
    return map;
  }

  // 02_game_map_put_entity_and_player_ids-01
  @Test
  void testNoPlayersOnlyBoxAndEmpty() {
    GameMap map = newMap();
    Position boxPosition = TestFixtures.pos(1, 1);
    Position emptyPosition = TestFixtures.pos(2, 2);
    Box boxEntity = TestFixtures.box(0);
    Empty emptyEntity = TestFixtures.empty();

    map.putEntity(boxPosition, boxEntity);
    assertSame(boxEntity, map.getMap().get(boxPosition));

    map.putEntity(emptyPosition, emptyEntity);
    assertSame(emptyEntity, map.getMap().get(emptyPosition));
    assertSame(boxEntity, map.getMap().get(boxPosition));

    Map<Position, Entity> before = new HashMap<Position, Entity>(map.getMap());
    EList<Integer> ids = map.getPlayerIds();
    assertTrue(ids.isEmpty());
    assertEquals(before, map.getMap());
  }

  // 02_game_map_put_entity_and_player_ids-02
  @Test
  void testTwoDistinctPlayersAndClear() {
    GameMap map = newMap();
    Position positionA = TestFixtures.pos(1, 1);
    Position positionB = TestFixtures.pos(2, 2);
    Player player0 = TestFixtures.player(0);
    Player player1 = TestFixtures.player(1);

    map.putEntity(positionA, player0);
    assertSame(player0, map.getMap().get(positionA));

    map.putEntity(positionB, player1);
    assertSame(player1, map.getMap().get(positionB));
    assertSame(player0, map.getMap().get(positionA));

    EList<Integer> ids = map.getPlayerIds();
    assertEquals(2, ids.size());
    assertTrue(ids.contains(0));
    assertTrue(ids.contains(1));
    assertEquals(2, ids.stream().distinct().count());

    map.putEntity(positionA, null);
    assertNull(map.getMap().get(positionA));
    assertSame(player1, map.getMap().get(positionB));

    EList<Integer> afterClear = map.getPlayerIds();
    assertEquals(1, afterClear.size());
    assertTrue(afterClear.contains(1));
    assertFalse(afterClear.contains(0));
  }

  // 02_game_map_put_entity_and_player_ids-03
  @Test
  void testDuplicatePlayerIdsAreUnique() {
    GameMap map = newMap();
    Position positionA = TestFixtures.pos(1, 1);
    Position positionB = TestFixtures.pos(2, 2);
    Player first = TestFixtures.player(0);
    Player second = TestFixtures.player(0);

    map.putEntity(positionA, first);
    assertSame(first, map.getMap().get(positionA));

    map.putEntity(positionB, second);
    assertSame(second, map.getMap().get(positionB));

    EList<Integer> ids = map.getPlayerIds();
    assertEquals(1, ids.size());
    assertEquals(1, ids.stream().filter(id -> id == 0).count());
  }
}
