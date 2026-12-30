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

class ProcessMoveMissingPlayerTest {

    // 04_process_move_missing_player-01
    @Test
    void moveWithInitiatorOutsideRangeFails() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 2, entities);
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        Right action = Pa22Factory.eINSTANCE.createRight();
        action.setInitiator(-1);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Failed);
        assertNotNull(((Failed) result).getReason());
        assertFalse(((Failed) result).getReason().isEmpty());
        assertEquals(pos(0, 0), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(1, 0)) instanceof Empty);
        assertEquals(0, historySize(state));
        assertFalse(game.isIsExitSpecified());
    }

    // 04_process_move_missing_player-02
    @Test
    void moveWithUnknownPlayerIdFails() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 2, entities);
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        Right action = Pa22Factory.eINSTANCE.createRight();
        action.setInitiator(5);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Failed);
        assertNotNull(((Failed) result).getReason());
        assertFalse(((Failed) result).getReason().isEmpty());
        assertEquals(2, state.getEntities().size());
        assertEquals(pos(0, 0), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(1, 0)) instanceof Empty);
        assertEquals(0, historySize(state));
        assertTrue(currentTransitionEmpty(state));
        assertFalse(game.isIsExitSpecified());
    }
}
