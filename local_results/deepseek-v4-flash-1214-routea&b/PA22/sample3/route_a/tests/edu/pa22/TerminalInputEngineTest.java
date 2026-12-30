package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

class TerminalInputEngineTest {

    private static TerminalInputEngine engineWithInput(String input) {
        TerminalInputEngine engine = Pa22Factory.eINSTANCE.createTerminalInputEngine();
        engine.setTerminalScanner(new Scanner(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8))));
        return engine;
    }

    private static Action fetch(String line) {
        return engineWithInput(line + "\n").fetchAction();
    }

    @Test
    void playerZeroCommandsMapToExpectedActions() {
        Action w = fetch("w");
        assertInstanceOf(Up.class, w);
        assertEquals(0, w.getInitiator());

        Action a = fetch("a");
        assertInstanceOf(Left.class, a);
        assertEquals(0, a.getInitiator());

        Action s = fetch("s");
        assertInstanceOf(Down.class, s);
        assertEquals(0, s.getInitiator());

        Action d = fetch("d");
        assertInstanceOf(Right.class, d);
        assertEquals(0, d.getInitiator());

        Action r = fetch("r");
        assertInstanceOf(Undo.class, r);
        assertEquals(0, r.getInitiator());
    }

    @Test
    void playerOneCommandsMapToExpectedActions() {
        Action k = fetch("k");
        assertInstanceOf(Up.class, k);
        assertEquals(1, k.getInitiator());

        Action h = fetch("h");
        assertInstanceOf(Left.class, h);
        assertEquals(1, h.getInitiator());

        Action j = fetch("j");
        assertInstanceOf(Down.class, j);
        assertEquals(1, j.getInitiator());

        Action l = fetch("l");
        assertInstanceOf(Right.class, l);
        assertEquals(1, l.getInitiator());

        Action u = fetch("u");
        assertInstanceOf(Undo.class, u);
        assertEquals(1, u.getInitiator());
    }

    @Test
    void commandsAreCaseInsensitive() {
        Action upperUp = fetch("W");
        assertInstanceOf(Up.class, upperUp);
        assertEquals(0, upperUp.getInitiator());

        Action upperRight = fetch("L");
        assertInstanceOf(Right.class, upperRight);
        assertEquals(1, upperRight.getInitiator());

        Action mixedUndo = fetch("U");
        assertInstanceOf(Undo.class, mixedUndo);
        assertEquals(1, mixedUndo.getInitiator());
    }

    @Test
    void exitCommandProducesExitWithInitiatorMinusOne() {
        Action exit = fetch("exit");

        assertInstanceOf(Exit.class, exit);
        assertEquals(-1, exit.getInitiator());
    }

    @Test
    void exitCommandIsCaseInsensitive() {
        Action exit = fetch("EXIT");

        assertInstanceOf(Exit.class, exit);
        assertEquals(-1, exit.getInitiator());
    }

    @Test
    void unknownInputProducesInvalidInputWithMessage() {
        Action action = fetch("not-a-command");

        assertInstanceOf(InvalidInput.class, action);
        assertEquals(-1, action.getInitiator());
        assertEquals(StringResources.INVALID_INPUT_MESSAGE,
                ((InvalidInput) action).getMessage());
    }

    @Test
    void fetchActionConsumesExactlyOneLinePerCall() {
        TerminalInputEngine engine = engineWithInput("w\nexit\n");

        Action first = engine.fetchAction();
        Action second = engine.fetchAction();

        assertInstanceOf(Up.class, first);
        assertInstanceOf(Exit.class, second);
    }
}
