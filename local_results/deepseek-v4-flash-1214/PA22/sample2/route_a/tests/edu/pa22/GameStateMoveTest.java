package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Stack;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class GameStateMoveTest {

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
        state.setUndoQuota(1);
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(map.getMap());
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
        state.setHistory(new Stack<GameStateTransition>());
        return state;
    }

    @Test
    void test_05_game_state_move_01() {
        GameState state = buildState();
        state.move(pos(2, 1), pos(1, 1));

        Entity moved = state.getEntity(pos(1, 1));
        assertInstanceOf(Player.class, moved);
        assertEquals(0, ((Player) moved).getId());
        assertInstanceOf(Empty.class, state.getEntity(pos(2, 1)));
        assertNotNull(state.getCurrentTransition().getMoves());
        assertEquals(pos(1, 1), state.getCurrentTransition().getMoves().get(pos(2, 1)));
        assertTrue(state.getHistory().isEmpty());
        assertEquals(1, state.getUndoQuota());
        Entity box = state.getEntity(pos(3, 1));
        assertInstanceOf(Box.class, box);
        assertEquals(0, ((Box) box).getPlayerId());
    }

    @Test
    void test_05_game_state_move_02() {
        GameState state = buildState();
        state.move(pos(3, 1), pos(4, 1));

        Entity moved = state.getEntity(pos(4, 1));
        assertInstanceOf(Box.class, moved);
        assertEquals(0, ((Box) moved).getPlayerId());
        assertInstanceOf(Empty.class, state.getEntity(pos(3, 1)));
        assertNotNull(state.getCurrentTransition().getMoves());
        assertEquals(pos(4, 1), state.getCurrentTransition().getMoves().get(pos(3, 1)));
        assertTrue(state.getHistory().isEmpty());
        assertEquals(1, state.getUndoQuota());
        Entity player = state.getEntity(pos(2, 1));
        assertInstanceOf(Player.class, player);
        assertEquals(0, ((Player) player).getId());
    }
}
