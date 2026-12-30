package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class TerminalRenderingEngineTest {

    private static final String MAP_TEXT = "1\n######\n#.Aa.#\n#....#\n#@...#\n######";

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static GameState buildState() {
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        GameMap map = helper.parseGameMap(MAP_TEXT);
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(map.getMap());
        return state;
    }

    private static String render(GameState state) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream stream = new PrintStream(out, true, StandardCharsets.UTF_8);
        TerminalRenderingEngine renderer = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        renderer.setOutputStream(stream);
        renderer.render(state);
        stream.flush();
        return out.toString(StandardCharsets.UTF_8);
    }

    @Test
    void test_14_terminal_rendering_engine_01() {
        GameState state = buildState();
        state.move(pos(3, 1), pos(1, 3));
        String output = render(state);
        String[] lines = output.split("\n", -1);
        assertEquals(6, lines.length);
        assertEquals("#.A..#", lines[1]);
        assertEquals("#a...#", lines[3]);
    }

    @Test
    void test_14_terminal_rendering_02() {
        GameState state = buildState();
        int entityCount = state.getEntities().size();
        String output = render(state);
        assertEquals("######\n#.Aa.#\n#....#\n#@...#\n######\n", output);
        String[] lines = output.split("\n", -1);
        assertEquals(6, lines.length);
        for (int i = 0; i < 5; i++) {
            assertEquals(6, lines[i].length());
        }
        assertEquals(entityCount, state.getEntities().size());
        assertEquals(1, state.getDestinations().size());
    }

    @Test
    void test_14_terminal_rendering_engine_03() {
        GameState state = buildState();
        state.getEntities().remove(pos(1, 1));
        String output = render(state);
        String[] lines = output.split("\n", -1);
        assertEquals(6, lines.length);
        assertEquals("# Aa.#", lines[1]);
        for (int i = 0; i < 5; i++) {
            assertEquals(6, lines[i].length());
        }
    }
}
