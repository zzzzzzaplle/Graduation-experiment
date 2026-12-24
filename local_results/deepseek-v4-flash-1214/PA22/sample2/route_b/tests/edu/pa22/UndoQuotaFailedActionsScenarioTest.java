package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Stack;

import org.junit.jupiter.api.Test;

/**
 * Scenario 03: failed actions, undo quota decrement, exhaustion and unlimited quota.
 */
public class UndoQuotaFailedActionsScenarioTest {

    private static final String TWO_PLAYER_BLOCKED_MAP = String.join("\n",
            "1",
            "########",
            "#AabB..#",
            "#..@.@.#",
            "########");

    private static final String SINGLE_PUSH_MAP = String.join("\n",
            "#####",
            "#Aa@#",
            "#####");

    private static final String SINGLE_PUSH_UNLIMITED_MAP = String.join("\n",
            "-1",
            "#####",
            "#Aa@#",
            "#####");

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

    private static String fullMap(int undoLimit) {
        return undoLimit + "\n" + SINGLE_PUSH_MAP;
    }

    private static Move move(Move action, int initiator) {
        action.setInitiator(initiator);
        return action;
    }

    private void assertTwoPlayerStateUnchanged(GameState state) {
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertEquals(pos(4, 1), state.getPlayerPositionById(1));
        assertInstanceOf(Box.class, state.getEntity(pos(2, 1)));
        assertInstanceOf(Box.class, state.getEntity(pos(3, 1)));
        assertEquals(1, state.getUndoQuota());
        assertTrue(state.getHistory().isEmpty());
    }

    @Test
    public void invalidInputUnknownPlayerAndBlockedMovesFailWithoutChangingState() {
        PA22Helper helper = factory.createPA22Helper();
        GameState state = stateFromMap(helper.parseGameMap(TWO_PLAYER_BLOCKED_MAP));
        TerminalSokobanGame game = factory.createTerminalSokobanGame();
        game.setState(state);

        InvalidInput invalid = factory.createInvalidInput();
        invalid.setInitiator(-1);
        invalid.setMessage("??");
        ActionResult invalidResult = game.processAction(invalid);
        assertInstanceOf(Failed.class, invalidResult);
        assertNotNull(((Failed) invalidResult).getReason());
        assertFalse(((Failed) invalidResult).getReason().isEmpty());
        assertTwoPlayerStateUnchanged(state);

        ActionResult unknownPlayer = game.processAction(move(factory.createRight(), 7));
        assertInstanceOf(Failed.class, unknownPlayer);
        assertNotNull(((Failed) unknownPlayer).getReason());
        assertFalse(((Failed) unknownPlayer).getReason().isEmpty());
        assertTwoPlayerStateUnchanged(state);

        ActionResult blockedByOwnBoxChainA = game.processAction(move(factory.createRight(), 0));
        assertInstanceOf(Failed.class, blockedByOwnBoxChainA);
        assertTwoPlayerStateUnchanged(state);

        ActionResult blockedByOwnBoxChainB = game.processAction(move(factory.createLeft(), 1));
        assertInstanceOf(Failed.class, blockedByOwnBoxChainB);
        assertTwoPlayerStateUnchanged(state);

        ActionResult intoWallA = game.processAction(move(factory.createUp(), 0));
        assertInstanceOf(Failed.class, intoWallA);
        assertTwoPlayerStateUnchanged(state);

        ActionResult intoWallB = game.processAction(move(factory.createUp(), 1));
        assertInstanceOf(Failed.class, intoWallB);
        assertTwoPlayerStateUnchanged(state);

        Undo undoWithNothing = factory.createUndo();
        undoWithNothing.setInitiator(0);
        ActionResult undoResult = game.processAction(undoWithNothing);
        assertInstanceOf(Success.class, undoResult);
        assertTwoPlayerStateUnchanged(state);
    }

    @Test
    public void finiteQuotaDecrementsOnCheckpointUndoAndExhausts() {
        PA22Helper helper = factory.createPA22Helper();
        GameState state = stateFromMap(helper.parseGameMap(fullMap(1)));
        TerminalSokobanGame game = factory.createTerminalSokobanGame();
        game.setState(state);

        assertInstanceOf(Success.class, game.processAction(move(factory.createRight(), 0)));
        assertEquals(pos(2, 1), state.getPlayerPositionById(0));
        assertInstanceOf(Box.class, state.getEntity(pos(3, 1)));
        assertEquals(1, state.getHistory().size());
        assertEquals(1, state.getUndoQuota());
        assertTrue(state.isWin());

        ActionResult undoResult = game.processAction(factory.createUndo());
        assertInstanceOf(Success.class, undoResult);
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertInstanceOf(Box.class, state.getEntity(pos(2, 1)));
        assertInstanceOf(Empty.class, state.getEntity(pos(3, 1)));
        assertTrue(state.getHistory().isEmpty());
        assertEquals(0, state.getUndoQuota());
        assertFalse(state.isWin());

        ActionResult exhaustedUndo = game.processAction(factory.createUndo());
        assertInstanceOf(Failed.class, exhaustedUndo);
        assertNotNull(((Failed) exhaustedUndo).getReason());
        assertEquals(0, state.getUndoQuota());
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertInstanceOf(Box.class, state.getEntity(pos(2, 1)));
    }

    @Test
    public void unlimitedQuotaStaysUnlimitedAcrossCheckpointUndos() {
        PA22Helper helper = factory.createPA22Helper();
        GameState state = stateFromMap(helper.parseGameMap(SINGLE_PUSH_UNLIMITED_MAP));
        TerminalSokobanGame game = factory.createTerminalSokobanGame();
        game.setState(state);

        assertEquals(-1, state.getUndoQuota());

        assertInstanceOf(Success.class, game.processAction(move(factory.createRight(), 0)));
        assertEquals(-1, state.getUndoQuota());
        assertTrue(state.isWin());

        assertInstanceOf(Success.class, game.processAction(factory.createUndo()));
        assertEquals(-1, state.getUndoQuota());
        assertFalse(state.isWin());
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertInstanceOf(Box.class, state.getEntity(pos(2, 1)));
        assertTrue(state.getHistory().isEmpty());

        assertInstanceOf(Success.class, game.processAction(move(factory.createRight(), 0)));
        assertEquals(-1, state.getUndoQuota());
        assertInstanceOf(Success.class, game.processAction(factory.createUndo()));
        assertEquals(-1, state.getUndoQuota());
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
    }
}
