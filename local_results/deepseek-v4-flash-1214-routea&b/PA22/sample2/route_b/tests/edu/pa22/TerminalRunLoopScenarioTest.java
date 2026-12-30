package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Stack;

import org.junit.jupiter.api.Test;

/**
 * Scenario 05: TerminalSokobanGame.run loop with scripted input and captured output.
 */
public class TerminalRunLoopScenarioTest {

    private static final String WIN_MAP = String.join("\n",
            "-1",
            "#####",
            "#Aa@#",
            "#####");

    private static final String MULTI_CELL_MAP = String.join("\n",
            "-1",
            "#######",
            "#A.a.@#",
            "#######");

    private final Pa22Factory factory = Pa22Factory.eINSTANCE;

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static GameState stateFromMap(GameMap map) {
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setUndoQuota(map.getUndoLimit());
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(new HashMap<>(map.getMap()));
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
        state.setHistory(new Stack<>());
        return state;
    }

    private static TerminalSokobanGame createGame(GameState state, String input, ByteArrayOutputStream out) {
        TerminalInputEngine inputEngine = Pa22Factory.eINSTANCE.createTerminalInputEngine();
        inputEngine.setTerminalScanner(new Scanner(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8))));

        TerminalRenderingEngine renderingEngine = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        renderingEngine.setOutputStream(new PrintStream(out, true, StandardCharsets.UTF_8));

        TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
        game.setState(state);
        game.setInputEngine(inputEngine);
        game.setRenderingEngine(renderingEngine);
        return game;
    }

    @Test
    public void runLoopWinsOnPushAndPrintsWinFeedback() {
        PA22Helper helper = factory.createPA22Helper();
        GameState state = stateFromMap(helper.parseGameMap(WIN_MAP));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalSokobanGame game = createGame(state, "D\n", out);

        game.run();

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(state.isWin());
        assertTrue(game.shouldStop());
        assertTrue(output.contains("#Aa@#"), "initial board should be rendered");
        assertTrue(output.contains(StringResources.WIN_MESSAGE));
        assertFalse(output.contains(StringResources.GAME_EXIT_MESSAGE));
        assertEquals(pos(2, 1), state.getPlayerPositionById(0));
        assertInstanceOf(Box.class, state.getEntity(pos(3, 1)));
    }

    @Test
    public void runLoopExitsOnExitCommand() {
        PA22Helper helper = factory.createPA22Helper();
        GameState state = stateFromMap(helper.parseGameMap(WIN_MAP));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalSokobanGame game = createGame(state, "exit\n", out);

        game.run();

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(game.isIsExitSpecified());
        assertTrue(game.shouldStop());
        assertFalse(state.isWin());
        assertTrue(output.contains("#Aa@#"), "initial board should be rendered");
        assertTrue(output.contains(StringResources.GAME_EXIT_MESSAGE));
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertInstanceOf(Box.class, state.getEntity(pos(2, 1)));
    }

    @Test
    public void runLoopContinuesAfterInvalidAndFailedActionsThenExits() {
        PA22Helper helper = factory.createPA22Helper();
        GameState state = stateFromMap(helper.parseGameMap(MULTI_CELL_MAP));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalSokobanGame game = createGame(state, "z\nS\nexit\n", out);

        game.run();

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(game.isIsExitSpecified());
        assertTrue(game.shouldStop());
        assertTrue(output.contains("#A.a.@#"), "initial board should be rendered");
        assertTrue(output.contains(StringResources.INVALID_INPUT_MESSAGE));
        assertTrue(output.contains(StringResources.GAME_EXIT_MESSAGE));
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertInstanceOf(Box.class, state.getEntity(pos(3, 1)));
        assertTrue(state.getHistory().isEmpty());
    }
}
