package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Stack;

import org.junit.jupiter.api.Test;

class ActionValidationTest
{
  private static final String MAP_QUOTA_1 = "1\n#########\n#A.a..@.#\n#########\n";
  private static final String MAP_QUOTA_0 = "0\n#########\n#A.a..@.#\n#########\n";

  private static Position pos(final int x, final int y)
  {
    final Position p = Pa22Factory.eINSTANCE.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  private static GameState stateFrom(final String mapText)
  {
    final GameMap map = Pa22Factory.eINSTANCE.createPA22Helper().parseGameMap(mapText);
    final GameState state = Pa22Factory.eINSTANCE.createGameState();
    state.setUndoQuota(map.getUndoLimit());
    state.setBoardWidth(map.getMaxWidth());
    state.setBoardHeight(map.getMaxHeight());
    state.getDestinations().addAll(map.getDestinations());
    state.setEntities(new HashMap<Position, Entity>(map.getMap()));
    state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
    state.setHistory(new Stack<GameStateTransition>());
    return state;
  }

  private static TerminalSokobanGame gameFor(final GameState state)
  {
    final TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
    game.setState(state);
    return game;
  }

  private static boolean transitionEmpty(final GameStateTransition transition)
  {
    return transition == null || transition.getMoves() == null || transition.getMoves().isEmpty();
  }

  @Test
  void invalidInputFailsAndLeavesGameUnchanged()
  {
    final GameState state = stateFrom(MAP_QUOTA_1);
    final TerminalSokobanGame game = gameFor(state);
    final InvalidInput invalid = Pa22Factory.eINSTANCE.createInvalidInput();
    invalid.setInitiator(-1);
    invalid.setMessage(StringResources.INVALID_INPUT_MESSAGE);

    final ActionResult result = game.processAction(invalid);
    assertTrue(result instanceof Failed);
    assertSame(invalid, result.getAction());
    assertNotNull(((Failed) result).getReason());
    assertFalse(((Failed) result).getReason().isBlank());

    assertFalse(game.isIsExitSpecified());
    assertFalse(game.shouldStop());
    assertEquals(1, state.getUndoQuota());
    assertTrue(state.getEntity(pos(1, 1)) instanceof Player);
    assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
    assertTrue(state.getHistory().isEmpty());
    assertTrue(transitionEmpty(state.getCurrentTransition()));
  }

  @Test
  void exitActionSetsExitFlagAndStops()
  {
    final GameState state = stateFrom(MAP_QUOTA_1);
    final TerminalSokobanGame game = gameFor(state);
    final Exit exit = Pa22Factory.eINSTANCE.createExit();
    exit.setInitiator(-1);

    final ActionResult result = game.processAction(exit);
    assertTrue(result instanceof Success);
    assertSame(exit, result.getAction());
    assertTrue(game.isIsExitSpecified());
    assertTrue(game.shouldStop());
    assertEquals(1, state.getUndoQuota());
    assertTrue(state.getEntity(pos(1, 1)) instanceof Player);
    assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
    assertTrue(state.getHistory().isEmpty());
    assertTrue(transitionEmpty(state.getCurrentTransition()));
  }

  @Test
  void undoWithZeroQuotaFailsAndKeepsPendingMove()
  {
    final GameState state = stateFrom(MAP_QUOTA_0);
    final TerminalSokobanGame game = gameFor(state);

    final Action right = Pa22Factory.eINSTANCE.createRight();
    right.setInitiator(0);
    assertTrue(game.processAction(right) instanceof Success);
    assertTrue(state.getEntity(pos(2, 1)) instanceof Player);
    assertEquals(0, state.getUndoQuota());

    final Undo undo = Pa22Factory.eINSTANCE.createUndo();
    undo.setInitiator(0);
    final ActionResult result = game.processAction(undo);
    assertTrue(result instanceof Failed);
    assertSame(undo, result.getAction());
    assertNotNull(((Failed) result).getReason());
    assertFalse(((Failed) result).getReason().isBlank());

    assertEquals(0, state.getUndoQuota());
    assertTrue(state.getEntity(pos(2, 1)) instanceof Player);
    assertTrue(state.getEntity(pos(1, 1)) instanceof Empty);
    assertFalse(transitionEmpty(state.getCurrentTransition()));
  }

  @Test
  void moveForMissingPlayerFailsWithoutChangingState()
  {
    final GameState state = stateFrom(MAP_QUOTA_1);
    final TerminalSokobanGame game = gameFor(state);

    final Action right = Pa22Factory.eINSTANCE.createRight();
    right.setInitiator(5);
    final ActionResult result = game.processAction(right);
    assertTrue(result instanceof Failed);
    assertSame(right, result.getAction());
    assertNotNull(((Failed) result).getReason());
    assertFalse(((Failed) result).getReason().isBlank());

    assertTrue(state.getEntity(pos(1, 1)) instanceof Player);
    assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
    assertTrue(state.getHistory().isEmpty());
    assertTrue(transitionEmpty(state.getCurrentTransition()));
    assertEquals(1, state.getUndoQuota());
    assertFalse(game.isIsExitSpecified());
    assertFalse(game.shouldStop());
  }

  @Test
  void moveIntoWallFailsWithoutChangingState()
  {
    final GameState state = stateFrom(MAP_QUOTA_1);
    final TerminalSokobanGame game = gameFor(state);

    final Action up = Pa22Factory.eINSTANCE.createUp();
    up.setInitiator(0);
    final ActionResult result = game.processAction(up);
    assertTrue(result instanceof Failed);
    assertSame(up, result.getAction());
    assertNotNull(((Failed) result).getReason());
    assertFalse(((Failed) result).getReason().isBlank());

    assertTrue(state.getEntity(pos(1, 1)) instanceof Player);
    assertTrue(state.getHistory().isEmpty());
    assertTrue(transitionEmpty(state.getCurrentTransition()));
    assertEquals(1, state.getUndoQuota());
    assertFalse(game.shouldStop());
  }
}
