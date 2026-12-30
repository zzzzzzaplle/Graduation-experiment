package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Stack;

import org.junit.jupiter.api.Test;

public class MultiPlayerWinUndoTest
{
  private static final String MAP_TEXT =
      "4\n#######\n#@...@#\n#a...b#\n#A...B#\n#######";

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

  @Test
  public void twoPlayersPushThenUndoRevertsLatestCheckpointPerAction()
  {
    GameMap map = Pa22Factory.eINSTANCE.createPA22Helper().parseGameMap(MAP_TEXT);
    GameState state = stateFrom(map);
    TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
    game.setState(state);

    assertFalse(state.isWin());
    assertFalse(game.shouldStop());
    assertEquals(pos(1, 3), state.getPlayerPositionById(0));
    assertEquals(pos(5, 3), state.getPlayerPositionById(1));
    assertTrue(state.getEntity(pos(1, 2)) instanceof Box);
    assertTrue(state.getEntity(pos(5, 2)) instanceof Box);

    Up player0Up = Pa22Factory.eINSTANCE.createUp();
    player0Up.setInitiator(0);
    ActionResult firstPush = game.processAction(player0Up);
    assertTrue(firstPush instanceof Success);
    assertSame(player0Up, firstPush.getAction());

    assertTrue(state.getEntity(pos(1, 1)) instanceof Box);
    assertEquals(0, ((Box) state.getEntity(pos(1, 1))).getPlayerId());
    assertEquals(pos(1, 2), state.getPlayerPositionById(0));
    assertTrue(state.getEntity(pos(1, 3)) instanceof Empty);
    assertEquals(1, state.getHistory().size());
    assertEquals(4, state.getUndoQuota());
    assertFalse(state.isWin());
    assertFalse(game.shouldStop());

    Up player1Up = Pa22Factory.eINSTANCE.createUp();
    player1Up.setInitiator(1);
    ActionResult secondPush = game.processAction(player1Up);
    assertTrue(secondPush instanceof Success);
    assertSame(player1Up, secondPush.getAction());

    assertTrue(state.getEntity(pos(5, 1)) instanceof Box);
    assertEquals(1, ((Box) state.getEntity(pos(5, 1))).getPlayerId());
    assertEquals(pos(5, 2), state.getPlayerPositionById(1));
    assertEquals(2, state.getHistory().size());
    assertEquals(4, state.getUndoQuota());
    assertTrue(state.isWin());
    assertTrue(game.shouldStop());

    Undo undoByPlayer1 = Pa22Factory.eINSTANCE.createUndo();
    undoByPlayer1.setInitiator(1);
    ActionResult undoResult = game.processAction(undoByPlayer1);
    assertTrue(undoResult instanceof Success);
    assertSame(undoByPlayer1, undoResult.getAction());

    assertEquals(3, state.getUndoQuota());
    assertEquals(1, state.getHistory().size());
    assertEquals(pos(5, 3), state.getPlayerPositionById(1));
    assertTrue(state.getEntity(pos(5, 2)) instanceof Box);
    assertTrue(state.getEntity(pos(5, 1)) instanceof Empty);
    assertEquals(pos(1, 2), state.getPlayerPositionById(0));
    assertTrue(state.getEntity(pos(1, 1)) instanceof Box);
    assertFalse(state.isWin());
    assertFalse(game.shouldStop());
    assertFalse(game.isIsExitSpecified());

    Undo undoByPlayer0 = Pa22Factory.eINSTANCE.createUndo();
    undoByPlayer0.setInitiator(0);
    ActionResult secondUndo = game.processAction(undoByPlayer0);
    assertTrue(secondUndo instanceof Success);

    assertEquals(2, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
    assertEquals(pos(1, 3), state.getPlayerPositionById(0));
    assertTrue(state.getEntity(pos(1, 2)) instanceof Box);
    assertTrue(state.getEntity(pos(1, 1)) instanceof Empty);
    assertFalse(state.isWin());
  }
}
