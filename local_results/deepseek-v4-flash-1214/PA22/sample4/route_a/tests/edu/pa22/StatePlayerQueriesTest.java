package edu.pa22;

import static edu.pa22.Pa22TestSupport.box;
import static edu.pa22.Pa22TestSupport.entityMap;
import static edu.pa22.Pa22TestSupport.newState;
import static edu.pa22.Pa22TestSupport.player;
import static edu.pa22.Pa22TestSupport.pos;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.eclipse.emf.common.util.EList;

import org.junit.jupiter.api.Test;

class StatePlayerQueriesTest {

    // 10_state_player_queries-01
    @Test
    void existingPlayerPositionAndAllPlayerPositionsAreFound() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(1, 2), player(0));
        entities.put(pos(3, 4), player(1));
        entities.put(pos(0, 0), box(0));
        GameState state = newState(5, 5, 2, entities);

        Position found = state.getPlayerPositionById(1);

        assertEquals(pos(3, 4), found);
        assertEquals(3, state.getEntities().size());
        assertTrue(state.getEntity(pos(1, 2)) instanceof Player);
        assertTrue(state.getEntity(pos(3, 4)) instanceof Player);

        EList<Position> allPositions = state.getAllPlayerPositions();

        assertNotNull(allPositions);
        assertEquals(2, allPositions.size());
        assertTrue(allPositions.contains(pos(1, 2)));
        assertTrue(allPositions.contains(pos(3, 4)));
        assertFalse(allPositions.contains(pos(0, 0)));
    }

    // 10_state_player_queries-02
    @Test
    void absentPlayerIdReturnsNullAndAllPlayerPositionsListsOnlyPlayers() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(1, 2), player(0));
        entities.put(pos(3, 4), box(1));
        GameState state = newState(5, 5, 2, entities);

        Position found = state.getPlayerPositionById(7);

        assertNull(found);
        assertEquals(2, state.getEntities().size());

        EList<Position> allPositions = state.getAllPlayerPositions();

        assertNotNull(allPositions);
        assertEquals(1, allPositions.size());
        assertTrue(allPositions.contains(pos(1, 2)));
        assertFalse(allPositions.contains(pos(3, 4)));
    }
}
