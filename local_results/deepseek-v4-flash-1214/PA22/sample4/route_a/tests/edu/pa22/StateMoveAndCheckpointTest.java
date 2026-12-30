package edu.pa22;

import static edu.pa22.Pa22TestSupport.currentTransitionEmpty;
import static edu.pa22.Pa22TestSupport.empty;
import static edu.pa22.Pa22TestSupport.entityMap;
import static edu.pa22.Pa22TestSupport.historySize;
import static edu.pa22.Pa22TestSupport.newState;
import static edu.pa22.Pa22TestSupport.player;
import static edu.pa22.Pa22TestSupport.pos;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

class StateMoveAndCheckpointTest {

    // 07_state_move_and_checkpoint-01
    @Test
    void checkpointWithEmptyTransitionLeavesHistoryUnchanged() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 2, entities);

        state.checkpoint();

        assertEquals(0, historySize(state));
        assertTrue(currentTransitionEmpty(state));
        assertEquals(2, state.getUndoQuota());
        assertEquals(pos(0, 0), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(1, 0)) instanceof Empty);
    }

    // 07_state_move_and_checkpoint-02
    @Test
    void moveRecordsTransitionAndCheckpointCommitsIt() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 2, entities);

        state.move(pos(0, 0), pos(1, 0));

        assertEquals(pos(1, 0), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(0, 0)) instanceof Empty);
        assertNotNull(state.getCurrentTransition());
        assertNotNull(state.getCurrentTransition().getMoves());
        assertFalse(state.getCurrentTransition().getMoves().isEmpty());
        assertEquals(pos(1, 0), state.getCurrentTransition().getMoves().get(pos(0, 0)));
        assertEquals(0, historySize(state));
        assertEquals(2, state.getUndoQuota());

        state.checkpoint();

        assertEquals(1, historySize(state));
        assertNotNull(state.getHistory().peek());
        assertNotNull(state.getHistory().peek().getMoves());
        assertEquals(pos(1, 0), state.getHistory().peek().getMoves().get(pos(0, 0)));
        assertTrue(currentTransitionEmpty(state));
        assertEquals(2, state.getUndoQuota());
        assertEquals(pos(1, 0), state.getPlayerPositionById(0));
    }
}
