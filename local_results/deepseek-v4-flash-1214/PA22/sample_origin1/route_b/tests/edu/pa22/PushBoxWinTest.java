package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Stack;

import org.junit.jupiter.api.Test;

public class PushBoxWinTest {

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
    public void pushMovesBoxThenPlayerAndRecordsCheckpoint() {
        GameState state = stateFromText(String.join("\n",
                "2",
                "#####",
                "#Aa@#",
                "#####"));
        TerminalSokobanGame game = gameWithState(state);

        Right push = factory.createRight();
        push.setInitiator(0);
        ActionResult result = game.processAction(push);

        assertTrue(result instanceof Success);
        assertTrue(result.getAction() == push);

        assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
        assertEquals(0, ((Box) state.getEntity(pos(3, 1))).getPlayerId());
        assertTrue(state.getEntity(pos(2, 1)) instanceof Player);
        assertEquals(0, ((Player) state.getEntity(pos(2, 1))).getId());
        assertTrue(state.getEntity(pos(1, 1)) instanceof Empty);

        assertEquals(1, state.getHistory().size());
        GameStateTransition checkpoint = state.getHistory().peek();
        assertNotNull(checkpoint.getMoves());
        assertEquals(2, checkpoint.getMoves().size());
        assertEquals(pos(3, 1), checkpoint.getMoves().get(pos(2, 1)));
        assertEquals(pos(2, 1), checkpoint.getMoves().get(pos(1, 1)));
        assertTrue(transitionEmpty(state.getCurrentTransition()));

        assertEquals(2, state.getUndoQuota());
        assertTrue(state.isWin());
        assertTrue(game.shouldStop());
        assertFalse(game.isIsExitSpecified());
    }

    @Test
    public void twoPlayersPushOwnBoxesUntilVictoryAndUndoLastPush() {
        GameState state = stateFromText(String.join("\n",
                "3",
                "########",
                "#Aa@Bb@#",
                "########"));
        TerminalSokobanGame game = gameWithState(state);

        Right player0Push = factory.createRight();
        player0Push.setInitiator(0);
        ActionResult first = game.processAction(player0Push);
        assertTrue(first instanceof Success);

        assertEquals(pos(2, 1), state.getPlayerPositionById(0));
        assertEquals(pos(4, 1), state.getPlayerPositionById(1));
        assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
        assertTrue(state.getEntity(pos(5, 1)) instanceof Box);
        assertEquals(1, state.getHistory().size());
        assertFalse(state.isWin());
        assertFalse(game.shouldStop());

        Right player1Push = factory.createRight();
        player1Push.setInitiator(1);
        ActionResult second = game.processAction(player1Push);
        assertTrue(second instanceof Success);

        assertEquals(pos(5, 1), state.getPlayerPositionById(1));
        assertTrue(state.getEntity(pos(6, 1)) instanceof Box);
        assertEquals(1, ((Box) state.getEntity(pos(6, 1))).getPlayerId());
        assertEquals(2, state.getHistory().size());
        assertTrue(state.isWin());
        assertTrue(game.shouldStop());

        Undo undo = factory.createUndo();
        undo.setInitiator(1);
        ActionResult undoResult = game.processAction(undo);
        assertTrue(undoResult instanceof Success);

        assertEquals(pos(4, 1), state.getPlayerPositionById(1));
        assertTrue(state.getEntity(pos(5, 1)) instanceof Box);
        assertEquals(1, ((Box) state.getEntity(pos(5, 1))).getPlayerId());
        assertTrue(state.getEntity(pos(6, 1)) instanceof Empty);
        assertEquals(pos(2, 1), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
        assertEquals(1, state.getHistory().size());
        assertEquals(2, state.getUndoQuota());
        assertFalse(state.isWin());
        assertFalse(game.shouldStop());
    }

    @Test
    public void cannotPushOtherPlayersBoxOrMoveThroughPlayer() {
        GameState state = stateFromText(String.join("\n",
                "1",
                "#######",
                "#AB####",
                "#ba@@.#",
                "#######"));
        TerminalSokobanGame game = gameWithState(state);

        Down player0OntoBoxB = factory.createDown();
        player0OntoBoxB.setInitiator(0);
        ActionResult result0 = game.processAction(player0OntoBoxB);
        assertTrue(result0 instanceof Failed);
        assertFalse(((Failed) result0).getReason().isEmpty());

        Down player1OntoBoxA = factory.createDown();
        player1OntoBoxA.setInitiator(1);
        ActionResult result1 = game.processAction(player1OntoBoxA);
        assertTrue(result1 instanceof Failed);
        assertFalse(((Failed) result1).getReason().isEmpty());

        Right player0OntoPlayer1 = factory.createRight();
        player0OntoPlayer1.setInitiator(0);
        ActionResult result2 = game.processAction(player0OntoPlayer1);
        assertTrue(result2 instanceof Failed);
        assertFalse(((Failed) result2).getReason().isEmpty());

        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertEquals(pos(2, 1), state.getPlayerPositionById(1));
        assertTrue(state.getEntity(pos(1, 2)) instanceof Box);
        assertEquals(1, ((Box) state.getEntity(pos(1, 2))).getPlayerId());
        assertTrue(state.getEntity(pos(2, 2)) instanceof Box);
        assertEquals(0, ((Box) state.getEntity(pos(2, 2))).getPlayerId());
        assertTrue(state.getHistory().isEmpty());
        assertTrue(transitionEmpty(state.getCurrentTransition()));
        assertFalse(state.isWin());
    }
}
