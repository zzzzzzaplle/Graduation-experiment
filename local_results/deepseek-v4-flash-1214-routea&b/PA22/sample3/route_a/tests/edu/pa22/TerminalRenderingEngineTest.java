package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.Test;

class TerminalRenderingEngineTest {

    private static GameState buildState() {
        Map<Position, Entity> entities = TestFixtures.entities();
        TestFixtures.put(entities, 0, 0, TestFixtures.wall());
        TestFixtures.put(entities, 1, 0, TestFixtures.empty());
        TestFixtures.put(entities, 2, 0, TestFixtures.empty());
        TestFixtures.put(entities, 3, 0, TestFixtures.player(0));

        TestFixtures.put(entities, 0, 1, TestFixtures.box(0));
        TestFixtures.put(entities, 1, 1, TestFixtures.box(1));
        TestFixtures.put(entities, 2, 1, TestFixtures.empty());
        TestFixtures.put(entities, 3, 1, TestFixtures.player(1));

        TestFixtures.put(entities, 0, 2, TestFixtures.empty());
        TestFixtures.put(entities, 1, 2, TestFixtures.empty());
        TestFixtures.put(entities, 3, 2, TestFixtures.wall());

        return TestFixtures.state(4, 3, -1, entities,
                TestFixtures.pos(2, 0),
                TestFixtures.pos(1, 1),
                TestFixtures.pos(1, 2));
    }

    private static String renderToString(GameState state, TerminalRenderingEngine engine) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        engine.setOutputStream(new PrintStream(out, true, StandardCharsets.UTF_8));
        engine.render(state);
        return out.toString(StandardCharsets.UTF_8);
    }

    private static String nl() {
        return System.lineSeparator();
    }

    @Test
    void renderWritesExactBoardSymbolsAndDimensions() {
        TerminalRenderingEngine engine = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        GameState state = buildState();

        String output = renderToString(state, engine);

        String expected = "#.@A" + nl()
                + "ab.B" + nl()
                + ".@ #" + nl();
        assertEquals(expected, output);
    }

    @Test
    void renderPreservesExistingStreamContent() {
        TerminalRenderingEngine engine = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        GameState state = buildState();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream stream = new PrintStream(out, true, StandardCharsets.UTF_8);
        stream.print("EXISTING");
        engine.setOutputStream(stream);

        engine.render(state);

        assertEquals("EXISTING#.@A" + nl() + "ab.B" + nl() + ".@ #" + nl(),
                out.toString(StandardCharsets.UTF_8));
    }
}
