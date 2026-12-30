package edu.pa22;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Stack;

final class Pa22TestSupport {

    private Pa22TestSupport() {
    }

    static Position pos(int x, int y) {
        Position position = Pa22Factory.eINSTANCE.createPosition();
        position.setX(x);
        position.setY(y);
        return position;
    }

    static Empty empty() {
        return Pa22Factory.eINSTANCE.createEmpty();
    }

    static Wall wall() {
        return Pa22Factory.eINSTANCE.createWall();
    }

    static Player player(int id) {
        Player player = Pa22Factory.eINSTANCE.createPlayer();
        player.setId(id);
        return player;
    }

    static Box box(int playerId) {
        Box box = Pa22Factory.eINSTANCE.createBox();
        box.setPlayerId(playerId);
        return box;
    }

    static Map<Position, Entity> entityMap() {
        return new HashMap<>();
    }

    static GameState newState(int width, int height, int undoQuota,
            Map<Position, Entity> entities, Position... destinations) {
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setBoardWidth(width);
        state.setBoardHeight(height);
        state.setUndoQuota(undoQuota);
        state.setEntities(new HashMap<>(entities));
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
        state.setHistory(new Stack<GameStateTransition>());
        for (Position destination : destinations) {
            state.getDestinations().add(pos(destination.getX(), destination.getY()));
        }
        return state;
    }

    static GameStateTransition transition(Position from, Position to) {
        GameStateTransition transition = Pa22Factory.eINSTANCE.createGameStateTransition();
        transition.add(from, to);
        return transition;
    }

    static boolean currentTransitionEmpty(GameState state) {
        GameStateTransition transition = state.getCurrentTransition();
        return transition == null || transition.getMoves() == null || transition.getMoves().isEmpty();
    }

    static int historySize(GameState state) {
        return state.getHistory() == null ? 0 : state.getHistory().size();
    }

    static TerminalInputEngine inputEngine(String script) {
        TerminalInputEngine engine = Pa22Factory.eINSTANCE.createTerminalInputEngine();
        engine.setTerminalScanner(new Scanner(script));
        return engine;
    }

    static TerminalRenderingEngine renderingEngine(ByteArrayOutputStream output) {
        TerminalRenderingEngine engine = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        engine.setOutputStream(new PrintStream(output, true, StandardCharsets.UTF_8));
        return engine;
    }

    static TerminalSokobanGame game(GameState state, InputEngine inputEngine, RenderingEngine renderingEngine) {
        TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
        game.setState(state);
        game.setInputEngine(inputEngine);
        game.setRenderingEngine(renderingEngine);
        return game;
    }
}
