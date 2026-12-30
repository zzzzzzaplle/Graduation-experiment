package edu.pa22;

import java.io.ByteArrayInputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Stack;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;

final class TestFixtures {

  private TestFixtures() {
  }

  static Position pos(int x, int y) {
    Position position = Pa22Factory.eINSTANCE.createPosition();
    position.setX(x);
    position.setY(y);
    return position;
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

  static Wall wall() {
    return Pa22Factory.eINSTANCE.createWall();
  }

  static Empty empty() {
    return Pa22Factory.eINSTANCE.createEmpty();
  }

  static Map<Position, Entity> newMap() {
    return new HashMap<>();
  }

  static void put(Map<Position, Entity> map, int x, int y, Entity entity) {
    map.put(pos(x, y), entity);
  }

  static GameState state(int width, int height, int quota, Map<Position, Entity> entities,
      Position... destinations) {
    GameState state = Pa22Factory.eINSTANCE.createGameState();
    state.setBoardWidth(width);
    state.setBoardHeight(height);
    state.setUndoQuota(quota);
    state.setEntities(entities == null ? new HashMap<>() : entities);
    if (destinations != null) {
      for (Position destination : destinations) {
        state.getDestinations().add(destination);
      }
    }
    state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
    state.setHistory(new Stack<>());
    return state;
  }

  static GameState parsedState(String mapText) {
    PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
    GameMap gameMap = helper.parseGameMap(mapText);
    GameState state = Pa22Factory.eINSTANCE.createGameState();
    state.setUndoQuota(gameMap.getUndoLimit());
    state.setBoardWidth(gameMap.getMaxWidth());
    state.setBoardHeight(gameMap.getMaxHeight());
    state.getDestinations().addAll(gameMap.getDestinations());
    state.setEntities(gameMap.getMap());
    state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
    state.setHistory(new Stack<>());
    return state;
  }

  static TerminalSokobanGame game(GameState state) {
    TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
    game.setState(state);
    return game;
  }

  static Move right(int initiator) {
    Right action = Pa22Factory.eINSTANCE.createRight();
    action.setInitiator(initiator);
    return action;
  }

  static Move left(int initiator) {
    Left action = Pa22Factory.eINSTANCE.createLeft();
    action.setInitiator(initiator);
    return action;
  }

  static Move up(int initiator) {
    Up action = Pa22Factory.eINSTANCE.createUp();
    action.setInitiator(initiator);
    return action;
  }

  static Move down(int initiator) {
    Down action = Pa22Factory.eINSTANCE.createDown();
    action.setInitiator(initiator);
    return action;
  }

  static Undo undo(int initiator) {
    Undo action = Pa22Factory.eINSTANCE.createUndo();
    action.setInitiator(initiator);
    return action;
  }

  static Exit exit() {
    return Pa22Factory.eINSTANCE.createExit();
  }

  static InvalidInput invalid(String message) {
    InvalidInput action = Pa22Factory.eINSTANCE.createInvalidInput();
    action.setInitiator(-1);
    action.setMessage(message);
    return action;
  }

  static TerminalInputEngine inputEngine(String script) {
    TerminalInputEngine engine = Pa22Factory.eINSTANCE.createTerminalInputEngine();
    engine.setTerminalScanner(new Scanner(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8))));
    return engine;
  }

  static TerminalRenderingEngine renderingEngine(PrintStream printStream) {
    TerminalRenderingEngine engine = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
    engine.setOutputStream(printStream);
    return engine;
  }

  static EList<Position> noPositions() {
    return new BasicEList<>();
  }

  static Map<Position, Position> moves(GameState state) {
    GameStateTransition transition = state.getCurrentTransition();
    if (transition == null || transition.getMoves() == null) {
      return Collections.emptyMap();
    }
    return transition.getMoves();
  }

  static boolean hasNoMoves(GameState state) {
    return moves(state).isEmpty();
  }

  static GameState winningState(int quota) {
    Map<Position, Entity> entities = newMap();
    put(entities, 1, 1, player(0));
    put(entities, 2, 1, box(0));
    return state(4, 3, quota, entities, pos(2, 1));
  }
}
