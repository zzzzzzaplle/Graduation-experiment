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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

class ProcessActionUndoTest {

    // 06_process_action_undo-01
    @Test
    void undoFailsWhenQuotaIsZero() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 0, entities);
        state.getHistory().push(transition(pos(1, 0), pos(0, 0)));
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        Undo action = Pa22Factory.eINSTANCE.createUndo();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Failed);
        assertNotNull(((Failed) result).getReason());
        assertFalse(((Failed) result).getReason().isEmpty());
        assertEquals(pos(0, 0), state.getPlayerPositionById(0));
        assertEquals(1, historySize(state));
        assertEquals(0, state.getUndoQuota());
    }

    // 06_process_action_undo-02
    @Test
    void undoWithFinitePositiveQuotaPopsCheckpointAndDecrementsQuota() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 2, entities);
        state.getHistory().push(transition(pos(1, 0), pos(0, 0)));
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        Undo action = Pa22Factory.eINSTANCE.createUndo();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Success);
        assertEquals(pos(1, 0), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(0, 0)) instanceof Empty);
        assertEquals(0, historySize(state));
        assertEquals(1, state.getUndoQuota());
    }

    // 06_process_action_undo-03
    @Test
    void undoWithUnlimitedQuotaPopsCheckpointWithoutChangingQuota() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, -1, entities);
        state.getHistory().push(transition(pos(1, 0), pos(0, 0)));
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        Undo action = Pa22Factory.eINSTANCE.createUndo();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Success);
        assertEquals(pos(1, 0), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(0, 0)) instanceof Empty);
        assertEquals(0, historySize(state));
        assertEquals(-1, state.getUndoQuota());
    }

    // 06_process_action_undo-04
    @Test
    void undoWithOnlyUncheckpointedMovesRestoresBoardWithoutQuotaChange() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 2, entities);
        state.setCurrentTransition(transition(pos(1, 0), pos(0, 0)));
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        Undo action = Pa22Factory.eINSTANCE.createUndo();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Success);
        assertEquals(pos(1, 0), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(0, 0)) instanceof Empty);
        assertEquals(0, historySize(state));
        assertTrue(currentTransitionEmpty(state));
        assertEquals(2, state.getUndoQuota());
    }

    // 06_process_action_undo-05
    @Test
    void undoWithNothingRecordedSucceedsWithoutChanges() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 2, entities);
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        Undo action = Pa22Factory.eINSTANCE.createUndo();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Success);
        assertEquals(pos(0, 0), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(1, 0)) instanceof Empty);
        assertEquals(0, historySize(state));
        assertTrue(currentTransitionEmpty(state));
        assertEquals(2, state.getUndoQuota());
    }
}
