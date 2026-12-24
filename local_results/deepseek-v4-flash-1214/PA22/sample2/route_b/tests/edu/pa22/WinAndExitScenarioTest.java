package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Stack;

import org.junit.jupiter.api.Test;

/**
 * Scenario 04: winning condition detection through shouldStop and Exit handling.
 */
public class WinAndExitScenarioTest {

    private static final String WIN_MAP = String.join("\n",
            "-1",
            "#####",
            "#Aa@#",
            "#####");

    private final Pa22Factory factory = Pa22Factory.eINSTANCE;

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static GameState stateFromMap(GameMap map) {
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setUndoQuota(map.getUndoLimit());
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(new HashMap<>(map.getMap()));
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
        state.setHistory(new Stack<>());
        return state;
    }

    @Test
    public void pushingBoxOntoDestinationWinsAndShouldStop() {
        PA22Helper helper = factory.createPA22Helper();
        GameState state = stateFromMap(helper.parseGameMap(WIN_MAP));
        TerminalSokobanGame game = factory.createTerminalSokobanGame();
        game.setState(state);

        assertFalse(state.isWin());
        assertFalse(game.shouldStop());
        assertFalse(game.isIsExitSpecified());

        Move right = factory.createRight();
        right.setInitiator(0);
        ActionResult result = game.processAction(right);
        assertInstanceOf(Success.class, result);

        assertInstanceOf(Box.class, state.getEntity(pos(3, 1)));
        assertEquals(0, ((Box) state.getEntity(pos(3, 1))).getPlayerId());
        assertEquals(pos(2, 1), state.getPlayerPositionById(0));
        assertTrue(state.isWin());
        assertTrue(game.shouldStop());
        assertFalse(game.isIsExitSpecified());

        ActionResult undoResult = game.processAction(factory.createUndo());
        assertInstanceOf(Success.class, undoResult);
        assertFalse(state.isWin());
        assertFalse(game.shouldStop());
        assertInstanceOf(Box.class, state.getEntity(pos(2, 1)));
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
    }

    @Test
    public void exitActionMarksGameToStopWithoutChangingState() {
        PA22Helper helper = factory.createPA22Helper();
        GameState state = stateFromMap(helper.parseGameMap(WIN_MAP));
        TerminalSokobanGame game = factory.createTerminalSokobanGame();
        game.setState(state);

        assertFalse(state.isWin());
        assertFalse(game.shouldStop());

        Exit exit = factory.createExit();
        ActionResult result = game.processAction(exit);
        assertInstanceOf(Success.class, result);

        assertTrue(game.isIsExitSpecified());
        assertTrue(game.shouldStop());
        assertFalse(state.isWin());
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertInstanceOf(Box.class, state.getEntity(pos(2, 1)));
        assertInstanceOf(Empty.class, state.getEntity(pos(3, 1)));
    }
}
