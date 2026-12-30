package edu.pa22;

import static edu.pa22.Pa22TestSupport.box;
import static edu.pa22.Pa22TestSupport.empty;
import static edu.pa22.Pa22TestSupport.entityMap;
import static edu.pa22.Pa22TestSupport.newState;
import static edu.pa22.Pa22TestSupport.player;
import static edu.pa22.Pa22TestSupport.pos;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

class StateWinCheckTest {

    // 09_state_win_check-01
    @Test
    void allDestinationsOccupiedByBoxesIsWin() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), box(0));
        entities.put(pos(1, 0), box(0));
        GameState state = newState(2, 1, 2, entities, pos(0, 0), pos(1, 0));

        assertTrue(state.isWin());
        assertTrue(state.getEntity(pos(0, 0)) instanceof Box);
        assertTrue(state.getEntity(pos(1, 0)) instanceof Box);
        assertEquals(2, state.getEntities().size());
    }

    // 09_state_win_check-02
    @Test
    void emptyDestinationIsNotWin() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), box(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 2, entities, pos(0, 0), pos(1, 0));

        assertFalse(state.isWin());
        assertTrue(state.getEntity(pos(0, 0)) instanceof Box);
        assertTrue(state.getEntity(pos(1, 0)) instanceof Empty);
        assertEquals(2, state.getEntities().size());
    }

    // 09_state_win_check-03
    @Test
    void destinationOccupiedByPlayerIsNotWin() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), box(0));
        entities.put(pos(1, 0), player(1));
        GameState state = newState(2, 1, 2, entities, pos(0, 0), pos(1, 0));

        assertFalse(state.isWin());
        assertTrue(state.getEntity(pos(0, 0)) instanceof Box);
        assertTrue(state.getEntity(pos(1, 0)) instanceof Player);
        assertEquals(2, state.getEntities().size());
    }
}
