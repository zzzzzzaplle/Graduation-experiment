package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class UndoAtomicRestoreTest {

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
    public void undoRestoresCheckpointAndSubsequentPlainMoveThenEarlierCheckpoint() {
        GameState state = stateFrom("2\n#######\n#A....#\n#.a..@#\n#######");
        TerminalSokobanGame game = gameWith(state);

        Down down = Pa22Factory.eINSTANCE.createDown();
        down.setInitiator(0);
        assertTrue(game.processAction(down) instanceof Success);

        Right push1 = Pa22Factory.eINSTANCE.createRight();
        push1.setInitiator(0);
        assertTrue(game.processAction(push1) instanceof Success);

        Right push2 = Pa22Factory.eINSTANCE.createRight();
        push2.setInitiator(0);
        assertTrue(game.processAction(push2) instanceof Success);

        Left plain = Pa22Factory.eINSTANCE.createLeft();
        plain.setInitiator(0);
        assertTrue(game.processAction(plain) instanceof Success);

        assertEquals(2, state.getHistory().size());
        assertEquals(pos(2, 2), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(4, 2)) instanceof Box);
        assertEquals(1, state.getCurrentTransition().getMoves().size());

        Undo undo1 = Pa22Factory.eINSTANCE.createUndo();
        undo1.setInitiator(0);
        ActionResult first = game.processAction(undo1);

        assertTrue(first instanceof Success);
        assertSame(undo1, first.getAction());
        assertEquals(pos(2, 2), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(3, 2)) instanceof Box);
        assertTrue(state.getEntity(pos(4, 2)) instanceof Empty);
        assertTrue(state.getEntity(pos(2, 2)) instanceof Player);
        assertEquals(1, state.getHistory().size());
        assertEquals(1, state.getUndoQuota());
        assertTrue(state.getCurrentTransition().getMoves() == null
                || state.getCurrentTransition().getMoves().isEmpty());

        Undo undo2 = Pa22Factory.eINSTANCE.createUndo();
        undo2.setInitiator(0);
        ActionResult second = game.processAction(undo2);

        assertTrue(second instanceof Success);
        assertEquals(pos(1, 2), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(2, 2)) instanceof Box);
        assertTrue(state.getEntity(pos(3, 2)) instanceof Empty);
        assertTrue(state.getEntity(pos(1, 2)) instanceof Player);
        assertTrue(state.getHistory().isEmpty());
        assertEquals(0, state.getUndoQuota());
        assertTrue(state.getCurrentTransition().getMoves() == null
                || state.getCurrentTransition().getMoves().isEmpty());
    }

    @Test
    public void zeroQuotaBlocksUndoAtGameAndKeepsStateWhenStateUndoCalledDirectly() {
        GameState state = stateFrom("0\n#######\n#A....#\n#.a..@#\n#######");
        TerminalSokobanGame game = gameWith(state);

        Down down = Pa22Factory.eINSTANCE.createDown();
        down.setInitiator(0);
        assertTrue(game.processAction(down) instanceof Success);

        Right push = Pa22Factory.eINSTANCE.createRight();
        push.setInitiator(0);
        assertTrue(game.processAction(push) instanceof Success);

        assertEquals(pos(2, 2), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(3, 2)) instanceof Box);
        assertEquals(1, state.getHistory().size());
        assertEquals(0, state.getUndoQuota());

        Undo undo = Pa22Factory.eINSTANCE.createUndo();
        undo.setInitiator(0);
        ActionResult result = game.processAction(undo);

        assertTrue(result instanceof Failed);
        assertFalse(((Failed) result).getReason() == null || ((Failed) result).getReason().isEmpty());
        assertSame(undo, result.getAction());
        assertEquals(pos(2, 2), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(3, 2)) instanceof Box);
        assertEquals(1, state.getHistory().size());
        assertEquals(0, state.getUndoQuota());

        state.undo();

        assertEquals(pos(2, 2), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(3, 2)) instanceof Box);
        assertEquals(1, state.getHistory().size());
        assertEquals(0, state.getUndoQuota());
    }

    @Test
    public void undoWithoutCheckpointRevertsPlainMovesWithoutDecrementingQuota() {
        GameState state = stateFrom("2\n#######\n#A....#\n#.a..@#\n#######");
        TerminalSokobanGame game = gameWith(state);

        Right moveRight = Pa22Factory.eINSTANCE.createRight();
        moveRight.setInitiator(0);
        assertTrue(game.processAction(moveRight) instanceof Success);
        assertEquals(pos(2, 1), state.getPlayerPositionById(0));

        Right moveRightAgain = Pa22Factory.eINSTANCE.createRight();
        moveRightAgain.setInitiator(0);
        assertTrue(game.processAction(moveRightAgain) instanceof Success);
        assertEquals(pos(3, 1), state.getPlayerPositionById(0));
        assertTrue(state.getHistory().isEmpty());
        assertTrue(state.getCurrentTransition().getMoves() != null
                && !state.getCurrentTransition().getMoves().isEmpty());

        Undo undo = Pa22Factory.eINSTANCE.createUndo();
        undo.setInitiator(0);
        ActionResult result = game.processAction(undo);

        assertTrue(result instanceof Success);
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(2, 1)) instanceof Empty);
        assertTrue(state.getEntity(pos(3, 1)) instanceof Empty);
        assertTrue(state.getHistory().isEmpty());
        assertEquals(2, state.getUndoQuota());
        assertTrue(state.getCurrentTransition().getMoves() == null
                || state.getCurrentTransition().getMoves().isEmpty());
    }

    @Test
    public void unlimitedUndoQuotaRemainsMinusOneAfterUndo() {
        GameState state = stateFrom("-1\n#######\n#A....#\n#.a..@#\n#######");
        TerminalSokobanGame game = gameWith(state);

        Down down = Pa22Factory.eINSTANCE.createDown();
        down.setInitiator(0);
        assertTrue(game.processAction(down) instanceof Success);

        Right push = Pa22Factory.eINSTANCE.createRight();
        push.setInitiator(0);
        assertTrue(game.processAction(push) instanceof Success);

        assertEquals(-1, state.getUndoQuota());
        assertTrue(state.getEntity(pos(3, 2)) instanceof Box);

        Undo undo = Pa22Factory.eINSTANCE.createUndo();
        undo.setInitiator(0);
        ActionResult result = game.processAction(undo);

        assertTrue(result instanceof Success);
        assertEquals(-1, state.getUndoQuota());
        assertEquals(pos(1, 2), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(2, 2)) instanceof Box);
        assertTrue(state.getEntity(pos(3, 2)) instanceof Empty);
        assertTrue(state.getHistory().isEmpty());
    }

    @Test
    public void undoWithNothingToUndoLeavesStateUnchanged() {
        GameState state = stateFrom("2\n#######\n#A....#\n#.a..@#\n#######");
        TerminalSokobanGame game = gameWith(state);

        Undo undo = Pa22Factory.eINSTANCE.createUndo();
        undo.setInitiator(0);
        ActionResult result = game.processAction(undo);

        assertTrue(result instanceof Success);
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertEquals(2, state.getUndoQuota());
        assertTrue(state.getHistory().isEmpty());
        assertTrue(state.getCurrentTransition().getMoves() == null
                || state.getCurrentTransition().getMoves().isEmpty());
    }
}
