package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.Stack;

import org.junit.jupiter.api.Test;

class MultiTurnTerminalLoopTest {

    private static final String MAP_TEXT = "1\n######\n#.Aa.#\n#....#\n#@...#\n######";
    private static final String BOARD_TEXT = "######\n#.Aa.#\n#....#\n#@...#\n######\n";
    private static final String MOVED_BOARD_TEXT = "######\n#A.a.#\n#....#\n#@...#\n######\n";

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
        state.setUndoQuota(map.getUndoLimit());
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(map.getMap());
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
        state.setHistory(new Stack<GameStateTransition>());
        return state;
    }

    private static int occurrences(String text, String needle) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(needle, index)) >= 0) {
            count++;
            index += needle.length();
        }
        return count;
    }

    @Test
    void test_16_multi_turn_terminal_loop_01() {
        GameState state = buildState();
        TerminalInputEngine inputEngine = Pa22Factory.eINSTANCE.createTerminalInputEngine();
        TerminalRenderingEngine renderer = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream stream = new PrintStream(out, true, StandardCharsets.UTF_8);
        renderer.setOutputStream(stream);
        inputEngine.setTerminalScanner(new Scanner("a\nr\nd\nexit"));
        TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
        game.setState(state);
        game.setInputEngine(inputEngine);
        game.setRenderingEngine(renderer);
        renderer.render(state);
        stream.flush();
        int before = occurrences(out.toString(StandardCharsets.UTF_8), "######\n") / 2;

        Action action = inputEngine.fetchAction();
        assertNotNull(action);
        ActionResult result = game.processAction(action);
        assertNotNull(result);
        assertSame(action, result.getAction());
        if (result instanceof Failed) {
            assertNotNull(((Failed) result).getReason());
        }
        renderer.render(state);
        stream.flush();

        String rendered = out.toString(StandardCharsets.UTF_8);
        int after = occurrences(rendered, "######\n") / 2;
        assertEquals(before + 1, after);
        assertTrue(rendered.contains(MOVED_BOARD_TEXT));
    }

    @Test
    void test_16_multi_turn_terminal_loop_02() {
        GameState state = buildState();
        TerminalInputEngine inputEngine = Pa22Factory.eINSTANCE.createTerminalInputEngine();
        TerminalRenderingEngine renderer = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream stream = new PrintStream(out, true, StandardCharsets.UTF_8);
        renderer.setOutputStream(stream);
        inputEngine.setTerminalScanner(new Scanner("a\nr\nd\nexit"));
        TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
        game.setState(state);
        game.setInputEngine(inputEngine);
        game.setRenderingEngine(renderer);
        renderer.render(state);
        stream.flush();

        assertTrue(out.toString(StandardCharsets.UTF_8).contains(BOARD_TEXT));
        assertNotNull(pos(2, 1));
    }
}
