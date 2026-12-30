package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

class TerminalInputEngineTest {

    private static TerminalInputEngine engineFor(String input) {
        TerminalInputEngine engine = Pa22Factory.eINSTANCE.createTerminalInputEngine();
        engine.setTerminalScanner(new Scanner(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8))));
        return engine;
    }

    private static Action fetch(String input) {
        return engineFor(input).fetchAction();
    }

    @Test
    void playerZeroCommandsMapToExpectedActions() {
        String[] commands = {"w", "a", "s", "d", "r"};
        Class<?>[] expected = {Up.class, Left.class, Down.class, Right.class, Undo.class};
        for (int i = 0; i < commands.length; i++) {
            Action action = fetch(commands[i]);
            assertTrue(expected[i].isInstance(action), "Command " + commands[i] + " produced " + action);
            assertEquals(0, action.getInitiator());
        }
    }

    @Test
    void playerOneCommandsMapToExpectedActions() {
        String[] commands = {"k", "h", "j", "l", "u"};
        Class<?>[] expected = {Up.class, Left.class, Down.class, Right.class, Undo.class};
        for (int i = 0; i < commands.length; i++) {
            Action action = fetch(commands[i]);
            assertTrue(expected[i].isInstance(action), "Command " + commands[i] + " produced " + action);
            assertEquals(1, action.getInitiator());
        }
    }

    @Test
    void commandMatchingIsCaseInsensitive() {
        String[] commands = {"W", "A", "S", "D", "R", "K", "H", "J", "L", "U"};
        Class<?>[] expected = {Up.class, Left.class, Down.class, Right.class, Undo.class,
                Up.class, Left.class, Down.class, Right.class, Undo.class};
        int[] initiators = {0, 0, 0, 0, 0, 1, 1, 1, 1, 1};
        for (int i = 0; i < commands.length; i++) {
            Action action = fetch(commands[i]);
            assertTrue(expected[i].isInstance(action), "Command " + commands[i] + " produced " + action);
            assertEquals(initiators[i], action.getInitiator());
        }
    }

    @Test
    void exitCommandIsCaseInsensitive() {
        for (String input : new String[]{"exit", "EXIT", "Exit"}) {
            Action action = fetch(input);
            assertTrue(action instanceof Exit);
            assertEquals(-1, action.getInitiator());
        }
    }

    @Test
    void invalidCommandsProduceInvalidInputWithMessage() {
        String[] inputs = {"x", "q", " w", "w ", "", "ww", "exit now", "1"};
        for (String input : inputs) {
            String line = input.isEmpty() ? "\n" : input;
            Action action = fetch(line);
            assertTrue(action instanceof InvalidInput, "Input '" + input + "' produced " + action);
            assertEquals(-1, action.getInitiator());
            assertNotNull(((InvalidInput) action).getMessage());
            assertFalse(((InvalidInput) action).getMessage().isEmpty());
        }
    }

    @Test
    void fetchActionConsumesExactlyOneLine() {
        TerminalInputEngine engine = engineFor("w\nexit\n");
        Action first = engine.fetchAction();
        assertTrue(first instanceof Up);
        Scanner scanner = engine.getTerminalScanner();
        assertTrue(scanner.hasNextLine());
        assertEquals("exit", scanner.nextLine());
    }
}
