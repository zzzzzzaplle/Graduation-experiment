package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Stack;

import org.junit.jupiter.api.Test;

/**
 * Scenario 02: plain move, box push with checkpoint, and undo behavior.
 */
public class MovePushUndoScenarioTest {

    private static final String MOVE_PUSH_MAP = String.join("\n",
            "1",
            "########",
            "#A.a..@#",
            "########");

    private final Pa22Factory factory = Pa22Factory.eINSTANCE;

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static GameState stateFromMap(GameMap map) {
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setUndoQuota(map.getUndoLimit());
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(new HashMap<>(map.getMap()));
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
        state.setHistory(new Stack<>());
        return state;
    }

    private static void assertNoPendingMoves(GameState state) {
        if (state.getCurrentTransition() != null && state.getCurrentTransition().getMoves() != null) {
            assertTrue(state.getCurrentTransition().getMoves().isEmpty());
        }
    }

    private static Move moveAction(Move action, int initiator) {
        action.setInitiator(initiator);
        return action;
    }

    @Test
    public void plainMoveCanBeUndoneWithoutConsumingQuota() {
        PA22Helper helper = factory.createPA22Helper();
        GameState state = stateFromMap(helper.parseGameMap(MOVE_PUSH_MAP));
        TerminalSokobanGame game = factory.createTerminalSokobanGame();
        game.setState(state);

        Move right = moveAction(factory.createRight(), 0);
        ActionResult result = game.processAction(right);
        assertInstanceOf(Success.class, result);
        assertSame(right, result.getAction());

        assertEquals(pos(2, 1), state.getPlayerPositionById(0));
        assertInstanceOf(Empty.class, state.getEntity(pos(1, 1)));
        assertInstanceOf(Player.class, state.getEntity(pos(2, 1)));
        assertTrue(state.getHistory().isEmpty());
        assertFalse(state.getCurrentTransition().getMoves() == null
                || state.getCurrentTransition().getMoves().isEmpty());
        assertEquals(1, state.getUndoQuota());

        Undo undo = factory.createUndo();
        undo.setInitiator(0);
        ActionResult undoResult = game.processAction(undo);
        assertInstanceOf(Success.class, undoResult);

        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertInstanceOf(Empty.class, state.getEntity(pos(2, 1)));
        assertInstanceOf(Player.class, state.getEntity(pos(1, 1)));
        assertTrue(state.getHistory().isEmpty());
        assertNoPendingMoves(state);
        assertEquals(1, state.getUndoQuota());
    }

    @Test
    public void pushCreatesCheckpointAndCheckpointUndoConsumesQuota() {
        PA22Helper helper = factory.createPA22Helper();
        GameState state = stateFromMap(helper.parseGameMap(MOVE_PUSH_MAP));
        TerminalSokobanGame game = factory.createTerminalSokobanGame();
        game.setState(state);

        assertInstanceOf(Success.class, game.processAction(moveAction(factory.createRight(), 0)));
        assertEquals(pos(2, 1), state.getPlayerPositionById(0));

        ActionResult pushResult = game.processAction(moveAction(factory.createRight(), 0));
        assertInstanceOf(Success.class, pushResult);

        assertEquals(pos(3, 1), state.getPlayerPositionById(0));
        assertInstanceOf(Player.class, state.getEntity(pos(3, 1)));
        assertInstanceOf(Empty.class, state.getEntity(pos(2, 1)));
        assertInstanceOf(Empty.class, state.getEntity(pos(1, 1)));

        Entity boxEntity = state.getEntity(pos(4, 1));
        assertInstanceOf(Box.class, boxEntity);
        assertEquals(0, ((Box) boxEntity).getPlayerId());

        assertEquals(1, state.getHistory().size());
        assertNoPendingMoves(state);
        assertEquals(1, state.getUndoQuota());

        ActionResult undoResult = game.processAction(factory.createUndo());
        assertInstanceOf(Success.class, undoResult);

        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertInstanceOf(Empty.class, state.getEntity(pos(2, 1)));
        assertInstanceOf(Empty.class, state.getEntity(pos(4, 1)));
        Entity restoredBox = state.getEntity(pos(3, 1));
        assertInstanceOf(Box.class, restoredBox);
        assertEquals(0, ((Box) restoredBox).getPlayerId());
        assertTrue(state.getHistory().isEmpty());
        assertNoPendingMoves(state);
        assertEquals(0, state.getUndoQuota());

        ActionResult secondUndo = game.processAction(factory.createUndo());
        assertInstanceOf(Failed.class, secondUndo);
        assertNotNull(((Failed) secondUndo).getReason());
        assertFalse(((Failed) secondUndo).getReason().isEmpty());

        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertInstanceOf(Box.class, state.getEntity(pos(3, 1)));
        assertEquals(0, state.getUndoQuota());
    }
}
