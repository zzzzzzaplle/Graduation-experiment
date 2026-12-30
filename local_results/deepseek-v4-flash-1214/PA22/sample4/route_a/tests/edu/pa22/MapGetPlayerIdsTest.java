package edu.pa22;

import static edu.pa22.Pa22TestSupport.box;
import static edu.pa22.Pa22TestSupport.empty;
import static edu.pa22.Pa22TestSupport.player;
import static edu.pa22.Pa22TestSupport.pos;
import static edu.pa22.Pa22TestSupport.wall;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;

import org.eclipse.emf.common.util.EList;

import org.junit.jupiter.api.Test;

class MapGetPlayerIdsTest {

    private GameMap newMap() {
        GameMap map = Pa22Factory.eINSTANCE.createGameMap();
        map.setMap(new HashMap<>());
        return map;
    }

    // 13_map_get_player_ids-01
    @Test
    void returnsDistinctPlayerIdsIncludingDuplicates() {
        GameMap map = newMap();
        map.getMap().put(pos(0, 0), player(0));
        map.getMap().put(pos(1, 0), player(0));
        map.getMap().put(pos(2, 0), player(3));
        map.getMap().put(pos(3, 0), wall());
        map.getMap().put(pos(4, 0), box(1));

        EList<Integer> ids = map.getPlayerIds();

        assertNotNull(ids);
        assertEquals(2, ids.size());
        assertTrue(ids.contains(Integer.valueOf(0)));
        assertTrue(ids.contains(Integer.valueOf(3)));
        assertFalse(ids.contains(Integer.valueOf(1)));
        assertEquals(5, map.getMap().size());
    }

    // 13_map_get_player_ids-02
    @Test
    void returnsEmptyListWhenNoPlayerPresent() {
        GameMap map = newMap();
        map.getMap().put(pos(0, 0), wall());
        map.getMap().put(pos(1, 0), empty());
        map.getMap().put(pos(2, 0), box(0));

        EList<Integer> ids = map.getPlayerIds();

        assertNotNull(ids);
        assertTrue(ids.isEmpty());
        assertEquals(3, map.getMap().size());
    }
}
