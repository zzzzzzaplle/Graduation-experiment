package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Stack;

import org.junit.jupiter.api.Test;

public class TerminalGameLoopExitTest {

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
    public void runRendersUpdatesAndStopsOnExitAfterInvalidInput() {
        GameState state = stateFromText(String.join("\n",
                "2",
                "######",
                "#A.a@#",
                "######"));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TerminalSokobanGame game = gameWithScriptedIO(state, "d\nbogus\nexit\n", output);

        game.run();

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("#A.a@#"));
        assertTrue(text.contains("#.Aa@#"));
        assertTrue(text.contains(StringResources.INVALID_INPUT_MESSAGE));
        assertTrue(text.contains(StringResources.GAME_EXIT_MESSAGE));

        assertEquals(pos(2, 1), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(1, 1)) instanceof Empty);
        assertTrue(state.getEntity(pos(2, 1)) instanceof Player);
        assertTrue(game.isIsExitSpecified());
        assertTrue(game.shouldStop());
    }
}
