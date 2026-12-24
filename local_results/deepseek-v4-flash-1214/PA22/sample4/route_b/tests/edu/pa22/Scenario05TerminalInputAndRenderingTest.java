package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

class Scenario05TerminalInputAndRenderingTest {

    @Test
    void fetchActionTranslatesCaseInsensitiveCommandsAndInitiators() {
        String script = "W\nA\nS\nD\nR\nK\nh\nJ\nl\nU\nexit\nfoo\n";
        TerminalInputEngine input = Pa22Factory.eINSTANCE.createTerminalInputEngine();
        input.setTerminalScanner(new Scanner(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8))));

        Action a1 = input.fetchAction();
        assertInstanceOf(Up.class, a1);
        assertEquals(0, a1.getInitiator());

        Action a2 = input.fetchAction();
        assertInstanceOf(Left.class, a2);
        assertEquals(0, a2.getInitiator());

        Action a3 = input.fetchAction();
        assertInstanceOf(Down.class, a3);
        assertEquals(0, a3.getInitiator());

        Action a4 = input.fetchAction();
        assertInstanceOf(Right.class, a4);
        assertEquals(0, a4.getInitiator());

        Action a5 = input.fetchAction();
        assertInstanceOf(Undo.class, a5);
        assertEquals(0, a5.getInitiator());

        Action a6 = input.fetchAction();
        assertInstanceOf(Up.class, a6);
        assertEquals(1, a6.getInitiator());

        Action a7 = input.fetchAction();
        assertInstanceOf(Left.class, a7);
        assertEquals(1, a7.getInitiator());

        Action a8 = input.fetchAction();
        assertInstanceOf(Down.class, a8);
        assertEquals(1, a8.getInitiator());

        Action a9 = input.fetchAction();
        assertInstanceOf(Right.class, a9);
        assertEquals(1, a9.getInitiator());

        Action a10 = input.fetchAction();
        assertInstanceOf(Undo.class, a10);
        assertEquals(1, a10.getInitiator());

        Action a11 = input.fetchAction();
        assertInstanceOf(Exit.class, a11);

        Action a12 = input.fetchAction();
        assertInstanceOf(InvalidInput.class, a12);
        assertEquals(-1, a12.getInitiator());
    }

    @Test
    void renderWritesFixedSizeGridWithSymbolsDestinationsAndNullSpaces() {
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setBoardWidth(4);
        state.setBoardHeight(2);
        state.getDestinations().add(TestGameSupport.pos(1, 0));
        state.getDestinations().add(TestGameSupport.pos(2, 1));

        HashMap<Position, Entity> entities = new HashMap<>();
        Player player = Pa22Factory.eINSTANCE.createPlayer();
        player.setId(0);
        entities.put(TestGameSupport.pos(0, 0), player);
        entities.put(TestGameSupport.pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());
        Box boxB = Pa22Factory.eINSTANCE.createBox();
        boxB.setPlayerId(1);
        entities.put(TestGameSupport.pos(3, 0), boxB);
        entities.put(TestGameSupport.pos(0, 1), Pa22Factory.eINSTANCE.createWall());
        entities.put(TestGameSupport.pos(1, 1), Pa22Factory.eINSTANCE.createEmpty());
        Box boxA = Pa22Factory.eINSTANCE.createBox();
        boxA.setPlayerId(0);
        entities.put(TestGameSupport.pos(2, 1), boxA);
        state.setEntities(entities);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalRenderingEngine renderer = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        renderer.setOutputStream(TestGameSupport.printStream(out));
        renderer.render(state);

        String text = out.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
        String[] lines = text.split("\n");
        assertEquals(2, lines.length);
        assertEquals("A@ b", lines[0]);
        assertEquals("#.a ", lines[1]);

        assertEquals(2, state.getDestinations().size());
        assertEquals(7, state.getEntities().size());
        assertInstanceOf(Box.class, state.getEntity(TestGameSupport.pos(2, 1)));
    }

    @Test
    void renderParsedMapProducesExactBoardLines() {
        GameState state = TestGameSupport.stateFromMapText("3\n#####\n#A@a#\n#####\n");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalRenderingEngine renderer = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        renderer.setOutputStream(TestGameSupport.printStream(out));
        renderer.render(state);

        String[] lines = out.toString(StandardCharsets.UTF_8).replace("\r\n", "\n").split("\n");
        assertEquals(3, lines.length);
        assertEquals("#####", lines[0]);
        assertEquals("#A@a#", lines[1]);
        assertEquals("#####", lines[2]);
    }
}
