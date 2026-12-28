package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class PushCheckpointAndWinTest {

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static GameState stateFrom(String mapText) {
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        GameMap map = helper.parseGameMap(mapText);
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setUndoQuota(map.getUndoLimit());
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(map.getMap());
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
        state.setHistory(new java.util.Stack<>());
        return state;
    }

    private static TerminalSokobanGame gameWith(GameState state) {
        TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
        game.setState(state);
        return game;
    }

    @Test
    public void pushingOwnBoxOntoDestinationRecordsCheckpointAndWins() {
        GameState state = stateFrom("0\n######\n#A...#\n#.a@.#\n######");
        TerminalSokobanGame game = gameWith(state);

        Down down = Pa22Factory.eINSTANCE.createDown();
        down.setInitiator(0);
        ActionResult stepResult = game.processAction(down);
        assertTrue(stepResult instanceof Success);
        assertFalse(state.isWin());
        assertFalse(game.shouldStop());
        assertTrue(state.getHistory().isEmpty());

        Right push = Pa22Factory.eINSTANCE.createRight();
        push.setInitiator(0);
        ActionResult pushResult = game.processAction(push);

        assertTrue(pushResult instanceof Success);
        assertSame(push, pushResult.getAction());

        assertTrue(state.getEntity(pos(2, 2)) instanceof Player);
        assertTrue(state.getEntity(pos(3, 2)) instanceof Box);
        assertEquals(0, ((Box) state.getEntity(pos(3, 2))).getPlayerId());
        assertTrue(state.getEntity(pos(1, 2)) instanceof Empty);

        assertEquals(1, state.getHistory().size());
        GameStateTransition checkpointed = state.getHistory().peek();
        assertNotNull(checkpointed.getMoves());
        assertEquals(2, checkpointed.getMoves().size());
        assertEquals(pos(3, 2), checkpointed.getMoves().get(pos(2, 2)));
        assertEquals(pos(2, 2), checkpointed.getMoves().get(pos(1, 2)));

        GameStateTransition fresh = state.getCurrentTransition();
        assertNotNull(fresh);
        assertTrue(fresh.getMoves() == null || fresh.getMoves().isEmpty());

        assertTrue(state.isWin());
        assertTrue(game.shouldStop());
        assertFalse(game.isIsExitSpecified());
    }

    @Test
    public void pushNotReachingDestinationDoesNotWinAndKeepsHistoryGrowing() {
        GameState state = stateFrom("2\n#######\n#A....#\n#.a..@#\n#######");
        TerminalSokobanGame game = gameWith(state);

        Down down = Pa22Factory.eINSTANCE.createDown();
        down.setInitiator(0);
        assertTrue(game.processAction(down) instanceof Success);

        Right push1 = Pa22Factory.eINSTANCE.createRight();
        push1.setInitiator(0);
        assertTrue(game.processAction(push1) instanceof Success);

        assertFalse(state.isWin());
        assertFalse(game.shouldStop());
        assertEquals(1, state.getHistory().size());
        assertEquals(pos(2, 2), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(3, 2)) instanceof Box);

        Right push2 = Pa22Factory.eINSTANCE.createRight();
        push2.setInitiator(0);
        assertTrue(game.processAction(push2) instanceof Success);

        assertFalse(state.isWin());
        assertEquals(2, state.getHistory().size());
        assertEquals(pos(3, 2), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(4, 2)) instanceof Box);
        assertTrue(state.getEntity(pos(5, 2)) instanceof Empty);
        assertEquals(2, state.getUndoQuota());
    }

    @Test
    public void directMoveAndCheckpointUpdateEntitiesTransitionAndHistory() {
        GameState state = stateFrom("1\n######\n#A...#\n#.a@.#\n######");

        Position from = pos(1, 1);
        Position to = pos(2, 1);
        state.move(from, to);

        assertTrue(state.getEntity(to) instanceof Player);
        assertTrue(state.getEntity(from) instanceof Empty);
        assertEquals(to, state.getPlayerPositionById(0));
        assertEquals(to, state.getCurrentTransition().getMoves().get(from));
        assertTrue(state.getHistory().isEmpty());

        GameStateTransition accumulated = state.getCurrentTransition();
        state.move(pos(2, 1), pos(3, 1));
        state.checkpoint();

        assertEquals(1, state.getHistory().size());
        assertSame(accumulated, state.getHistory().peek());
        assertEquals(2, state.getHistory().peek().getMoves().size());
        assertNotSame(accumulated, state.getCurrentTransition());
        assertTrue(state.getCurrentTransition().getMoves() == null
                || state.getCurrentTransition().getMoves().isEmpty());
        assertTrue(state.getEntity(pos(3, 1)) instanceof Player);
    }
}
