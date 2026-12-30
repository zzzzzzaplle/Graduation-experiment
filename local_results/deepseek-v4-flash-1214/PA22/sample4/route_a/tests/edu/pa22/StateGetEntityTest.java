package edu.pa22;

import static edu.pa22.Pa22TestSupport.empty;
import static edu.pa22.Pa22TestSupport.entityMap;
import static edu.pa22.Pa22TestSupport.newState;
import static edu.pa22.Pa22TestSupport.player;
import static edu.pa22.Pa22TestSupport.pos;
import static edu.pa22.Pa22TestSupport.wall;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Map;

import org.junit.jupiter.api.Test;

class StateGetEntityTest {

    // 11_state_get_entity-01
    @Test
    void existingPositionReturnsStoredEntity() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        Wall storedWall = wall();
        entities.put(pos(1, 0), storedWall);
        entities.put(pos(2, 0), empty());
        GameState state = newState(3, 1, 2, entities);

        Entity entity = state.getEntity(pos(1, 0));

        assertSame(storedWall, entity);
        assertEquals(3, state.getEntities().size());
        assertSame(storedWall, state.getEntities().get(pos(1, 0)));
    }

    // 11_state_get_entity-02
    @Test
    void absentOrOutsidePositionReturnsNull() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        GameState state = newState(2, 1, 2, entities);

        assertNull(state.getEntity(pos(1, 0)));
        assertNull(state.getEntity(pos(9, 9)));
        assertEquals(1, state.getEntities().size());
    }
}
