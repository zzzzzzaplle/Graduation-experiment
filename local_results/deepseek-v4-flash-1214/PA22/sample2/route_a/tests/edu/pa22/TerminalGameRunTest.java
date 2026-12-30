package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.Stack;

import org.junit.jupiter.api.Test;

class TerminalGameRunTest {

    private static final String MAP_TEXT = "1\n######\n#.Aa.#\n#....#\n#@...#\n######";
    private static final String BOARD_TEXT = "######\n#.Aa.#\n#....#\n#@...#\n######\n";
    private static final String WIN_MAP_TEXT = "1\n######\n#.Aa@#\n#....#\n######";
    private static final String WIN_BOARD_INITIAL = "######\n#.Aa@#\n#....#\n######\n";

    private static GameState buildState(String mapText) {
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        GameMap map = helper.parseGameMap(mapText);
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
    void test_15_terminal_game_run_01() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream stream = new PrintStream(out, true, StandardCharsets.UTF_8);
        TerminalInputEngine inputEngine = Pa22Factory.eINSTANCE.createTerminalInputEngine();
        TerminalRenderingEngine renderer = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        renderer.setOutputStream(stream);
        TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
        game.setInputEngine(inputEngine);
        game.setRenderingEngine(renderer);

        GameState state = buildState(MAP_TEXT);
        game.setState(state);
        int entityCount = state.getEntities().size();
        inputEngine.setTerminalScanner(new Scanner("zzz\nexit"));

        game.run();
        stream.flush();
        String output = out.toString(StandardCharsets.UTF_8);

        assertTrue(output.contains(StringResources.INVALID_INPUT_MESSAGE));
        assertTrue(output.contains(StringResources.GAME_EXIT_MESSAGE));
        assertTrue(occurrences(output, BOARD_TEXT) >= 3);
        assertTrue(game.isIsExitSpecified());
        assertTrue(game.shouldStop());
        assertEquals(entityCount, state.getEntities().size());
    }

    @Test
    void test_15_terminal_game_run_02() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream stream = new PrintStream(out, true, StandardCharsets.UTF_8);
        TerminalInputEngine inputEngine = Pa22Factory.eINSTANCE.createTerminalInputEngine();
        TerminalRenderingEngine renderer = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        renderer.setOutputStream(stream);
        TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
        game.setInputEngine(inputEngine);
        game.setRenderingEngine(renderer);

        GameState state = buildState(MAP_TEXT);
        game.setState(state);
        int entityCount = state.getEntities().size();
        inputEngine.setTerminalScanner(new Scanner("exit"));

        game.run();
        stream.flush();
        String output = out.toString(StandardCharsets.UTF_8);

        assertTrue(output.contains(BOARD_TEXT));
        assertTrue(output.contains(StringResources.GAME_EXIT_MESSAGE));
        assertTrue(occurrences(output, BOARD_TEXT) >= 2);
        assertTrue(game.isIsExitSpecified());
        assertTrue(game.shouldStop());
        assertEquals(entityCount, state.getEntities().size());
    }

    @Test
    void test_15_terminal_game_run_03() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream stream = new PrintStream(out, true, StandardCharsets.UTF_8);
        TerminalInputEngine inputEngine = Pa22Factory.eINSTANCE.createTerminalInputEngine();
        TerminalRenderingEngine renderer = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        renderer.setOutputStream(stream);
        TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
        game.setInputEngine(inputEngine);
        game.setRenderingEngine(renderer);

        GameState winState = buildState(WIN_MAP_TEXT);
        game.setState(winState);
        inputEngine.setTerminalScanner(new Scanner("d\nexit\n"));

        game.run();
        stream.flush();
        String output = out.toString(StandardCharsets.UTF_8);

        assertTrue(output.contains(StringResources.WIN_MESSAGE));
        assertTrue(output.contains(WIN_BOARD_INITIAL));
        assertTrue(output.contains("#..Aa#"));
        assertTrue(winState.isWin());
        assertTrue(game.shouldStop());
    }
}
