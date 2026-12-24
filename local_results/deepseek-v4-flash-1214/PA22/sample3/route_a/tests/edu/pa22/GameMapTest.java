package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Map;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class GameMapTest {

    @Test
    void putEntityPlacesEntityAtPosition() {
        GameMap map = TestFixtures.gameMap(3, 3, -1);
        Position position = TestFixtures.pos(1, 2);
        Player player = TestFixtures.player(0);

        map.putEntity(position, player);

        assertSame(player, map.getMap().get(position));
        assertSame(player, map.getMap().get(TestFixtures.pos(1, 2)));
    }

    @Test
    void putEntityReplacesExistingEntity() {
        GameMap map = TestFixtures.gameMap(3, 3, -1);
        Position position = TestFixtures.pos(0, 0);
        Wall wall = Pa22Factory.eINSTANCE.createWall();
        Empty empty = Pa22Factory.eINSTANCE.createEmpty();
        map.getMap().put(position, wall);

        map.putEntity(position, empty);

        assertSame(empty, map.getMap().get(position));
    }

    @Test
    void putEntityWithNullClearsCell() {
        GameMap map = TestFixtures.gameMap(3, 3, 0);
        Position position = TestFixtures.pos(2, 1);
        map.getMap().put(position, TestFixtures.player(3));

        map.putEntity(position, null);

        assertNull(map.getMap().get(position));
    }

    @Test
    void getPlayerIdsReturnsDistinctPlayerIds() {
        GameMap map = TestFixtures.gameMap(4, 2, -1);
        Map<Position, Entity> entities = map.getMap();
        TestFixtures.put(entities, 0, 0, TestFixtures.player(0));
        TestFixtures.put(entities, 1, 0, TestFixtures.player(2));
        TestFixtures.put(entities, 2, 0, TestFixtures.player(2));
        TestFixtures.put(entities, 3, 0, TestFixtures.box(0));
        TestFixtures.put(entities, 0, 1, TestFixtures.wall());

        EList<Integer> ids = map.getPlayerIds();

        assertEquals(2, ids.size());
        assertEquals(new HashSet<>(java.util.Arrays.asList(0, 2)), new HashSet<>(ids));
    }

    @Test
    void getPlayerIdsReturnsEmptyListWhenNoPlayers() {
        GameMap map = TestFixtures.gameMap(2, 2, -1);
        TestFixtures.put(map.getMap(), 0, 0, TestFixtures.wall());
        TestFixtures.put(map.getMap(), 1, 0, TestFixtures.box(0));

        EList<Integer> ids = map.getPlayerIds();

        assertTrue(ids.isEmpty());
    }

    @Test
    void getPlayerIdsOnEmptyMapIsEmpty() {
        GameMap map = TestFixtures.gameMap(2, 2, -1);

        EList<Integer> ids = map.getPlayerIds();

        assertFalse(ids.iterator().hasNext());
    }
}
