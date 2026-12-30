package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Stack;

import org.junit.jupiter.api.Test;

class ProcessActionUndoTest {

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

    private static void assertNoPendingMoves(GameState state) {
        assertTrue(state.getCurrentTransition().getMoves() == null
                || state.getCurrentTransition().getMoves().isEmpty());
    }

    private static void assertRestored(GameState state) {
        Entity player = state.getEntity(pos(2, 1));
        assertInstanceOf(Player.class, player);
        assertEquals(0, ((Player) player).getId());
        Entity box = state.getEntity(pos(3, 1));
        assertInstanceOf(Box.class, box);
        assertEquals(0, ((Box) box).getPlayerId());
        assertInstanceOf(Empty.class, state.getEntity(pos(4, 1)));
        assertTrue(state.getHistory().isEmpty());
        assertNoPendingMoves(state);
    }

    @Test
    void test_13_process_action_undo_01() {
        GameState state = state();
        TerminalSokobanGame game = game(state);
        state.setUndoQuota(-1);
        Right move = Pa22Factory.eINSTANCE.createRight();
        move.setInitiator(0);
        game.processAction(move);
        Undo action = Pa22Factory.eINSTANCE.createUndo();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertInstanceOf(Success.class, result);
        assertRestored(state);
        assertEquals(-1, state.getUndoQuota());
    }

    @Test
    void test_13_process_action_undo_02() {
        GameState state = state();
        TerminalSokobanGame game = game(state);
        state.setUndoQuota(1);
        Right move = Pa22Factory.eINSTANCE.createRight();
        move.setInitiator(0);
        game.processAction(move);
        Undo action = Pa22Factory.eINSTANCE.createUndo();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertInstanceOf(Success.class, result);
        assertSame(action, result.getAction());
        assertRestored(state);
        assertEquals(0, state.getUndoQuota());
    }

    @Test
    void test_13_process_action_undo_03() {
        GameState state = state();
        TerminalSokobanGame game = game(state);
        state.setUndoQuota(0);
        Undo action = Pa22Factory.eINSTANCE.createUndo();
        action.setInitiator(0);
        int entityCount = state.getEntities().size();

        ActionResult result = game.processAction(action);

        assertInstanceOf(Failed.class, result);
        assertSame(action, result.getAction());
        assertEquals(StringResources.UNDO_QUOTA_RUN_OUT, ((Failed) result).getReason());
        assertEquals(0, state.getUndoQuota());
        assertEquals(entityCount, state.getEntities().size());
        assertEquals(0, state.getHistory().size());
    }

    @Test
    void test_13_process_action_undo_04() {
        GameState state = state();
        TerminalSokobanGame game = game(state);
        state.setUndoQuota(2);
        Left move = Pa22Factory.eINSTANCE.createLeft();
        move.setInitiator(0);
        game.processAction(move);
        Undo action = Pa22Factory.eINSTANCE.createUndo();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertInstanceOf(Success.class, result);
        Entity player = state.getEntity(pos(2, 1));
        assertInstanceOf(Player.class, player);
        assertEquals(0, ((Player) player).getId());
        assertInstanceOf(Empty.class, state.getEntity(pos(1, 1)));
        assertTrue(state.getHistory().isEmpty());
        assertEquals(2, state.getUndoQuota());
        assertNoPendingMoves(state);
    }

    @Test
    void test_13_process_action_undo_05() {
        GameState state = state();
        TerminalSokobanGame game = game(state);
        state.setUndoQuota(3);
        Undo action = Pa22Factory.eINSTANCE.createUndo();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertInstanceOf(Success.class, result);
        Entity player = state.getEntity(pos(2, 1));
        assertInstanceOf(Player.class, player);
        assertEquals(0, ((Player) player).getId());
        assertEquals(0, state.getHistory().size());
        assertEquals(3, state.getUndoQuota());
    }
}
