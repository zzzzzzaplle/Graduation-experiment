package edu.pa22;

import static edu.pa22.Pa22TestSupport.currentTransitionEmpty;
import static edu.pa22.Pa22TestSupport.empty;
import static edu.pa22.Pa22TestSupport.entityMap;
import static edu.pa22.Pa22TestSupport.historySize;
import static edu.pa22.Pa22TestSupport.newState;
import static edu.pa22.Pa22TestSupport.player;
import static edu.pa22.Pa22TestSupport.pos;
import static edu.pa22.Pa22TestSupport.transition;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

class StateUndoPathsTest {

    // 08_state_undo_paths-01
    @Test
    void undoReversesUncheckpointedMovesWithoutQuotaChange() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 2, entities);
        state.setCurrentTransition(transition(pos(1, 0), pos(0, 0)));

        state.undo();

        assertEquals(pos(1, 0), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(0, 0)) instanceof Empty);
        assertTrue(currentTransitionEmpty(state));
        assertEquals(0, historySize(state));
        assertEquals(2, state.getUndoQuota());
    }

    // 08_state_undo_paths-02
    @Test
    void undoPopsCheckpointAndDecrementsFiniteQuota() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 2, entities);
        state.getHistory().push(transition(pos(1, 0), pos(0, 0)));

        state.undo();

        assertEquals(pos(1, 0), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(0, 0)) instanceof Empty);
        assertEquals(0, historySize(state));
        assertTrue(currentTransitionEmpty(state));
        assertEquals(1, state.getUndoQuota());
    }

    // 08_state_undo_paths-03
    @Test
    void undoPopsCheckpointWithUnlimitedQuota() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, -1, entities);
        state.getHistory().push(transition(pos(1, 0), pos(0, 0)));

        state.undo();

        assertEquals(pos(1, 0), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(0, 0)) instanceof Empty);
        assertEquals(0, historySize(state));
        assertTrue(currentTransitionEmpty(state));
        assertEquals(-1, state.getUndoQuota());
    }

    // 08_state_undo_paths-04
    @Test
    void undoWithNoHistoryLeavesStateUnchanged() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 2, entities);

        state.undo();

        assertEquals(pos(0, 0), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(1, 0)) instanceof Empty);
        assertTrue(currentTransitionEmpty(state));
        assertEquals(0, historySize(state));
        assertEquals(2, state.getUndoQuota());
    }
}
