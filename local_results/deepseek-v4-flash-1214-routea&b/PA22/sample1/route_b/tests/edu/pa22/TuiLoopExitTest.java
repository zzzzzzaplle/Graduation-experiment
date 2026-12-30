package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

public class TuiLoopExitTest {

    private static GameState stateFrom(String mapText) {
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        GameMap map = helper.parseGameMap(mapText);
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setUndoQuota(map.getUndoLimit());
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(map.getMap());
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
        state.setHistory(new java.util.Stack<>());
        return state;
    }

    private static TerminalSokobanGame prepare(String mapText, String script, ByteArrayOutputStream out) {
        GameState state = stateFrom(mapText);

        TerminalInputEngine input = Pa22Factory.eINSTANCE.createTerminalInputEngine();
        input.setTerminalScanner(new Scanner(
                new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)), "UTF-8"));

        TerminalRenderingEngine renderer = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        renderer.setOutputStream(new PrintStream(out, true, StandardCharsets.UTF_8));

        TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
        game.setState(state);
        game.setInputEngine(input);
        game.setRenderingEngine(renderer);
        return game;
    }

    @Test
    public void runRendersInitialBoardPrintsInvalidInputMessageRendersAgainAndStopsOnExit() {
        String mapText = "0\n######\n#A...#\n#.a@.#\n######";
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalSokobanGame game = prepare(mapText, "?\nexit\n", out);

        game.run();

        String output = new String(out.toByteArray(), StandardCharsets.UTF_8).replace("\r\n", "\n");

        assertTrue(game.isIsExitSpecified());
        assertTrue(game.shouldStop());
        assertTrue(output.contains("######\n#A...#\n#.a@.#\n######"));

        int boardRowCount = 0;
        int index = 0;
        while ((index = output.indexOf("#A...#", index)) >= 0) {
            boardRowCount++;
            index += "#A...#".length();
        }
        assertTrue(boardRowCount >= 3, "board should be rendered initially, after invalid input and after exit");

        assertTrue(output.contains(StringResources.GAME_EXIT_MESSAGE));

        boolean hasStatusMessage = Arrays.stream(output.split("\n"))
                .anyMatch(line -> !line.isEmpty()
                        && !line.equals("######")
                        && !line.equals("#A...#")
                        && !line.equals("#.a@.#"));
        assertTrue(hasStatusMessage, "an error/status message must be printed for invalid input");
    }
}
