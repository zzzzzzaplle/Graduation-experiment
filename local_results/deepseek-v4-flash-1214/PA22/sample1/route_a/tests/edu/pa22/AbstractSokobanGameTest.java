package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AbstractSokobanGameTest {

    private GameState state;
    private TerminalSokobanGame game;

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static Player player(int id) {
        Player p = Pa22Factory.eINSTANCE.createPlayer();
        p.setId(id);
        return p;
    }

    private static Box box(int ownerId) {
        Box b = Pa22Factory.eINSTANCE.createBox();
        b.setPlayerId(ownerId);
        return b;
    }

    private static Empty empty() {
        return Pa22Factory.eINSTANCE.createEmpty();
    }

    private GameState newFilledState(int width, int height, int quota) {
        GameState s = Pa22Factory.eINSTANCE.createGameState();
        s.setBoardWidth(width);
        s.setBoardHeight(height);
        s.setUndoQuota(quota);
        Map<Position, Entity> entities = new HashMap<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (x == 0 || y == 0 || x == width - 1 || y == height - 1) {
                    entities.put(pos(x, y), Pa22Factory.eINSTANCE.createWall());
                } else {
                    entities.put(pos(x, y), empty());
                }
            }
        }
        s.setEntities(entities);
        s.setHistory(new Stack<>());
        s.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
        return s;
    }

    private void put(Position p, Entity e) {
        state.getEntities().put(p, e);
    }

    private boolean isEmptyTransition() {
        GameStateTransition t = state.getCurrentTransition();
        return t.getMoves() == null || t.getMoves().isEmpty();
    }

    private Action moveAction(Action action, int initiator) {
        action.setInitiator(initiator);
        return action;
    }

    @BeforeEach
    void setUp() {
        state = newFilledState(5, 5, 2);
        game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
        game.setState(state);
    }

    @Test
    void shouldStopFalseWhenNotExitAndNotWin() {
        state.getDestinations().add(pos(3, 3));
        assertFalse(game.shouldStop());
    }

    @Test
    void shouldStopTrueWhenExitSpecified() {
        state.getDestinations().add(pos(3, 3));
        game.setIsExitSpecified(true);
        assertTrue(game.shouldStop());
    }

    @Test
    void shouldStopTrueWhenWon() {
        state.getDestinations().add(pos(2, 2));
        put(pos(2, 2), box(0));
        assertTrue(game.shouldStop());
    }

    @Test
    void processInvalidInputFailsWithReasonAndLeavesStateUnchanged() {
        Player p = player(0);
        put(pos(1, 1), p);
        InvalidInput action = Pa22Factory.eINSTANCE.createInvalidInput();
        action.setInitiator(-1);
        action.setMessage(StringResources.INVALID_INPUT_MESSAGE);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Failed);
        assertNotNull(((Failed) result).getReason());
        assertFalse(((Failed) result).getReason().isEmpty());
        assertSame(action, result.getAction());
        assertSame(p, state.getEntity(pos(1, 1)));
        assertTrue(state.getHistory().isEmpty());
        assertTrue(isEmptyTransition());
        assertFalse(game.isIsExitSpecified());
    }

    @Test
    void processExitSucceedsAndMarksExit() {
        Exit action = Pa22Factory.eINSTANCE.createExit();
        action.setInitiator(-1);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Success);
        assertSame(action, result.getAction());
        assertTrue(game.isIsExitSpecified());
    }

    @Test
    void processPlainStepMovesPlayerWithoutCheckpoint() {
        Player p = player(0);
        put(pos(2, 2), p);
        put(pos(2, 1), empty());
        Action action = moveAction(Pa22Factory.eINSTANCE.createUp(), 0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Success);
        assertSame(action, result.getAction());
        assertSame(p, state.getEntity(pos(2, 1)));
        assertTrue(state.getEntity(pos(2, 2)) instanceof Empty);
        assertTrue(state.getHistory().isEmpty());
        Map<Position, Position> moves = state.getCurrentTransition().getMoves();
        assertNotNull(moves);
        assertEquals(pos(2, 1), moves.get(pos(2, 2)));
    }

    @Test
    void processPushMovesBoxThenPlayerAndCheckpointsOnce() {
        Player p = player(0);
        Box b = box(0);
        put(pos(1, 2), p);
        put(pos(2, 2), b);
        put(pos(3, 2), empty());
        Action action = moveAction(Pa22Factory.eINSTANCE.createRight(), 0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Success);
        assertSame(action, result.getAction());
        assertSame(p, state.getEntity(pos(2, 2)));
        assertSame(b, state.getEntity(pos(3, 2)));
        assertTrue(state.getEntity(pos(1, 2)) instanceof Empty);

        assertEquals(1, state.getHistory().size());
        GameStateTransition recorded = state.getHistory().peek();
        assertNotNull(recorded.getMoves());
        assertEquals(pos(3, 2), recorded.getMoves().get(pos(2, 2)));
        assertEquals(pos(2, 2), recorded.getMoves().get(pos(1, 2)));
        assertTrue(isEmptyTransition());
    }

    @Test
    void processPushBlockedByWallFailsAndDoesNotChangeState() {
        Player p = player(0);
        Box b = box(0);
        put(pos(1, 2), p);
        put(pos(2, 2), b);
        put(pos(3, 2), Pa22Factory.eINSTANCE.createWall());
        Action action = moveAction(Pa22Factory.eINSTANCE.createRight(), 0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Failed);
        assertFalse(((Failed) result).getReason().isEmpty());
        assertSame(p, state.getEntity(pos(1, 2)));
        assertSame(b, state.getEntity(pos(2, 2)));
        assertTrue(state.getHistory().isEmpty());
        assertTrue(isEmptyTransition());
    }

    @Test
    void processPushOfOtherPlayersBoxFails() {
        Player p = player(0);
        Box b = box(1);
        put(pos(1, 2), p);
        put(pos(2, 2), b);
        put(pos(3, 2), empty());
        Action action = moveAction(Pa22Factory.eINSTANCE.createRight(), 0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Failed);
        assertFalse(((Failed) result).getReason().isEmpty());
        assertSame(p, state.getEntity(pos(1, 2)));
        assertSame(b, state.getEntity(pos(2, 2)));
        assertTrue(state.getHistory().isEmpty());
        assertTrue(isEmptyTransition());
    }

    @Test
    void processPushBlockedByAnotherPlayerFails() {
        Player p = player(0);
        Box b = box(0);
        Player other = player(1);
        put(pos(1, 2), p);
        put(pos(2, 2), b);
        put(pos(3, 2), other);
        Action action = moveAction(Pa22Factory.eINSTANCE.createRight(), 0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Failed);
        assertSame(p, state.getEntity(pos(1, 2)));
        assertSame(b, state.getEntity(pos(2, 2)));
        assertSame(other, state.getEntity(pos(3, 2)));
        assertTrue(state.getHistory().isEmpty());
    }

    @Test
    void processMoveBlockedByWallFails() {
        Player p = player(0);
        put(pos(1, 1), p);
        Action action = moveAction(Pa22Factory.eINSTANCE.createUp(), 0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Failed);
        assertFalse(((Failed) result).getReason().isEmpty());
        assertSame(p, state.getEntity(pos(1, 1)));
        assertTrue(state.getHistory().isEmpty());
        assertTrue(isEmptyTransition());
    }

    @Test
    void processMoveIntoOtherPlayerFails() {
        Player p = player(0);
        Player other = player(1);
        put(pos(1, 2), p);
        put(pos(2, 2), other);
        Action action = moveAction(Pa22Factory.eINSTANCE.createRight(), 0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Failed);
        assertSame(p, state.getEntity(pos(1, 2)));
        assertSame(other, state.getEntity(pos(2, 2)));
    }

    @Test
    void processMoveWithUnknownPlayerFails() {
        put(pos(1, 2), player(0));
        Action action = moveAction(Pa22Factory.eINSTANCE.createRight(), 7);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Failed);
        assertFalse(((Failed) result).getReason().isEmpty());
        assertTrue(state.getHistory().isEmpty());
        assertTrue(isEmptyTransition());
    }

    @Test
    void processUndoFailsWhenQuotaIsZero() {
        state.setUndoQuota(0);
        Player p = player(0);
        put(pos(1, 1), p);
        Action action = moveAction(Pa22Factory.eINSTANCE.createUndo(), 0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Failed);
        assertFalse(((Failed) result).getReason().isEmpty());
        assertEquals(0, state.getUndoQuota());
        assertSame(p, state.getEntity(pos(1, 1)));
    }

    @Test
    void processUndoAfterPushRevertsBoardAndDecrementsQuota() {
        Player p = player(0);
        Box b = box(0);
        put(pos(1, 2), p);
        put(pos(2, 2), b);
        put(pos(3, 2), empty());
        game.processAction(moveAction(Pa22Factory.eINSTANCE.createRight(), 0));
        assertEquals(1, state.getHistory().size());

        Action undo = moveAction(Pa22Factory.eINSTANCE.createUndo(), 0);
        ActionResult result = game.processAction(undo);

        assertTrue(result instanceof Success);
        assertSame(undo, result.getAction());
        assertEquals(1, state.getUndoQuota());
        assertSame(p, state.getEntity(pos(1, 2)));
        assertSame(b, state.getEntity(pos(2, 2)));
        assertTrue(state.getEntity(pos(3, 2)) instanceof Empty);
        assertTrue(state.getHistory().isEmpty());
    }

    @Test
    void processUndoKeepsUnlimitedQuota() {
        state.setUndoQuota(-1);
        Player p = player(0);
        Box b = box(0);
        put(pos(1, 2), p);
        put(pos(2, 2), b);
        put(pos(3, 2), empty());
        game.processAction(moveAction(Pa22Factory.eINSTANCE.createRight(), 0));

        ActionResult result = game.processAction(moveAction(Pa22Factory.eINSTANCE.createUndo(), 0));

        assertTrue(result instanceof Success);
        assertEquals(-1, state.getUndoQuota());
        assertSame(p, state.getEntity(pos(1, 2)));
        assertSame(b, state.getEntity(pos(2, 2)));
    }

    @Test
    void processUndoSucceedsWithoutCheckpointWhenQuotaPositive() {
        state.setUndoQuota(2);
        Player p = player(0);
        put(pos(1, 1), p);

        ActionResult result = game.processAction(moveAction(Pa22Factory.eINSTANCE.createUndo(), 0));

        assertTrue(result instanceof Success);
        assertEquals(2, state.getUndoQuota());
        assertSame(p, state.getEntity(pos(1, 1)));
    }
}
