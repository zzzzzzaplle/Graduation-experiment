package edu.pa22;

import static edu.pa22.Pa22TestSupport.player;
import static edu.pa22.Pa22TestSupport.pos;
import static edu.pa22.Pa22TestSupport.wall;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;

import org.junit.jupiter.api.Test;

class MapPutEntityTest {

    private GameMap newMap() {
        GameMap map = Pa22Factory.eINSTANCE.createGameMap();
        map.setMaxWidth(3);
        map.setMaxHeight(1);
        map.setUndoLimit(2);
        map.setMap(new HashMap<>());
        map.getDestinations().add(pos(2, 0));
        return map;
    }

    // 12_map_put_entity-01
    @Test
    void putNonNullEntityStoresOrReplacesMapping() {
        GameMap map = newMap();
        Wall otherWall = wall();
        Wall oldWall = wall();
        map.getMap().put(pos(0, 0), otherWall);
        map.getMap().put(pos(1, 0), oldWall);
        Player replacement = player(2);

        map.putEntity(pos(1, 0), replacement);

        assertSame(replacement, map.getMap().get(pos(1, 0)));
        assertSame(otherWall, map.getMap().get(pos(0, 0)));
        assertEquals(2, map.getMap().size());
        assertEquals(1, map.getDestinations().size());
        assertEquals(3, map.getMaxWidth());
        assertEquals(1, map.getMaxHeight());
        assertEquals(2, map.getUndoLimit());
    }

    // 12_map_put_entity-02
    @Test
    void putNullEntityClearsMapping() {
        GameMap map = newMap();
        Wall otherWall = wall();
        map.getMap().put(pos(0, 0), otherWall);
        map.getMap().put(pos(1, 0), player(0));

        map.putEntity(pos(1, 0), null);

        assertFalse(map.getMap().containsKey(pos(1, 0)));
        assertNull(map.getMap().get(pos(1, 0)));
        assertSame(otherWall, map.getMap().get(pos(0, 0)));
        assertEquals(1, map.getMap().size());
        assertEquals(1, map.getDestinations().size());
        assertEquals(3, map.getMaxWidth());
        assertEquals(1, map.getMaxHeight());
        assertEquals(2, map.getUndoLimit());
    }
}
