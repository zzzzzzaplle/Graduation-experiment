package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Stack;

import org.junit.jupiter.api.Test;

public class TerminalGameLoopWinTest {

    private final Pa22Factory factory = Pa22Factory.eINSTANCE;

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private GameState stateFromText(String mapText) {
        GameMap map = factory.createPA22Helper().parseGameMap(mapText);
        GameState state = factory.createGameState();
        state.setUndoQuota(map.getUndoLimit());
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(new HashMap<>(map.getMap()));
        state.setCurrentTransition(factory.createGameStateTransition());
        state.setHistory(new Stack<>());
        return state;
    }

    private TerminalSokobanGame gameWithScriptedIO(GameState state, String scriptedInput,
            ByteArrayOutputStream output) {
        TerminalInputEngine inputEngine = factory.createTerminalInputEngine();
        inputEngine.setTerminalScanner(new Scanner(
                new ByteArrayInputStream(scriptedInput.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8.name()));

        TerminalRenderingEngine renderingEngine = factory.createTerminalRenderingEngine();
        renderingEngine.setOutputStream(new PrintStream(output, true, StandardCharsets.UTF_8));

        TerminalSokobanGame game = factory.createTerminalSokobanGame();
        game.setState(state);
        game.setInputEngine(inputEngine);
        game.setRenderingEngine(renderingEngine);
        return game;
    }

    @Test
    public void runStopsOnVictoryAndPrintsWinMessageWithFinalBoard() {
        GameState state = stateFromText(String.join("\n",
                "2",
                "#####",
                "#Aa@#",
                "#####"));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TerminalSokobanGame game = gameWithScriptedIO(state, "d\n", output);

        game.run();

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("#Aa@#"));
        assertTrue(text.contains("#.Aa#"));
        assertTrue(text.contains(StringResources.WIN_MESSAGE));
        assertTrue(state.isWin());
        assertTrue(game.shouldStop());
        assertEquals(pos(2, 1), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
    }

    @Test
    public void runHandlesPushUndoQuotaMessageThenExit() {
        GameState state = stateFromText(String.join("\n",
                "2",
                "#######",
                "#Aa..@#",
                "#######"));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TerminalSokobanGame game = gameWithScriptedIO(state, "d\nr\nexit\n", output);

        game.run();

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains(String.format(StringResources.UNDO_QUOTA_TEMPLATE, 1)));
        assertTrue(text.contains(StringResources.GAME_EXIT_MESSAGE));
        assertFalse(state.isWin());
        assertEquals(1, state.getUndoQuota());
        assertTrue(state.getHistory().isEmpty());
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(2, 1)) instanceof Box);
        assertTrue(state.getEntity(pos(3, 1)) instanceof Empty);
        assertTrue(game.isIsExitSpecified());
        assertTrue(game.shouldStop());
    }
}
