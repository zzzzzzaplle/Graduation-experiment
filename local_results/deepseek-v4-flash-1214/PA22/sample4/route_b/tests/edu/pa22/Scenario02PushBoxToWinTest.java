package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;

import org.junit.jupiter.api.Test;

class Scenario02PushBoxToWinTest {

    @Test
    void pushingOwnBoxOnDestinationCreatesCheckpointAndWins() {
        GameState state = TestGameSupport.stateFromMapText("2\n#####\n#Aa@#\n#####\n");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalSokobanGame game = TestGameSupport.game(state, "", TestGameSupport.printStream(out));

        assertEquals(TestGameSupport.pos(1, 1), state.getPlayerPositionById(0));
        assertInstanceOf(Box.class, state.getEntity(TestGameSupport.pos(2, 1)));
        assertEquals(0, ((Box) state.getEntity(TestGameSupport.pos(2, 1))).getPlayerId());
        assertInstanceOf(Empty.class, state.getEntity(TestGameSupport.pos(3, 1)));
        assertFalse(state.isWin());
        assertFalse(game.shouldStop());

        Right right = Pa22Factory.eINSTANCE.createRight();
        right.setInitiator(0);
        ActionResult result = game.processAction(right);
        assertInstanceOf(Success.class, result);

        assertInstanceOf(Box.class, state.getEntity(TestGameSupport.pos(3, 1)));
        assertInstanceOf(Player.class, state.getEntity(TestGameSupport.pos(2, 1)));
        assertEquals(0, ((Player) state.getEntity(TestGameSupport.pos(2, 1))).getId());
        assertInstanceOf(Empty.class, state.getEntity(TestGameSupport.pos(1, 1)));
        assertEquals(TestGameSupport.pos(2, 1), state.getPlayerPositionById(0));

        assertNotNull(state.getHistory());
        assertEquals(1, state.getHistory().size());
        assertTrue(TestGameSupport.transitionEmpty(state));
        assertEquals(2, state.getUndoQuota());
        assertTrue(state.isWin());
        assertTrue(game.shouldStop());
    }
}
