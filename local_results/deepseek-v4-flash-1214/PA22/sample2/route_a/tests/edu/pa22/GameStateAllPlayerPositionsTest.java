package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class GameStateAllPlayerPositionsTest {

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
    void test_09_game_state_all_player_positions_01() {
        GameState state = buildState();
        int entityCount = state.getEntities().size();
        EList<Position> positions = state.getAllPlayerPositions();
        assertEquals(2, positions.size());
        assertTrue(positions.contains(pos(1, 1)));
        assertTrue(positions.contains(pos(3, 1)));
        assertFalse(positions.contains(pos(1, 2)));
        assertFalse(positions.contains(pos(3, 2)));
        assertEquals(entityCount, state.getEntities().size());
    }

    @Test
    void test_09_game_state_all_player_positions_02() {
        GameState emptyState = Pa22Factory.eINSTANCE.createGameState();
        emptyState.setEntities(new HashMap<Position, Entity>());
        EList<Position> positions = emptyState.getAllPlayerPositions();
        assertNotNull(positions);
        assertTrue(positions.isEmpty());
    }
}
