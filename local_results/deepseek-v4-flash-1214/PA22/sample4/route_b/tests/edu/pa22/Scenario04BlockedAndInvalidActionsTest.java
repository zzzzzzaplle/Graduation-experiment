package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;

import org.junit.jupiter.api.Test;

class Scenario04BlockedAndInvalidActionsTest {

    private void assertFailedWithReason(ActionResult result) {
        Failed failed = assertInstanceOf(Failed.class, result);
        assertNotNull(failed.getReason());
        assertFalse(failed.getReason().isEmpty());
    }

    private void assertStateUntouched(GameState state) {
        assertEquals(TestGameSupport.pos(1, 1), state.getPlayerPositionById(0));
        assertEquals(TestGameSupport.pos(2, 1), state.getPlayerPositionById(1));
        assertInstanceOf(Box.class, state.getEntity(TestGameSupport.pos(3, 1)));
        assertEquals(0, ((Box) state.getEntity(TestGameSupport.pos(3, 1))).getPlayerId());
        assertInstanceOf(Box.class, state.getEntity(TestGameSupport.pos(5, 1)));
        assertEquals(1, ((Box) state.getEntity(TestGameSupport.pos(5, 1))).getPlayerId());
        assertEquals(0, state.getHistory().size());
        assertTrue(TestGameSupport.transitionEmpty(state));
        assertEquals(3, state.getUndoQuota());
    }

    @Test
    void blockedMovesInvalidInputAndUnknownPlayersFailWithoutStateChanges() {
        GameState state = TestGameSupport.stateFromMapText("3\n########\n#ABa@b@#\n########\n");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalSokobanGame game = TestGameSupport.game(state, "", TestGameSupport.printStream(out));

        Right right = Pa22Factory.eINSTANCE.createRight();
        right.setInitiator(0);
        assertFailedWithReason(game.processAction(right));
        assertStateUntouched(state);

        Right rightByB = Pa22Factory.eINSTANCE.createRight();
        rightByB.setInitiator(1);
        assertFailedWithReason(game.processAction(rightByB));
        assertStateUntouched(state);
        assertFalse(state.isWin());

        Up up = Pa22Factory.eINSTANCE.createUp();
        up.setInitiator(0);
        assertFailedWithReason(game.processAction(up));
        assertStateUntouched(state);

        Right rightMissingPlayer = Pa22Factory.eINSTANCE.createRight();
        rightMissingPlayer.setInitiator(7);
        assertFailedWithReason(game.processAction(rightMissingPlayer));
        assertStateUntouched(state);

        InvalidInput invalid = Pa22Factory.eINSTANCE.createInvalidInput();
        invalid.setInitiator(-1);
        assertFailedWithReason(game.processAction(invalid));
        assertStateUntouched(state);

        Undo undo = Pa22Factory.eINSTANCE.createUndo();
        undo.setInitiator(0);
        assertInstanceOf(Success.class, game.processAction(undo));
        assertStateUntouched(state);
        assertFalse(game.shouldStop());

        Exit exit = Pa22Factory.eINSTANCE.createExit();
        exit.setInitiator(-1);
        assertInstanceOf(Success.class, game.processAction(exit));
        assertTrue(game.isIsExitSpecified());
        assertTrue(game.shouldStop());
        assertStateUntouched(state);
        assertFalse(state.isWin());
    }
}
