package edu.pa22;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Stack;

final class TestGameSupport {

    private TestGameSupport() {
    }

    static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    static GameState stateFromMapText(String mapText) {
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        GameMap map = helper.parseGameMap(mapText);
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

    static TerminalInputEngine inputEngine(String script) {
        TerminalInputEngine input = Pa22Factory.eINSTANCE.createTerminalInputEngine();
        input.setTerminalScanner(new Scanner(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8))));
        return input;
    }

    static TerminalSokobanGame game(GameState state, String script, PrintStream out) {
        TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
        game.setState(state);
        game.setInputEngine(inputEngine(script));
        TerminalRenderingEngine rendering = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        rendering.setOutputStream(out);
        game.setRenderingEngine(rendering);
        return game;
    }

    static PrintStream printStream(ByteArrayOutputStream out) {
        return new PrintStream(out, true, StandardCharsets.UTF_8);
    }

    static boolean transitionEmpty(GameState state) {
        return state.getCurrentTransition() == null
                || state.getCurrentTransition().getMoves() == null
                || state.getCurrentTransition().getMoves().isEmpty();
    }
}
