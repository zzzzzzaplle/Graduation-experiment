package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GameStatePlayerPositionLookupTest {

    private static final String MAP_TEXT = "1\n#######\n#A.B..#\n#a.b..#\n#@.@..#\n#######";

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
    void test_08_game_state_player_position_lookup_01() {
        GameState state = buildState();
        Position found = state.getPlayerPositionById(0);
        assertNotNull(found);
        assertEquals(pos(1, 1), found);
        Entity entity = state.getEntity(found);
        assertInstanceOf(Player.class, entity);
        assertEquals(0, ((Player) entity).getId());
    }

    @Test
    void test_08_game_state_player_position_lookup_02() {
        GameState state = buildState();
        Position found = state.getPlayerPositionById(1);
        assertNotNull(found);
        assertEquals(pos(3, 1), found);
        Entity entity = state.getEntity(found);
        assertInstanceOf(Player.class, entity);
        assertEquals(1, ((Player) entity).getId());
    }

    @Test
    void test_08_game_state_player_position_lookup_03() {
        GameState state = buildState();
        int entityCount = state.getEntities().size();
        assertNull(state.getPlayerPositionById(5));
        assertEquals(entityCount, state.getEntities().size());
    }
}
