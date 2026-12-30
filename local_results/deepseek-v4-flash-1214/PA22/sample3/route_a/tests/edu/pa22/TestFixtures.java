package edu.pa22;

import java.io.ByteArrayInputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Stack;

final class TestFixtures {

  private TestFixtures() {
  }

  static Position pos(int x, int y) {
    Position p = Pa22Factory.eINSTANCE.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  static Player player(int id) {
    Player p = Pa22Factory.eINSTANCE.createPlayer();
    p.setId(id);
    return p;
  }

  static Box box(int owner) {
    Box b = Pa22Factory.eINSTANCE.createBox();
    b.setPlayerId(owner);
    return b;
  }

  static Empty empty() {
    return Pa22Factory.eINSTANCE.createEmpty();
  }

  static Wall wall() {
    return Pa22Factory.eINSTANCE.createWall();
  }

  static GameState state(int width, int height, int undoQuota) {
    GameState s = Pa22Factory.eINSTANCE.createGameState();
    s.setBoardWidth(width);
    s.setBoardHeight(height);
    s.setUndoQuota(undoQuota);
    s.setEntities(new HashMap<Position, Entity>());
    s.setHistory(new Stack<GameStateTransition>());
    s.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
    return s;
  }

  static void put(GameState state, Position p, Entity e) {
    state.getEntities().put(p, e);
  }

  static TerminalInputEngine inputEngine(String script) {
    TerminalInputEngine engine = Pa22Factory.eINSTANCE.createTerminalInputEngine();
    engine.setTerminalScanner(new Scanner(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8))));
    return engine;
  }

  static TerminalSokobanGame game(GameState state, String script, PrintStream out) {
    TerminalInputEngine in = inputEngine(script);
    TerminalRenderingEngine rendering = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
    rendering.setOutputStream(out);
    TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
    game.setState(state);
    game.setInputEngine(in);
    game.setRenderingEngine(rendering);
    return game;
  }

  static Map<Position, Entity> snapshot(GameState state) {
    return new HashMap<Position, Entity>(state.getEntities());
  }

  static boolean noMoves(GameState state) {
    return state.getCurrentTransition() == null
        || state.getCurrentTransition().getMoves() == null
        || state.getCurrentTransition().getMoves().isEmpty();
  }
}
