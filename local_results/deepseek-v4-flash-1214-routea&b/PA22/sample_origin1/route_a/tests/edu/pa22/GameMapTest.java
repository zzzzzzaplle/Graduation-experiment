package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.List;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class GameMapTest {

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    @Test
    void getPlayerIdsReturnsDistinctAscendingIds() {
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        String mapText = "-1\n########\n#B@bA@a#\n########\n";
        GameMap map = helper.parseGameMap(mapText);
        EList<Integer> ids = map.getPlayerIds();
        assertEquals(2, ids.size());
        assertEquals(Integer.valueOf(0), ids.get(0));
        assertEquals(Integer.valueOf(1), ids.get(1));
    }

    @Test
    void getPlayerIdsIsEmptyForEmptyMap() {
        GameMap map = Pa22Factory.eINSTANCE.createGameMap();
        map.setMap(new HashMap<>());
        EList<Integer> ids = map.getPlayerIds();
        assertNotNull(ids);
        assertTrue(ids.isEmpty());
    }

    @Test
    void putEntityStoresReplacesAndClearsEntity() {
        GameMap map = Pa22Factory.eINSTANCE.createGameMap();
        map.setMaxWidth(3);
        map.setMaxHeight(2);
        map.setMap(new HashMap<>());

        Position p = pos(1, 1);
        Wall wall = Pa22Factory.eINSTANCE.createWall();
        map.putEntity(p, wall);
        assertSame(wall, map.getMap().get(p));

        Empty empty = Pa22Factory.eINSTANCE.createEmpty();
        map.putEntity(p, empty);
        assertSame(empty, map.getMap().get(p));
        assertEquals(1, map.getMap().size());

        map.putEntity(p, null);
        assertNull(map.getMap().get(p));
    }

    @Test
    void putEntityLeavesOtherPositionsUnchanged() {
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        GameMap map = helper.createGameMap1(3, 2, null, 0);
        Position p1 = pos(0, 0);
        Position p2 = pos(2, 1);
        Wall wall = Pa22Factory.eINSTANCE.createWall();
        map.putEntity(p1, wall);

        Player player = Pa22Factory.eINSTANCE.createPlayer();
        player.setId(0);
        map.putEntity(p2, player);

        assertSame(wall, map.getMap().get(p1));
        assertSame(player, map.getMap().get(p2));
        assertEquals(2, map.getMap().size());
    }
}
