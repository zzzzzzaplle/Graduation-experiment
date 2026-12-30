package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

class AbstractSokobanGameTest {

    static class SpyGameState extends GameState {
        int moveCalls;
        int checkpointCalls;
        int undoCalls;

        @Override
        public void move(Position from, Position to) {
            moveCalls++;
            super.move(from, to);
        }

        @Override
        public void checkpoint() {
            checkpointCalls++;
            super.checkpoint();
        }

        @Override
        public void undo() {
            undoCalls++;
            super.undo();
        }
    }

    private static TerminalSokobanGame gameWith(GameState state) {
        TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
        game.setState(state);
        return game;
    }

    @Test
    void shouldStopIsFalseWhenNotWonAndNotExited() {
        Map<Position, Entity> entities = TestFixtures.entities();
        TestFixtures.put(entities, 0, 0, TestFixtures.player(0));
        TestFixtures.put(entities, 1, 0, TestFixtures.empty());
        GameState state = TestFixtures.state(2, 1, -1, entities, TestFixtures.pos(1, 0));
        TerminalSokobanGame game = gameWith(state);

        assertFalse(game.shouldStop());
    }

    @Test
    void shouldStopIsTrueAfterExitProcessed() {
        Map<Position, Entity> entities = TestFixtures.entities();
        TestFixtures.put(entities, 0, 0, TestFixtures.player(0));
        TestFixtures.put(entities, 1, 0, TestFixtures.empty());
        GameState state = TestFixtures.state(2, 1, -1, entities, TestFixtures.pos(1, 0));
        TerminalSokobanGame game = gameWith(state);

        game.processAction(Pa22Factory.eINSTANCE.createExit());

        assertTrue(game.isIsExitSpecified());
        assertTrue(game.shouldStop());
    }

    @Test
    void shouldStopIsTrueWhenEveryDestinationHasBox() {
        Map<Position, Entity> entities = TestFixtures.entities();
        TestFixtures.put(entities, 1, 0, TestFixtures.box(0));
        GameState state = TestFixtures.state(2, 1, -1, entities, TestFixtures.pos(1, 0));
        TerminalSokobanGame game = gameWith(state);

        assertTrue(game.shouldStop());
    }

    @Test
    void processExitSetsExitSpecifiedAndReturnsSuccessWithoutChangingState() {
        Map<Position, Entity> entities = TestFixtures.entities();
        Player player = TestFixtures.player(0);
        TestFixtures.put(entities, 0, 0, player);
        SpyGameState state = new SpyGameState();
        TestFixtures.init(state, 1, 1, -1, entities);
        TerminalSokobanGame game = gameWith(state);
        Exit exit = Pa22Factory.eINSTANCE.createExit();

        ActionResult result = game.processAction(exit);

        assertInstanceOf(Success.class, result);
        assertSame(exit, result.getAction());
        assertTrue(game.isIsExitSpecified());
        assertEquals(0, state.moveCalls);
        assertEquals(0, state.checkpointCalls);
        assertEquals(0, state.undoCalls);
        assertSame(player, state.getEntity(TestFixtures.pos(0, 0)));
    }

    @Test
    void processInvalidInputReturnsFailedWithReasonAndLeavesStateUnchanged() {
        Map<Position, Entity> entities = TestFixtures.entities();
        TestFixtures.put(entities, 0, 0, TestFixtures.player(0));
        SpyGameState state = new SpyGameState();
        TestFixtures.init(state, 1, 1, -1, entities);
        TerminalSokobanGame game = gameWith(state);
        InvalidInput invalid = Pa22Factory.eINSTANCE.createInvalidInput();
        invalid.setInitiator(-1);
        invalid.setMessage("bad input");

        ActionResult result = game.processAction(invalid);

        assertInstanceOf(Failed.class, result);
        assertSame(invalid, result.getAction());
        Failed failed = (Failed) result;
        assertNotNull(failed.getReason());
        assertFalse(failed.getReason().isEmpty());
        assertFalse(game.isIsExitSpecified());
        assertEquals(0, state.moveCalls);
        assertEquals(0, state.checkpointCalls);
        assertEquals(0, state.undoCalls);
    }

    @Test
    void processPlainStepMovesOnceWithoutCheckpoint() {
        Map<Position, Entity> entities = TestFixtures.entities();
        Player player = TestFixtures.player(0);
        TestFixtures.put(entities, 0, 0, player);
        TestFixtures.put(entities, 1, 0, TestFixtures.empty());
        TestFixtures.put(entities, 2, 0, TestFixtures.empty());
        SpyGameState state = new SpyGameState();
        TestFixtures.init(state, 3, 1, -1, entities);
        TerminalSokobanGame game = gameWith(state);
        Right right = Pa22Factory.eINSTANCE.createRight();
        right.setInitiator(0);

        ActionResult result = game.processAction(right);

        assertInstanceOf(Success.class, result);
        assertSame(right, result.getAction());
        assertEquals(1, state.moveCalls);
        assertEquals(0, state.checkpointCalls);
        assertSame(player, state.getEntity(TestFixtures.pos(1, 0)));
        assertTrue(state.getEntity(TestFixtures.pos(0, 0)) instanceof Empty);
        assertTrue(state.getHistory().isEmpty());
    }

    @Test
    void processPushMovesBoxAndPlayerThenCheckpointsOnce() {
        Map<Position, Entity> entities = TestFixtures.entities();
        Player player = TestFixtures.player(0);
        Box box = TestFixtures.box(0);
        TestFixtures.put(entities, 0, 0, player);
        TestFixtures.put(entities, 1, 0, box);
        TestFixtures.put(entities, 2, 0, TestFixtures.empty());
        TestFixtures.put(entities, 3, 0, TestFixtures.empty());
        SpyGameState state = new SpyGameState();
        TestFixtures.init(state, 4, 1, -1, entities);
        TerminalSokobanGame game = gameWith(state);
        Right right = Pa22Factory.eINSTANCE.createRight();
        right.setInitiator(0);

        ActionResult result = game.processAction(right);

        assertInstanceOf(Success.class, result);
        assertSame(right, result.getAction());
        assertEquals(2, state.moveCalls);
        assertEquals(1, state.checkpointCalls);
        assertSame(box, state.getEntity(TestFixtures.pos(2, 0)));
        assertSame(player, state.getEntity(TestFixtures.pos(1, 0)));
        assertTrue(state.getEntity(TestFixtures.pos(0, 0)) instanceof Empty);
        assertEquals(1, state.getHistory().size());
    }

    @Test
    void processMoveBlockedByWallFailsWithoutMovesOrCheckpoint() {
        Map<Position, Entity> entities = TestFixtures.entities();
        Player player = TestFixtures.player(0);
        TestFixtures.put(entities, 0, 0, player);
        TestFixtures.put(entities, 1, 0, TestFixtures.wall());
        SpyGameState state = new SpyGameState();
        TestFixtures.init(state, 2, 1, -1, entities);
        TerminalSokobanGame game = gameWith(state);
        Right right = Pa22Factory.eINSTANCE.createRight();
        right.setInitiator(0);

        ActionResult result = game.processAction(right);

        assertInstanceOf(Failed.class, result);
        assertSame(right, result.getAction());
        assertFalse(((Failed) result).getReason().isEmpty());
        assertEquals(0, state.moveCalls);
        assertEquals(0, state.checkpointCalls);
        assertSame(player, state.getEntity(TestFixtures.pos(0, 0)));
    }

    @Test
    void processMoveIntoOutOfBoundsFails() {
        Map<Position, Entity> entities = TestFixtures.entities();
        Player player = TestFixtures.player(0);
        TestFixtures.put(entities, 0, 0, player);
        SpyGameState state = new SpyGameState();
        TestFixtures.init(state, 1, 1, -1, entities);
        TerminalSokobanGame game = gameWith(state);
        Right right = Pa22Factory.eINSTANCE.createRight();
        right.setInitiator(0);

        ActionResult result = game.processAction(right);

        assertInstanceOf(Failed.class, result);
        assertEquals(0, state.moveCalls);
        assertEquals(0, state.checkpointCalls);
        assertSame(player, state.getEntity(TestFixtures.pos(0, 0)));
    }

    @Test
    void processPushOfOtherPlayersBoxFails() {
        Map<Position, Entity> entities = TestFixtures.entities();
        Player player = TestFixtures.player(0);
        Box box = TestFixtures.box(1);
        TestFixtures.put(entities, 0, 0, player);
        TestFixtures.put(entities, 1, 0, box);
        TestFixtures.put(entities, 2, 0, TestFixtures.empty());
        SpyGameState state = new SpyGameState();
        TestFixtures.init(state, 3, 1, -1, entities);
        TerminalSokobanGame game = gameWith(state);
        Right right = Pa22Factory.eINSTANCE.createRight();
        right.setInitiator(0);

        ActionResult result = game.processAction(right);

        assertInstanceOf(Failed.class, result);
        assertEquals(0, state.moveCalls);
        assertEquals(0, state.checkpointCalls);
        assertSame(player, state.getEntity(TestFixtures.pos(0, 0)));
        assertSame(box, state.getEntity(TestFixtures.pos(1, 0)));
    }

    @Test
    void processPushIntoNonEmptyCellFails() {
        Map<Position, Entity> entities = TestFixtures.entities();
        Player player = TestFixtures.player(0);
        Box box = TestFixtures.box(0);
        TestFixtures.put(entities, 0, 0, player);
        TestFixtures.put(entities, 1, 0, box);
        TestFixtures.put(entities, 2, 0, TestFixtures.wall());
        SpyGameState state = new SpyGameState();
        TestFixtures.init(state, 3, 1, -1, entities);
        TerminalSokobanGame game = gameWith(state);
        Right right = Pa22Factory.eINSTANCE.createRight();
        right.setInitiator(0);

        ActionResult result = game.processAction(right);

        assertInstanceOf(Failed.class, result);
        assertEquals(0, state.moveCalls);
        assertEquals(0, state.checkpointCalls);
        assertSame(player, state.getEntity(TestFixtures.pos(0, 0)));
        assertSame(box, state.getEntity(TestFixtures.pos(1, 0)));
    }

    @Test
    void processMoveWithMissingPlayerFails() {
        Map<Position, Entity> entities = TestFixtures.entities();
        TestFixtures.put(entities, 0, 0, TestFixtures.player(0));
        TestFixtures.put(entities, 1, 0, TestFixtures.empty());
        SpyGameState state = new SpyGameState();
        TestFixtures.init(state, 2, 1, -1, entities);
        TerminalSokobanGame game = gameWith(state);
        Right right = Pa22Factory.eINSTANCE.createRight();
        right.setInitiator(3);

        ActionResult result = game.processAction(right);

        assertInstanceOf(Failed.class, result);
        assertEquals(0, state.moveCalls);
        assertEquals(0, state.checkpointCalls);
    }

    @Test
    void processUndoFailsWhenUndoQuotaIsZero() {
        Map<Position, Entity> entities = TestFixtures.entities();
        TestFixtures.put(entities, 0, 0, TestFixtures.player(0));
        SpyGameState state = new SpyGameState();
        TestFixtures.init(state, 1, 1, 0, entities);
        TerminalSokobanGame game = gameWith(state);
        Undo undo = Pa22Factory.eINSTANCE.createUndo();
        undo.setInitiator(0);

        ActionResult result = game.processAction(undo);

        assertInstanceOf(Failed.class, result);
        assertSame(undo, result.getAction());
        assertFalse(((Failed) result).getReason().isEmpty());
        assertEquals(0, state.undoCalls);
        assertFalse(game.isIsExitSpecified());
    }

    @Test
    void processUndoDelegatesToGameStateAndReturnsSuccess() {
        Map<Position, Entity> entities = TestFixtures.entities();
        Player player = TestFixtures.player(0);
        TestFixtures.put(entities, 0, 0, player);
        TestFixtures.put(entities, 1, 0, TestFixtures.empty());
        SpyGameState state = new SpyGameState();
        TestFixtures.init(state, 2, 1, 2, entities);
        state.move(TestFixtures.pos(0, 0), TestFixtures.pos(1, 0));
        TerminalSokobanGame game = gameWith(state);
        Undo undo = Pa22Factory.eINSTANCE.createUndo();
        undo.setInitiator(1);

        ActionResult result = game.processAction(undo);

        assertInstanceOf(Success.class, result);
        assertSame(undo, result.getAction());
        assertEquals(1, state.undoCalls);
        assertSame(player, state.getEntity(TestFixtures.pos(0, 0)));
        assertEquals(2, state.getUndoQuota());
    }

    @Test
    void processUndoWithoutCheckpointStillReturnsSuccess() {
        Map<Position, Entity> entities = TestFixtures.entities();
        TestFixtures.put(entities, 0, 0, TestFixtures.player(0));
        SpyGameState state = new SpyGameState();
        TestFixtures.init(state, 1, 1, -1, entities);
        TerminalSokobanGame game = gameWith(state);
        Undo undo = Pa22Factory.eINSTANCE.createUndo();
        undo.setInitiator(0);

        ActionResult result = game.processAction(undo);

        assertInstanceOf(Success.class, result);
        assertEquals(1, state.undoCalls);
        assertEquals(-1, state.getUndoQuota());
        assertNotNull(state.getEntity(TestFixtures.pos(0, 0)));
    }
}
