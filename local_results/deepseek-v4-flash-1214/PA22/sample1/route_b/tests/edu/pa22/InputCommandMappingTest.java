package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

public class InputCommandMappingTest {

    private static TerminalInputEngine inputWith(String script) {
        TerminalInputEngine engine = Pa22Factory.eINSTANCE.createTerminalInputEngine();
        ByteArrayInputStream in = new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8));
        engine.setTerminalScanner(new Scanner(in, "UTF-8"));
        return engine;
    }

    @Test
    public void fetchActionMapsPlayerZeroAndOneCommandsCaseInsensitively() {
        TerminalInputEngine engine = inputWith(
                "w\nA\ns\nD\nr\nk\nH\nj\nL\nu\n");

        Action a;

        a = engine.fetchAction();
        assertTrue(a instanceof Up);
        assertEquals(0, a.getInitiator());

        a = engine.fetchAction();
        assertTrue(a instanceof Left);
        assertEquals(0, a.getInitiator());

        a = engine.fetchAction();
        assertTrue(a instanceof Down);
        assertEquals(0, a.getInitiator());

        a = engine.fetchAction();
        assertTrue(a instanceof Right);
        assertEquals(0, a.getInitiator());

        a = engine.fetchAction();
        assertTrue(a instanceof Undo);
        assertEquals(0, a.getInitiator());

        a = engine.fetchAction();
        assertTrue(a instanceof Up);
        assertEquals(1, a.getInitiator());

        a = engine.fetchAction();
        assertTrue(a instanceof Left);
        assertEquals(1, a.getInitiator());

        a = engine.fetchAction();
        assertTrue(a instanceof Down);
        assertEquals(1, a.getInitiator());

        a = engine.fetchAction();
        assertTrue(a instanceof Right);
        assertEquals(1, a.getInitiator());

        a = engine.fetchAction();
        assertTrue(a instanceof Undo);
        assertEquals(1, a.getInitiator());
    }

    @Test
    public void fetchActionHandlesExitInvalidAndUnavailableInput() {
        TerminalInputEngine engine = inputWith("Exit\nunknown-command\n");

        Action exit = engine.fetchAction();
        assertTrue(exit instanceof Exit);
        assertEquals(-1, exit.getInitiator());

        Action invalid = engine.fetchAction();
        assertTrue(invalid instanceof InvalidInput);
        assertEquals(-1, invalid.getInitiator());

        Action unavailable = engine.fetchAction();
        assertTrue(unavailable instanceof InvalidInput);
        assertEquals(-1, unavailable.getInitiator());
    }
}
