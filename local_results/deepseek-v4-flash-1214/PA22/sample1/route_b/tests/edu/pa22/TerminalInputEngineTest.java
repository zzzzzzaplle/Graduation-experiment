package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

public class TerminalInputEngineTest {

    private final Pa22Factory factory = Pa22Factory.eINSTANCE;

    private TerminalInputEngine engineFor(String input) {
        TerminalInputEngine engine = factory.createTerminalInputEngine();
        Scanner scanner = new Scanner(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8.name());
        engine.setTerminalScanner(scanner);
        return engine;
    }

    @Test
    public void mapsTwoPlayerCommandsCaseInsensitively() {
        String input = String.join("\n",
                "w",
                "A",
                "s",
                "D",
                "R",
                "k",
                "h",
                "j",
                "l",
                "u",
                "ExIt",
                "xyz") + "\n";
        TerminalInputEngine engine = engineFor(input);

        Action up0 = engine.fetchAction();
        assertTrue(up0 instanceof Up);
        assertEquals(0, up0.getInitiator());

        Action left0 = engine.fetchAction();
        assertTrue(left0 instanceof Left);
        assertEquals(0, left0.getInitiator());

        Action down0 = engine.fetchAction();
        assertTrue(down0 instanceof Down);
        assertEquals(0, down0.getInitiator());

        Action right0 = engine.fetchAction();
        assertTrue(right0 instanceof Right);
        assertEquals(0, right0.getInitiator());

        Action undo0 = engine.fetchAction();
        assertTrue(undo0 instanceof Undo);
        assertEquals(0, undo0.getInitiator());

        Action up1 = engine.fetchAction();
        assertTrue(up1 instanceof Up);
        assertEquals(1, up1.getInitiator());

        Action left1 = engine.fetchAction();
        assertTrue(left1 instanceof Left);
        assertEquals(1, left1.getInitiator());

        Action down1 = engine.fetchAction();
        assertTrue(down1 instanceof Down);
        assertEquals(1, down1.getInitiator());

        Action right1 = engine.fetchAction();
        assertTrue(right1 instanceof Right);
        assertEquals(1, right1.getInitiator());

        Action undo1 = engine.fetchAction();
        assertTrue(undo1 instanceof Undo);
        assertEquals(1, undo1.getInitiator());

        Action exit = engine.fetchAction();
        assertTrue(exit instanceof Exit);
        assertEquals(-1, exit.getInitiator());

        Action invalid = engine.fetchAction();
        assertTrue(invalid instanceof InvalidInput);
        assertEquals(-1, invalid.getInitiator());
        String message = ((InvalidInput) invalid).getMessage();
        assertNotNull(message);
        assertFalse(message.isEmpty());
    }

    @Test
    public void surroundingWhitespaceIsNotIgnored() {
        TerminalInputEngine engine = engineFor(" w \n\tR\n");

        Action spaced = engine.fetchAction();
        assertTrue(spaced instanceof InvalidInput);
        assertEquals(-1, spaced.getInitiator());
        assertNotNull(((InvalidInput) spaced).getMessage());
        assertFalse(((InvalidInput) spaced).getMessage().isEmpty());

        Action tabbed = engine.fetchAction();
        assertTrue(tabbed instanceof InvalidInput);
        assertEquals(-1, tabbed.getInitiator());
        assertFalse(((InvalidInput) tabbed).getMessage().isEmpty());
    }
}
