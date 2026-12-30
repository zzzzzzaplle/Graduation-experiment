package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Stack;

import org.junit.jupiter.api.Test;

class ShouldStopConditionsTest {

    private static final String MAP_TEXT = "1\n######\n#.Aa.#\n#....#\n#@...#\n######";

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static GameState state() {
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        GameMap map = helper.parseGameMap(MAP_TEXT);
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setUndoQuota(1);
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(map.getMap());
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
        state.setHistory(new Stack<GameStateTransition>());
        return state;
    }

    private static TerminalSokobanGame game(GameState state) {
        TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
        game.setState(state);
        return game;
    }

    @Test
    void test_12_should_stop_conditions_01() {
        GameState state = state();
        TerminalSokobanGame game = game(state);
        game.setIsExitSpecified(true);
        assertTrue(game.shouldStop());
        assertFalse(state.isWin());
    }

    @Test
    void test_12_should_stop_conditions_02() {
        GameState state = state();
        TerminalSokobanGame game = game(state);
        Exit action = Pa22Factory.eINSTANCE.createExit();
        action.setInitiator(-1);
        game.processAction(action);
        assertTrue(game.shouldStop());
        assertTrue(game.isIsExitSpecified());
    }

    @Test
    void test_12_should_stop_conditions_03() {
        GameState state = state();
        TerminalSokobanGame game = game(state);
        state.getDestinations().clear();
        state.getDestinations().add(pos(3, 1));
        assertTrue(game.shouldStop());
        assertTrue(state.isWin());
        assertFalse(game.isIsExitSpecified());
    }

    @Test
    void test_12_should_stop_conditions_04() {
        GameState state = state();
        TerminalSokobanGame game = game(state);
        assertFalse(game.shouldStop());
        assertFalse(game.isIsExitSpecified());
        assertFalse(state.isWin());
    }
}
