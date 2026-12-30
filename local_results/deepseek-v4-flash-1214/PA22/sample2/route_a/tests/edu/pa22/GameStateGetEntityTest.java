package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GameStateGetEntityTest {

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
    void test_10_game_state_get_entity_01() {
        GameState state = buildState();
        Entity entity = state.getEntity(pos(2, 1));
        assertInstanceOf(Player.class, entity);
        assertEquals(0, ((Player) entity).getId());
    }

    @Test
    void test_10_game_state_get_entity_02() {
        GameState state = buildState();
        state.getEntities().remove(pos(1, 1));
        assertNull(state.getEntity(pos(1, 1)));
    }

    @Test
    void test_10_game_state_get_entity_03() {
        GameState state = buildState();
        assertInstanceOf(Empty.class, state.getEntity(pos(1, 3)));
    }

    @Test
    void test_10_game_state_get_entity_04() {
        GameState state = buildState();
        Entity entity = state.getEntity(pos(3, 1));
        assertInstanceOf(Box.class, entity);
        assertEquals(0, ((Box) entity).getPlayerId());
    }

    @Test
    void test_10_game_state_get_entity_05() {
        GameState state = buildState();
        assertInstanceOf(Wall.class, state.getEntity(pos(0, 0)));
    }

    @Test
    void test_10_game_state_get_entity_06() {
        GameState state = buildState();
        assertInstanceOf(Empty.class, state.getEntity(pos(1, 1)));
    }
}
