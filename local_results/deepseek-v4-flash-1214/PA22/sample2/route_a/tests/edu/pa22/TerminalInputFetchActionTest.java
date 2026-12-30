package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Scanner;

import org.junit.jupiter.api.Test;

class TerminalInputFetchActionTest {

    private static Scanner scannerWith(String script) {
        return new Scanner(script);
    }

    private static Action fetch(String script, Scanner[] scannerOut) {
        TerminalInputEngine inputEngine = Pa22Factory.eINSTANCE.createTerminalInputEngine();
        Scanner scanner = scannerWith(script);
        scannerOut[0] = scanner;
        inputEngine.setTerminalScanner(scanner);
        return inputEngine.fetchAction();
    }

    @Test
    void test_01_terminal_input_fetch_action_01() {
        Scanner[] holder = new Scanner[1];
        Action action = fetch("H", holder);
        assertInstanceOf(Left.class, action);
        assertEquals(1, action.getInitiator());
    }

    @Test
    void test_01_terminal_input_fetch_action_02() {
        Scanner[] holder = new Scanner[1];
        Action action = fetch("s", holder);
        assertInstanceOf(Down.class, action);
        assertEquals(0, action.getInitiator());
    }

    @Test
    void test_01_terminal_input_fetch_action_03() {
        Scanner[] holder = new Scanner[1];
        Action action = fetch("r", holder);
        assertInstanceOf(Undo.class, action);
        assertEquals(0, action.getInitiator());
    }

    @Test
    void test_01_terminal_input_fetch_action_04() {
        Scanner[] holder = new Scanner[1];
        Action action = fetch("w", holder);
        assertInstanceOf(Up.class, action);
        assertEquals(0, action.getInitiator());
        assertFalse(holder[0].hasNext());
    }

    @Test
    void test_01_terminal_input_fetch_action_05() {
        Scanner[] holder = new Scanner[1];
        Action action = fetch("a", holder);
        assertInstanceOf(Left.class, action);
        assertEquals(0, action.getInitiator());
    }

    @Test
    void test_01_terminal_input_fetch_action_06() {
        Scanner[] holder = new Scanner[1];
        Action action = fetch("U", holder);
        assertInstanceOf(Undo.class, action);
        assertEquals(1, action.getInitiator());
    }

    @Test
    void test_01_terminal_input_fetch_action_07() {
        Scanner[] holder = new Scanner[1];
        Action action = fetch("ExIt", holder);
        assertInstanceOf(Exit.class, action);
        assertEquals(-1, action.getInitiator());
    }

    @Test
    void test_01_terminal_input_fetch_action_08() {
        Scanner[] holder = new Scanner[1];
        Action action = fetch("L", holder);
        assertInstanceOf(Right.class, action);
        assertEquals(1, action.getInitiator());
    }

    @Test
    void test_01_terminal_input_fetch_action_09() {
        Scanner[] holder = new Scanner[1];
        Action action = fetch("xyz", holder);
        assertInstanceOf(InvalidInput.class, action);
        assertEquals(-1, action.getInitiator());
        assertEquals(StringResources.INVALID_INPUT_MESSAGE, ((InvalidInput) action).getMessage());
    }

    @Test
    void test_01_terminal_input_fetch_action_10() {
        Scanner[] holder = new Scanner[1];
        Action action = fetch("J", holder);
        assertInstanceOf(Down.class, action);
        assertEquals(1, action.getInitiator());
    }

    @Test
    void test_01_terminal_input_fetch_action_11() {
        Scanner[] holder = new Scanner[1];
        Action action = fetch("d", holder);
        assertInstanceOf(Right.class, action);
        assertEquals(0, action.getInitiator());
    }

    @Test
    void test_01_terminal_input_fetch_action_12() {
        Scanner[] holder = new Scanner[1];
        Action action = fetch("K", holder);
        assertInstanceOf(Up.class, action);
        assertEquals(1, action.getInitiator());
    }
}
