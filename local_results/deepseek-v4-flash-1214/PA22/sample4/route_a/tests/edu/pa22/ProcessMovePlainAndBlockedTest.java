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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

class ProcessMovePlainAndBlockedTest {

    // 02_process_move_plain_and_blocked-01
    @Test
    void plainMoveIntoEmptySucceedsWithoutCheckpoint() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 2, entities);
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        Right action = Pa22Factory.eINSTANCE.createRight();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Success);
        assertSame(action, result.getAction());
        assertEquals(1, state.getPlayerPositionById(0).getX());
        assertEquals(0, state.getPlayerPositionById(0).getY());
        assertTrue(state.getEntity(pos(0, 0)) instanceof Empty);
        assertEquals(0, historySize(state));
        assertNotNull(state.getCurrentTransition());
        assertNotNull(state.getCurrentTransition().getMoves());
        assertFalse(state.getCurrentTransition().getMoves().isEmpty());
        assertEquals(pos(1, 0), state.getCurrentTransition().getMoves().get(pos(0, 0)));
    }

    // 02_process_move_plain_and_blocked-02
    @Test
    void moveIntoCellOccupiedByAnotherPlayerFails() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), player(1));
        GameState state = newState(2, 1, 2, entities);
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        Right action = Pa22Factory.eINSTANCE.createRight();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Failed);
        assertNotNull(((Failed) result).getReason());
        assertFalse(((Failed) result).getReason().isEmpty());
        assertEquals(pos(0, 0), state.getPlayerPositionById(0));
        assertEquals(pos(1, 0), state.getPlayerPositionById(1));
        assertEquals(0, historySize(state));
    }

    // 02_process_move_plain_and_blocked-03
    @Test
    void moveIntoBoxOwnedByAnotherPlayerFails() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), box(1));
        entities.put(pos(2, 0), empty());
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
    }

    // 02_process_move_plain_and_blocked-04
    @Test
    void moveIntoWallFails() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), wall());
        GameState state = newState(2, 1, 2, entities);
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        Right action = Pa22Factory.eINSTANCE.createRight();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Failed);
        assertNotNull(((Failed) result).getReason());
        assertFalse(((Failed) result).getReason().isEmpty());
        assertEquals(pos(0, 0), state.getPlayerPositionById(0));
        assertEquals(0, historySize(state));
        assertTrue(currentTransitionEmpty(state));
    }

    // 02_process_move_plain_and_blocked-05
    @Test
    void moveOutsideBoardFails() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        GameState state = newState(1, 1, 2, entities);
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        Right action = Pa22Factory.eINSTANCE.createRight();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Failed);
        assertNotNull(((Failed) result).getReason());
        assertFalse(((Failed) result).getReason().isEmpty());
        assertEquals(pos(0, 0), state.getPlayerPositionById(0));
        assertEquals(0, historySize(state));
        assertFalse(game.isIsExitSpecified());
    }
}
