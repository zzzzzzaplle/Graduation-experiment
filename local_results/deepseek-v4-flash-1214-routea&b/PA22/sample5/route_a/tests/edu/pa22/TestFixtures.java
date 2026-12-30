package edu.pa22;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

final class TestFixtures {
  static final Pa22Factory F = Pa22Factory.eINSTANCE;
  static final PA22Helper HELPER = F.createPA22Helper();

  private TestFixtures() {
  }

  static Position pos(int x, int y) {
    Position p = F.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  static GameState newState(int width, int height, int undoQuota) {
    GameState state = F.createGameState();
    state.setBoardWidth(width);
    state.setBoardHeight(height);
    state.setUndoQuota(undoQuota);
    state.setEntities(new HashMap<>());
    state.setCurrentTransition(F.createGameStateTransition());
    state.setHistory(new Stack<>());
    return state;
  }

  static GameState stateFromMap(String mapText) {
    GameMap gameMap = HELPER.parseGameMap(mapText);
    GameState state = F.createGameState();
    state.setUndoQuota(gameMap.getUndoLimit());
    state.setBoardWidth(gameMap.getMaxWidth());
    state.setBoardHeight(gameMap.getMaxHeight());
    state.getDestinations().addAll(gameMap.getDestinations());
    state.setEntities(gameMap.getMap());
    state.setCurrentTransition(F.createGameStateTransition());
    state.setHistory(new Stack<>());
    return state;
  }

  static Entity at(GameState state, int x, int y) {
    return state.getEntities().get(pos(x, y));
  }

  static Player player(int id) {
    Player p = F.createPlayer();
    p.setId(id);
    return p;
  }

  static Box box(int ownerId) {
    Box b = F.createBox();
    b.setPlayerId(ownerId);
    return b;
  }

  static boolean movesEmpty(GameStateTransition transition) {
    if (transition == null) {
      return true;
    }
    Map<Position, Position> moves = transition.getMoves();
    return moves == null || moves.isEmpty();
  }

  static boolean transitionEmpty(GameState state) {
    return movesEmpty(state.getCurrentTransition());
  }

  static Map<Position, Position> movesSnapshot(GameState state) {
    GameStateTransition transition = state.getCurrentTransition();
    if (transition == null || transition.getMoves() == null) {
      return null;
    }
    return new HashMap<>(transition.getMoves());
  }

  static TerminalSokobanGame gameFor(GameState state) {
    TerminalSokobanGame game = F.createTerminalSokobanGame();
    game.setState(state);
    return game;
  }

  static Right rightMove(int initiator) {
    Right move = F.createRight();
    move.setInitiator(initiator);
    return move;
  }

  static Left leftMove(int initiator) {
    Left move = F.createLeft();
    move.setInitiator(initiator);
    return move;
  }

  static Up upMove(int initiator) {
    Up move = F.createUp();
    move.setInitiator(initiator);
    return move;
  }

  static Undo undoAction(int initiator) {
    Undo undo = F.createUndo();
    undo.setInitiator(initiator);
    return undo;
  }

  static Exit exitAction() {
    Exit exit = F.createExit();
    exit.setInitiator(-1);
    return exit;
  }
}
