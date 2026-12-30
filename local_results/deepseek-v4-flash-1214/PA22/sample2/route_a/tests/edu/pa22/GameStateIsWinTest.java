package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GameStateIsWinTest {

    private static final String MAP_TEXT = "1\n######\n#.Aa.#\n#....#\n#@...#\n######";

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static GameState buildState() {
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        GameMap map = helper.parseGameMap(MAP_TEXT);
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(map.getMap());
        return state;
    }

    @Test
    void test_07_game_state_is_win_01() {
        GameState state = buildState();
        state.getDestinations().clear();
        state.getDestinations().add(pos(3, 1));
        state.getDestinations().add(pos(1, 3));
        assertFalse(state.isWin());
    }

    @Test
    void test_07_game_state_is_win_02() {
        GameState state = buildState();
        state.getDestinations().clear();
        state.getDestinations().add(pos(2, 1));
        assertFalse(state.isWin());
    }

    @Test
    void test_07_game_state_is_win_03() {
        GameState state = buildState();
        state.getDestinations().clear();
        state.getDestinations().add(pos(3, 1));
        int entityCount = state.getEntities().size();
        assertTrue(state.isWin());
        assertEquals(entityCount, state.getEntities().size());
    }

    @Test
    void test_07_game_state_is_win_04() {
        GameState state = buildState();
        int entityCount = state.getEntities().size();
        assertFalse(state.isWin());
        assertEquals(entityCount, state.getEntities().size());
    }
}
