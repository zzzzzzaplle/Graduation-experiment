package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TerminalInputCommandsTest {

    private void assertFetched(String token, Class<? extends Action> expectedType, int expectedInitiator) {
        TerminalInputEngine engine = Pa22TestSupport.inputEngine(token);
        Action action = engine.fetchAction();
        assertNotNull(action);
        assertTrue(expectedType.isInstance(action),
                "Expected " + expectedType.getSimpleName() + " but got " + action.getClass().getSimpleName());
        assertEquals(expectedInitiator, action.getInitiator());
    }

    // 14_terminal_input_commands-01
    @Test
    void wMapsToUpForPlayerZero() {
        assertFetched("W", Up.class, 0);
    }

    // 14_terminal_input_commands-02
    @Test
    void aMapsToLeftForPlayerZero() {
        assertFetched("a", Left.class, 0);
    }

    // 14_terminal_input_commands-03
    @Test
    void sMapsToDownForPlayerZero() {
        assertFetched("S", Down.class, 0);
    }

    // 14_terminal_input_commands-04
    @Test
    void dMapsToRightForPlayerZero() {
        assertFetched("d", Right.class, 0);
    }

    // 14_terminal_input_commands-05
    @Test
    void rMapsToUndoForPlayerZero() {
        assertFetched("R", Undo.class, 0);
    }

    // 14_terminal_input_commands-06
    @Test
    void kMapsToUpForPlayerOne() {
        assertFetched("K", Up.class, 1);
    }

    // 14_terminal_input_commands-07
    @Test
    void hMapsToLeftForPlayerOne() {
        assertFetched("h", Left.class, 1);
    }

    // 14_terminal_input_commands-08
    @Test
    void jMapsToDownForPlayerOne() {
        assertFetched("J", Down.class, 1);
    }

    // 14_terminal_input_commands-09
    @Test
    void lMapsToRightForPlayerOne() {
        assertFetched("l", Right.class, 1);
    }

    // 14_terminal_input_commands-10
    @Test
    void uMapsToUndoForPlayerOne() {
        assertFetched("U", Undo.class, 1);
    }

    // 14_terminal_input_commands-11
    @Test
    void exitMapsToExitRegardlessOfCase() {
        assertFetched("ExIt", Exit.class, -1);
    }

    // 14_terminal_input_commands-12
    @Test
    void unknownTokenMapsToInvalidInput() {
        assertFetched("xyz", InvalidInput.class, -1);
    }

    // 14_terminal_input_commands-13
    @Test
    void exhaustedScannerMapsToInvalidInput() {
        assertFetched("", InvalidInput.class, -1);
    }
}
