package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Stack;

import org.junit.jupiter.api.Test;

class GameStateCheckpointUndoTest {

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
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
        state.setHistory(new Stack<GameStateTransition>());
        return state;
    }

    private static void assertTransitionEmpty(GameState state) {
        assertTrue(state.getCurrentTransition().getMoves() == null
                || state.getCurrentTransition().getMoves().isEmpty());
    }

    @Test
    void test_06_game_state_checkpoint_and_undo_01() {
        GameState state = buildState();
        state.setUndoQuota(1);
        state.move(pos(3, 1), pos(4, 1));
        state.move(pos(2, 1), pos(3, 1));
        state.checkpoint();

        assertEquals(1, state.getHistory().size());
        assertTransitionEmpty(state);
        assertInstanceOf(Box.class, state.getEntity(pos(4, 1)));
        assertInstanceOf(Player.class, state.getEntity(pos(3, 1)));
        assertEquals(1, state.getUndoQuota());

        state.undo();
        Entity player = state.getEntity(pos(2, 1));
        assertInstanceOf(Player.class, player);
        assertEquals(0, ((Player) player).getId());
        Entity box = state.getEntity(pos(3, 1));
        assertInstanceOf(Box.class, box);
        assertEquals(0, ((Box) box).getPlayerId());
        assertInstanceOf(Empty.class, state.getEntity(pos(4, 1)));
        assertTrue(state.getHistory().isEmpty());
        assertEquals(0, state.getUndoQuota());
        assertTransitionEmpty(state);
    }

    @Test
    void test_06_game_state_checkpoint_and_undo_02() {
        GameState state = buildState();
        state.setUndoQuota(3);
        state.undo();
        Entity player = state.getEntity(pos(2, 1));
        assertInstanceOf(Player.class, player);
        assertEquals(0, ((Player) player).getId());
        Entity box = state.getEntity(pos(3, 1));
        assertInstanceOf(Box.class, box);
        assertEquals(0, ((Box) box).getPlayerId());
        assertTrue(state.getHistory().isEmpty());
        assertEquals(3, state.getUndoQuota());
        assertTransitionEmpty(state);
    }

    @Test
    void test_06_game_state_checkpoint_and_undo_03() {
        GameState state = buildState();
        state.setUndoQuota(-1);
        state.move(pos(3, 1), pos(4, 1));
        state.move(pos(2, 1), pos(3, 1));
        state.checkpoint();
        state.undo();

        Entity player = state.getEntity(pos(2, 1));
        assertInstanceOf(Player.class, player);
        assertEquals(0, ((Player) player).getId());
        Entity box = state.getEntity(pos(3, 1));
        assertInstanceOf(Box.class, box);
        assertEquals(0, ((Box) box).getPlayerId());
        assertInstanceOf(Empty.class, state.getEntity(pos(4, 1)));
        assertTrue(state.getHistory().isEmpty());
        assertEquals(-1, state.getUndoQuota());
        assertTransitionEmpty(state);
    }

    @Test
    void test_06_game_state_checkpoint_and_undo_04() {
        GameState state = buildState();
        state.setUndoQuota(2);
        state.move(pos(2, 1), pos(1, 1));
        state.undo();

        Entity player = state.getEntity(pos(2, 1));
        assertInstanceOf(Player.class, player);
        assertEquals(0, ((Player) player).getId());
        assertInstanceOf(Empty.class, state.getEntity(pos(1, 1)));
        assertTrue(state.getHistory().isEmpty());
        assertEquals(2, state.getUndoQuota());
        assertTransitionEmpty(state);
    }
}
