package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

public class TuiLoopWinAndUndoTest {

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
    public void runStopsWhenBoxPushWinsAndPrintsWinMessageWithFinalBoard() {
        String mapText = "0\n######\n#A...#\n#.a@.#\n######";
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalSokobanGame game = prepare(mapText, "s\nd\nexit\n", out);

        game.run();

        String output = new String(out.toByteArray(), StandardCharsets.UTF_8).replace("\r\n", "\n");

        assertTrue(game.getState().isWin());
        assertTrue(game.shouldStop());
        assertFalse(game.isIsExitSpecified());
        assertTrue(output.contains(StringResources.WIN_MESSAGE));
        assertTrue(output.contains("#.Aa.#"));
        assertTrue(output.contains("######\n#A...#\n#.a@.#\n######"));
        assertEquals(0, game.getState().getUndoQuota());
        assertEquals(1, game.getState().getHistory().size());
    }

    @Test
    public void runUndoPrintsQuotaStatusRestoresBoardThenExitStops() {
        String mapText = "2\n#######\n#A....#\n#.a..@#\n#######";
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalSokobanGame game = prepare(mapText, "s\nd\nr\nexit\n", out);

        game.run();

        String output = new String(out.toByteArray(), StandardCharsets.UTF_8).replace("\r\n", "\n");

        assertTrue(game.isIsExitSpecified());
        assertTrue(game.shouldStop());
        assertEquals(1, game.getState().getUndoQuota());
        assertTrue(game.getState().getHistory().isEmpty());
        assertEquals(1, game.getState().getPlayerPositionById(0).getX());
        assertEquals(2, game.getState().getPlayerPositionById(0).getY());
        assertTrue(game.getState().getEntity(position(2, 2)) instanceof Box);

        assertTrue(output.contains("Undo Quota: 1"));
        assertTrue(output.contains(StringResources.GAME_EXIT_MESSAGE));
        assertTrue(output.contains("#Aa..@#"));
    }

    private static Position position(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }
}
