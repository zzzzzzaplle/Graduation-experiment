package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Stack;

import org.junit.jupiter.api.Test;

public class UndoQuotaTest {

    private final Pa22Factory factory = Pa22Factory.eINSTANCE;

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private GameState stateFromText(String mapText) {
        GameMap map = factory.createPA22Helper().parseGameMap(mapText);
        GameState state = factory.createGameState();
        state.setUndoQuota(map.getUndoLimit());
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(new HashMap<>(map.getMap()));
        state.setCurrentTransition(factory.createGameStateTransition());
        state.setHistory(new Stack<>());
        return state;
    }

    private TerminalSokobanGame gameWithState(GameState state) {
        TerminalSokobanGame game = factory.createTerminalSokobanGame();
        game.setState(state);
        return game;
    }

    private static boolean transitionEmpty(GameStateTransition transition) {
        return transition == null || transition.getMoves() == null || transition.getMoves().isEmpty();
    }

    @Test
    public void undoRevertsLatestCheckpointAndUncheckpointedMoves() {
        GameState state = stateFromText(String.join("\n",
                "3",
                "#####",
                "#Aa@#",
                "#...#",
                "#####"));
        TerminalSokobanGame game = gameWithState(state);

        Right push = factory.createRight();
        push.setInitiator(0);
        assertTrue(game.processAction(push) instanceof Success);
        assertEquals(pos(2, 1), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
        assertEquals(1, state.getHistory().size());

        Down step = factory.createDown();
        step.setInitiator(0);
        assertTrue(game.processAction(step) instanceof Success);
        assertEquals(pos(2, 2), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(2, 1)) instanceof Empty);
        assertEquals(1, state.getHistory().size());
        assertFalse(transitionEmpty(state.getCurrentTransition()));

        Undo undo = factory.createUndo();
        undo.setInitiator(0);
        ActionResult undoResult = game.processAction(undo);

        assertTrue(undoResult instanceof Success);
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(2, 1)) instanceof Box);
        assertEquals(0, ((Box) state.getEntity(pos(2, 1))).getPlayerId());
        assertTrue(state.getEntity(pos(3, 1)) instanceof Empty);
        assertTrue(state.getEntity(pos(2, 2)) instanceof Empty);
        assertTrue(state.getHistory().isEmpty());
        assertTrue(transitionEmpty(state.getCurrentTransition()));
        assertEquals(2, state.getUndoQuota());
        assertFalse(state.isWin());
    }

    @Test
    public void undoWithoutCheckpointLeavesStateUnchanged() {
        GameState state = stateFromText(String.join("\n",
                "3",
                "#####",
                "#Aa@#",
                "#####"));
        assertTrue(state.getHistory().isEmpty());
        assertEquals(3, state.getUndoQuota());

        state.undo();

        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(2, 1)) instanceof Box);
        assertTrue(state.getEntity(pos(3, 1)) instanceof Empty);
        assertTrue(state.getHistory().isEmpty());
        assertEquals(3, state.getUndoQuota());
    }

    @Test
    public void undoFailsWhenQuotaIsZero() {
        GameState state = stateFromText(String.join("\n",
                "0",
                "#####",
                "#Aa@#",
                "#####"));
        TerminalSokobanGame game = gameWithState(state);

        Right push = factory.createRight();
        push.setInitiator(0);
        assertTrue(game.processAction(push) instanceof Success);
        assertEquals(0, state.getUndoQuota());
        assertEquals(1, state.getHistory().size());
        assertEquals(pos(2, 1), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(3, 1)) instanceof Box);

        Undo undo = factory.createUndo();
        undo.setInitiator(0);
        ActionResult result = game.processAction(undo);

        assertTrue(result instanceof Failed);
        assertNotNull(((Failed) result).getReason());
        assertFalse(((Failed) result).getReason().isEmpty());
        assertEquals(pos(2, 1), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
        assertTrue(state.getEntity(pos(2, 1)) instanceof Player);
        assertEquals(1, state.getHistory().size());
        assertEquals(0, state.getUndoQuota());
    }

    @Test
    public void finiteQuotaStopsFurtherUndoAfterBeingExhausted() {
        GameState state = stateFromText(String.join("\n",
                "1",
                "#####",
                "#Aa@#",
                "#####"));
        TerminalSokobanGame game = gameWithState(state);

        Right push = factory.createRight();
        push.setInitiator(0);
        assertTrue(game.processAction(push) instanceof Success);

        Undo firstUndo = factory.createUndo();
        firstUndo.setInitiator(0);
        assertTrue(game.processAction(firstUndo) instanceof Success);
        assertEquals(0, state.getUndoQuota());
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertTrue(state.getHistory().isEmpty());

        Right secondPush = factory.createRight();
        secondPush.setInitiator(0);
        assertTrue(game.processAction(secondPush) instanceof Success);
        assertEquals(1, state.getHistory().size());
        assertEquals(pos(2, 1), state.getPlayerPositionById(0));

        Undo secondUndo = factory.createUndo();
        secondUndo.setInitiator(0);
        ActionResult result = game.processAction(secondUndo);

        assertTrue(result instanceof Failed);
        assertFalse(((Failed) result).getReason().isEmpty());
        assertEquals(pos(2, 1), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
        assertEquals(1, state.getHistory().size());
        assertEquals(0, state.getUndoQuota());
    }

    @Test
    public void unlimitedQuotaNeverDecrements() {
        GameState state = stateFromText(String.join("\n",
                "-1",
                "#####",
                "#Aa@#",
                "#####"));
        TerminalSokobanGame game = gameWithState(state);

        Right firstPush = factory.createRight();
        firstPush.setInitiator(0);
        assertTrue(game.processAction(firstPush) instanceof Success);
        assertTrue(state.isWin());

        Undo firstUndo = factory.createUndo();
        firstUndo.setInitiator(0);
        assertTrue(game.processAction(firstUndo) instanceof Success);
        assertEquals(-1, state.getUndoQuota());
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertFalse(state.isWin());
        assertTrue(state.getHistory().isEmpty());

        Right secondPush = factory.createRight();
        secondPush.setInitiator(0);
        assertTrue(game.processAction(secondPush) instanceof Success);

        Undo secondUndo = factory.createUndo();
        secondUndo.setInitiator(0);
        assertTrue(game.processAction(secondUndo) instanceof Success);
        assertEquals(-1, state.getUndoQuota());
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(2, 1)) instanceof Box);
        assertTrue(state.getEntity(pos(3, 1)) instanceof Empty);
        assertTrue(state.getHistory().isEmpty());
    }
}
