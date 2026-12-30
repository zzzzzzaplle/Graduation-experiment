package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import java.util.Stack;

import org.junit.jupiter.api.Test;

class ProcessActionMoveAndPushTest {

    private static final String MAP_TEXT = "1\n######\n#.Aa.#\n#.bB.#\n#@..@#\n######";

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
        state.setUndoQuota(-1);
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
        Map<Position, Position> moves = state.getCurrentTransition().getMoves();
        assertTrue(moves == null || moves.isEmpty());
    }

    @Test
    void test_11_process_action_move_and_push_01() {
        GameState state = state();
        TerminalSokobanGame game = game(state);
        Left action = Pa22Factory.eINSTANCE.createLeft();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertInstanceOf(Success.class, result);
        assertSame(action, result.getAction());
        Entity player = state.getEntity(pos(1, 1));
        assertInstanceOf(Player.class, player);
        assertEquals(0, ((Player) player).getId());
        assertInstanceOf(Empty.class, state.getEntity(pos(2, 1)));
        assertEquals(0, state.getHistory().size());
        assertNotNull(state.getCurrentTransition().getMoves());
        assertEquals(pos(1, 1), state.getCurrentTransition().getMoves().get(pos(2, 1)));
        assertEquals(-1, state.getUndoQuota());
    }

    @Test
    void test_11_process_action_move_and_push_02() {
        GameState state = state();
        TerminalSokobanGame game = game(state);
        Left action = Pa22Factory.eINSTANCE.createLeft();
        action.setInitiator(7);

        ActionResult result = game.processAction(action);

        assertInstanceOf(Failed.class, result);
        assertEquals(StringResources.PLAYER_NOT_FOUND, ((Failed) result).getReason());
        Entity player = state.getEntity(pos(2, 1));
        assertInstanceOf(Player.class, player);
        assertEquals(0, ((Player) player).getId());
        assertEquals(0, state.getHistory().size());
        assertNoPendingMoves(state);
    }

    @Test
    void test_11_process_action_move_and_push_03() {
        GameState state = state();
        TerminalSokobanGame game = game(state);
        Down action = Pa22Factory.eINSTANCE.createDown();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertInstanceOf(Failed.class, result);
        assertNotNull(((Failed) result).getReason());
        Entity player = state.getEntity(pos(2, 1));
        assertInstanceOf(Player.class, player);
        assertEquals(0, ((Player) player).getId());
        Entity box = state.getEntity(pos(2, 2));
        assertInstanceOf(Box.class, box);
        assertEquals(1, ((Box) box).getPlayerId());
        assertEquals(0, state.getHistory().size());
        assertNoPendingMoves(state);
    }

    @Test
    void test_11_process_action_move_and_push_04() {
        GameState state = state();
        TerminalSokobanGame game = game(state);
        Exit action = Pa22Factory.eINSTANCE.createExit();
        action.setInitiator(-1);
        int entityCount = state.getEntities().size();

        ActionResult result = game.processAction(action);

        assertInstanceOf(Success.class, result);
        assertSame(action, result.getAction());
        assertTrue(game.isIsExitSpecified());
        assertTrue(game.shouldStop());
        assertEquals(entityCount, state.getEntities().size());
    }

    @Test
    void test_11_process_action_move_and_push_05() {
        GameState state = state();
        TerminalSokobanGame game = game(state);
        Right action = Pa22Factory.eINSTANCE.createRight();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertInstanceOf(Success.class, result);
        Entity box = state.getEntity(pos(4, 1));
        assertInstanceOf(Box.class, box);
        assertEquals(0, ((Box) box).getPlayerId());
        Entity player = state.getEntity(pos(3, 1));
        assertInstanceOf(Player.class, player);
        assertEquals(0, ((Player) player).getId());
        assertInstanceOf(Empty.class, state.getEntity(pos(2, 1)));
        assertEquals(1, state.getHistory().size());
        Map<Position, Position> moves = state.getHistory().peek().getMoves();
        assertNotNull(moves);
        assertTrue(moves.size() >= 2);
        assertEquals(pos(4, 1), moves.get(pos(3, 1)));
        assertEquals(pos(3, 1), moves.get(pos(2, 1)));
        assertNoPendingMoves(state);
        assertEquals(-1, state.getUndoQuota());
    }

    @Test
    void test_11_process_action_move_and_push_06() {
        GameState state = state();
        TerminalSokobanGame game = game(state);
        Up action = Pa22Factory.eINSTANCE.createUp();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertInstanceOf(Failed.class, result);
        assertSame(action, result.getAction());
        assertNotNull(((Failed) result).getReason());
        Entity player = state.getEntity(pos(2, 1));
        assertInstanceOf(Player.class, player);
        assertEquals(0, ((Player) player).getId());
        assertEquals(0, state.getHistory().size());
        assertNoPendingMoves(state);
    }

    @Test
    void test_11_process_action_move_and_push_07() {
        GameState state = state();
        TerminalSokobanGame game = game(state);
        InvalidInput action = Pa22Factory.eINSTANCE.createInvalidInput();
        action.setMessage(StringResources.INVALID_INPUT_MESSAGE);
        action.setInitiator(-1);
        int entityCount = state.getEntities().size();

        ActionResult result = game.processAction(action);

        assertInstanceOf(Failed.class, result);
        assertEquals(StringResources.INVALID_INPUT_MESSAGE, ((Failed) result).getReason());
        assertEquals(entityCount, state.getEntities().size());
        assertEquals(0, state.getHistory().size());
        assertNoPendingMoves(state);
    }
}
