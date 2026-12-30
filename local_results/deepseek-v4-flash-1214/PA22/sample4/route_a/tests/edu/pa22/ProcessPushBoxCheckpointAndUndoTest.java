package edu.pa22;

import static edu.pa22.Pa22TestSupport.box;
import static edu.pa22.Pa22TestSupport.currentTransitionEmpty;
import static edu.pa22.Pa22TestSupport.empty;
import static edu.pa22.Pa22TestSupport.entityMap;
import static edu.pa22.Pa22TestSupport.historySize;
import static edu.pa22.Pa22TestSupport.newState;
import static edu.pa22.Pa22TestSupport.player;
import static edu.pa22.Pa22TestSupport.pos;
import static edu.pa22.Pa22TestSupport.wall;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

class ProcessPushBoxCheckpointAndUndoTest {

    // 03_process_push_box_checkpoint_and_undo-01
    @Test
    void blockedPushFailsWithoutStateChange() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), box(0));
        entities.put(pos(2, 0), wall());
        GameState state = newState(3, 1, 2, entities);
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        Right action = Pa22Factory.eINSTANCE.createRight();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Failed);
        assertNotNull(((Failed) result).getReason());
        assertFalse(((Failed) result).getReason().isEmpty());
        assertEquals(pos(0, 0), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(1, 0)) instanceof Box);
        assertEquals(0, historySize(state));
        assertEquals(2, state.getUndoQuota());
    }

    // 03_process_push_box_checkpoint_and_undo-02
    @Test
    void successfulPushCheckpointsAndUndoRestoresBoard() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), box(0));
        entities.put(pos(2, 0), empty());
        GameState state = newState(3, 1, 2, entities);
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        Right moveAction = Pa22Factory.eINSTANCE.createRight();
        moveAction.setInitiator(0);

        ActionResult moveResult = game.processAction(moveAction);

        assertTrue(moveResult instanceof Success);
        assertTrue(state.getEntity(pos(2, 0)) instanceof Box);
        assertEquals(pos(1, 0), state.getPlayerPositionById(0));
        assertEquals(1, historySize(state));
        assertTrue(currentTransitionEmpty(state));

        Undo undoAction = Pa22Factory.eINSTANCE.createUndo();
        undoAction.setInitiator(0);
        ActionResult undoResult = game.processAction(undoAction);

        assertTrue(undoResult instanceof Success);
        assertTrue(state.getEntity(pos(1, 0)) instanceof Box);
        assertEquals(pos(0, 0), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(2, 0)) instanceof Empty);
        assertEquals(0, historySize(state));
        assertEquals(1, state.getUndoQuota());
    }
}
