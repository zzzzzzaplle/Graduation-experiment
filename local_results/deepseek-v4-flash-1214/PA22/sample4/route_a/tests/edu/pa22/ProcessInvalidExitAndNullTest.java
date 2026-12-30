package edu.pa22;

import static edu.pa22.Pa22TestSupport.empty;
import static edu.pa22.Pa22TestSupport.entityMap;
import static edu.pa22.Pa22TestSupport.historySize;
import static edu.pa22.Pa22TestSupport.newState;
import static edu.pa22.Pa22TestSupport.player;
import static edu.pa22.Pa22TestSupport.pos;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

class ProcessInvalidExitAndNullTest {

    // 05_process_invalid_exit_and_null-01
    @Test
    void invalidInputReturnsFailedAndPreservesState() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 2, entities);
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        InvalidInput action = Pa22Factory.eINSTANCE.createInvalidInput();
        action.setInitiator(-1);
        action.setMessage("unknown");

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Failed);
        assertNotNull(((Failed) result).getReason());
        assertFalse(((Failed) result).getReason().isEmpty());
        assertSame(action, result.getAction());
        assertEquals(pos(0, 0), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(1, 0)) instanceof Empty);
        assertEquals(0, historySize(state));
        assertFalse(game.isIsExitSpecified());
    }

    // 05_process_invalid_exit_and_null-02
    @Test
    void exitReturnsSuccessAndMarksExitSpecified() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 2, entities);
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        Exit action = Pa22Factory.eINSTANCE.createExit();
        action.setInitiator(-1);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Success);
        assertSame(action, result.getAction());
        assertTrue(game.isIsExitSpecified());
        assertEquals(pos(0, 0), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(1, 0)) instanceof Empty);
        assertEquals(0, historySize(state));
    }

    // 05_process_invalid_exit_and_null-03
    @Test
    void nullActionReturnsFailedAndPreservesState() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 2, entities);
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);

        ActionResult result = game.processAction(null);

        assertTrue(result instanceof Failed);
        assertNotNull(((Failed) result).getReason());
        assertFalse(((Failed) result).getReason().isEmpty());
        assertEquals(pos(0, 0), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(1, 0)) instanceof Empty);
        assertEquals(0, historySize(state));
        assertFalse(game.isIsExitSpecified());
    }
}
