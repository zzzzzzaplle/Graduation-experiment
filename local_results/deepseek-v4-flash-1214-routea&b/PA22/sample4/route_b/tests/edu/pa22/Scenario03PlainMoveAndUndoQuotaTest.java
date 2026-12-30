package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;

import org.junit.jupiter.api.Test;

class Scenario03PlainMoveAndUndoQuotaTest {

    @Test
    void plainMoveCanBeUndoneWithoutSpendingFiniteQuotaAndPushUndoSpendsQuota() {
        GameState state = TestGameSupport.stateFromMapText("2\n######\n#.Aa@#\n######\n");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalSokobanGame game = TestGameSupport.game(state, "", TestGameSupport.printStream(out));

        Left left = Pa22Factory.eINSTANCE.createLeft();
        left.setInitiator(0);
        assertInstanceOf(Success.class, game.processAction(left));

        assertInstanceOf(Player.class, state.getEntity(TestGameSupport.pos(1, 1)));
        assertInstanceOf(Empty.class, state.getEntity(TestGameSupport.pos(2, 1)));
        assertEquals(0, state.getHistory().size());
        assertFalse(TestGameSupport.transitionEmpty(state));
        assertEquals(2, state.getUndoQuota());

        Undo undo = Pa22Factory.eINSTANCE.createUndo();
        undo.setInitiator(0);
        assertInstanceOf(Success.class, game.processAction(undo));

        assertEquals(TestGameSupport.pos(2, 1), state.getPlayerPositionById(0));
        assertInstanceOf(Empty.class, state.getEntity(TestGameSupport.pos(1, 1)));
        assertEquals(0, state.getHistory().size());
        assertTrue(TestGameSupport.transitionEmpty(state));
        assertEquals(2, state.getUndoQuota());
        assertFalse(state.isWin());

        Right right = Pa22Factory.eINSTANCE.createRight();
        right.setInitiator(0);
        assertInstanceOf(Success.class, game.processAction(right));

        assertTrue(state.isWin());
        assertEquals(1, state.getHistory().size());
        assertEquals(2, state.getUndoQuota());

        assertInstanceOf(Success.class, game.processAction(undo));

        assertFalse(state.isWin());
        assertEquals(TestGameSupport.pos(2, 1), state.getPlayerPositionById(0));
        assertInstanceOf(Box.class, state.getEntity(TestGameSupport.pos(3, 1)));
        assertInstanceOf(Empty.class, state.getEntity(TestGameSupport.pos(4, 1)));
        assertTrue(state.getHistory().isEmpty());
        assertTrue(TestGameSupport.transitionEmpty(state));
        assertEquals(1, state.getUndoQuota());

        assertInstanceOf(Success.class, game.processAction(undo));
        assertFalse(state.isWin());
        assertEquals(TestGameSupport.pos(2, 1), state.getPlayerPositionById(0));
        assertEquals(1, state.getUndoQuota());
    }
}
