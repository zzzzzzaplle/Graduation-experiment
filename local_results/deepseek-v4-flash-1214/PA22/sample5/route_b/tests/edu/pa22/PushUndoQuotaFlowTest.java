package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Stack;

import org.junit.jupiter.api.Test;

public class PushUndoQuotaFlowTest
{
  private static final String PUSH_MAP =
      "10\n#######\n#..@..#\n#.aA..#\n#######";

  private static Position pos(int x, int y)
  {
    Position p = Pa22Factory.eINSTANCE.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  private static GameState stateFrom(GameMap map)
  {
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

  private static boolean isEmptyTransition(GameStateTransition transition)
  {
    return transition == null || transition.getMoves() == null || transition.getMoves().isEmpty();
  }

  private static TerminalSokobanGame gameWith(String mapText)
  {
    GameMap map = Pa22Factory.eINSTANCE.createPA22Helper().parseGameMap(mapText);
    TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
    game.setState(stateFrom(map));
    return game;
  }

  @Test
  public void pushCreatesCheckpointAndUndoRevertsPlainMoveThenCheckpoint()
  {
    TerminalSokobanGame game = gameWith(PUSH_MAP);
    GameState state = game.getState();

    assertEquals(pos(3, 2), state.getPlayerPositionById(0));
    assertTrue(state.getEntity(pos(2, 2)) instanceof Box);
    assertEquals(10, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
    assertTrue(isEmptyTransition(state.getCurrentTransition()));

    Left left = Pa22Factory.eINSTANCE.createLeft();
    left.setInitiator(0);
    ActionResult pushResult = game.processAction(left);
    assertTrue(pushResult instanceof Success);
    assertSame(left, pushResult.getAction());

    assertEquals(pos(2, 2), state.getPlayerPositionById(0));
    assertTrue(state.getEntity(pos(1, 2)) instanceof Box);
    assertTrue(state.getEntity(pos(3, 2)) instanceof Empty);
    assertEquals(1, state.getHistory().size());
    assertTrue(isEmptyTransition(state.getCurrentTransition()));
    assertEquals(10, state.getUndoQuota());
    assertEquals(2, state.getHistory().peek().getMoves().size());
    assertEquals(pos(1, 2), state.getHistory().peek().getMoves().get(pos(2, 2)));
    assertEquals(pos(2, 2), state.getHistory().peek().getMoves().get(pos(3, 2)));

    Up up = Pa22Factory.eINSTANCE.createUp();
    up.setInitiator(0);
    ActionResult moveResult = game.processAction(up);
    assertTrue(moveResult instanceof Success);
    assertSame(up, moveResult.getAction());
    assertEquals(pos(2, 1), state.getPlayerPositionById(0));
    assertEquals(1, state.getHistory().size());
    assertFalse(isEmptyTransition(state.getCurrentTransition()));
    assertEquals(1, state.getCurrentTransition().getMoves().size());
    assertEquals(10, state.getUndoQuota());

    Undo undo = Pa22Factory.eINSTANCE.createUndo();
    undo.setInitiator(0);
    ActionResult undoResult = game.processAction(undo);
    assertTrue(undoResult instanceof Success);
    assertSame(undo, undoResult.getAction());
    assertEquals(pos(3, 2), state.getPlayerPositionById(0));
    assertTrue(state.getEntity(pos(2, 2)) instanceof Box);
    assertTrue(state.getEntity(pos(1, 2)) instanceof Empty);
    assertTrue(state.getHistory().isEmpty());
    assertTrue(isEmptyTransition(state.getCurrentTransition()));
    assertEquals(9, state.getUndoQuota());

    ActionResult secondUndo = game.processAction(undo);
    assertTrue(secondUndo instanceof Success);
    assertEquals(9, state.getUndoQuota());
    assertEquals(pos(3, 2), state.getPlayerPositionById(0));
    assertTrue(state.getEntity(pos(2, 2)) instanceof Box);
  }

  @Test
  public void plainMoveUndoWithEmptyHistoryDoesNotConsumeQuota()
  {
    TerminalSokobanGame game = gameWith(PUSH_MAP);
    GameState state = game.getState();

    Up up = Pa22Factory.eINSTANCE.createUp();
    up.setInitiator(0);
    ActionResult moveResult = game.processAction(up);
    assertTrue(moveResult instanceof Success);

    assertEquals(pos(3, 1), state.getPlayerPositionById(0));
    assertTrue(state.getHistory().isEmpty());
    assertEquals(1, state.getCurrentTransition().getMoves().size());
    assertEquals(10, state.getUndoQuota());

    Undo undo = Pa22Factory.eINSTANCE.createUndo();
    undo.setInitiator(0);
    ActionResult undoResult = game.processAction(undo);
    assertTrue(undoResult instanceof Success);

    assertEquals(pos(3, 2), state.getPlayerPositionById(0));
    assertTrue(state.getHistory().isEmpty());
    assertTrue(isEmptyTransition(state.getCurrentTransition()));
    assertEquals(10, state.getUndoQuota());
  }

  @Test
  public void undoFailsWhenQuotaIsZeroAndKeepsCheckpoint()
  {
    String noUndoMap = "0\n#######\n#..@..#\n#.aA..#\n#######";
    TerminalSokobanGame game = gameWith(noUndoMap);
    GameState state = game.getState();

    Left left = Pa22Factory.eINSTANCE.createLeft();
    left.setInitiator(0);
    ActionResult pushResult = game.processAction(left);
    assertTrue(pushResult instanceof Success);
    assertEquals(pos(2, 2), state.getPlayerPositionById(0));
    assertTrue(state.getEntity(pos(1, 2)) instanceof Box);
    assertEquals(1, state.getHistory().size());
    assertEquals(0, state.getUndoQuota());

    Undo undo = Pa22Factory.eINSTANCE.createUndo();
    undo.setInitiator(0);
    ActionResult undoResult = game.processAction(undo);
    assertTrue(undoResult instanceof Failed);
    assertSame(undo, undoResult.getAction());
    String reason = ((Failed) undoResult).getReason();
    assertNotNull(reason);
    assertFalse(reason.isEmpty());

    assertEquals(pos(2, 2), state.getPlayerPositionById(0));
    assertTrue(state.getEntity(pos(1, 2)) instanceof Box);
    assertEquals(1, state.getHistory().size());
    assertEquals(0, state.getUndoQuota());
    assertFalse(game.isIsExitSpecified());
  }

  @Test
  public void finiteQuotaOneAllowsSingleUndoThenSecondUndoFails()
  {
    String finiteMap = "1\n#######\n#..@..#\n#.aA..#\n#######";
    TerminalSokobanGame game = gameWith(finiteMap);
    GameState state = game.getState();

    Left left = Pa22Factory.eINSTANCE.createLeft();
    left.setInitiator(0);
    assertTrue(game.processAction(left) instanceof Success);
    assertEquals(1, state.getHistory().size());
    assertEquals(1, state.getUndoQuota());

    Undo undo = Pa22Factory.eINSTANCE.createUndo();
    undo.setInitiator(0);
    assertTrue(game.processAction(undo) instanceof Success);
    assertEquals(pos(3, 2), state.getPlayerPositionById(0));
    assertTrue(state.getEntity(pos(2, 2)) instanceof Box);
    assertTrue(state.getHistory().isEmpty());
    assertEquals(0, state.getUndoQuota());

    ActionResult secondUndo = game.processAction(undo);
    assertTrue(secondUndo instanceof Failed);
    assertNotNull(((Failed) secondUndo).getReason());
    assertEquals(0, state.getUndoQuota());
    assertEquals(pos(3, 2), state.getPlayerPositionById(0));
  }
}
