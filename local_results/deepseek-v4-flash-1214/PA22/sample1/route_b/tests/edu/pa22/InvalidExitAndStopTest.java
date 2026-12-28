package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class InvalidExitAndStopTest {

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static GameState stateFrom(String mapText) {
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        GameMap map = helper.parseGameMap(mapText);
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setUndoQuota(map.getUndoLimit());
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(map.getMap());
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
        state.setHistory(new java.util.Stack<>());
        return state;
    }

    private static TerminalSokobanGame gameWith(GameState state) {
        TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
        game.setState(state);
        return game;
    }

    @Test
    public void invalidInputFailsWithoutStateChangeAndExitMarksGameToStop() {
        GameState state = stateFrom("0\n######\n#A...#\n#.a@.#\n######");
        TerminalSokobanGame game = gameWith(state);

        assertFalse(game.shouldStop());
        assertFalse(game.isIsExitSpecified());
        assertFalse(state.isWin());

        InvalidInput invalid = Pa22Factory.eINSTANCE.createInvalidInput();
        invalid.setInitiator(-1);
        invalid.setMessage("bogus");

        ActionResult invalidResult = game.processAction(invalid);

        assertTrue(invalidResult instanceof Failed);
        assertSame(invalid, invalidResult.getAction());
        String reason = ((Failed) invalidResult).getReason();
        assertNotNull(reason);
        assertFalse(reason.isEmpty());
        assertFalse(game.isIsExitSpecified());
        assertFalse(game.shouldStop());
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(2, 2)) instanceof Box);
        assertTrue(state.getHistory().isEmpty());

        Exit exit = Pa22Factory.eINSTANCE.createExit();
        exit.setInitiator(-1);

        ActionResult exitResult = game.processAction(exit);

        assertTrue(exitResult instanceof Success);
        assertSame(exit, exitResult.getAction());
        assertTrue(game.isIsExitSpecified());
        assertTrue(game.shouldStop());
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
    }
}
