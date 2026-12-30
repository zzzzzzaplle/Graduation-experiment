package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Stack;

import org.junit.jupiter.api.Test;

public class ActionValidationFailuresTest
{
  private static final String TWO_PLAYER_MAP =
      "-1\n#######\n#.@.@.#\n#AaBb.#\n#######";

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

  private static TerminalSokobanGame newGame()
  {
    GameMap map = Pa22Factory.eINSTANCE.createPA22Helper().parseGameMap(TWO_PLAYER_MAP);
    TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
    game.setState(stateFrom(map));
    return game;
  }

  private static void assertNoStateMutation(GameState state, TerminalSokobanGame game)
  {
    assertEquals(pos(1, 2), state.getPlayerPositionById(0));
    assertEquals(pos(3, 2), state.getPlayerPositionById(1));
    assertTrue(state.getEntity(pos(2, 2)) instanceof Box);
    assertTrue(state.getEntity(pos(4, 2)) instanceof Box);
    assertTrue(state.getHistory().isEmpty());
    assertTrue(state.getCurrentTransition() == null
        || state.getCurrentTransition().getMoves() == null
        || state.getCurrentTransition().getMoves().isEmpty());
    assertEquals(-1, state.getUndoQuota());
    assertFalse(game.isIsExitSpecified());
  }

  @Test
  public void blockedPushWrongOwnerWallAndAbsentPlayerFailWithoutMutation()
  {
    TerminalSokobanGame game = newGame();
    GameState state = game.getState();

    Right player0Right = Pa22Factory.eINSTANCE.createRight();
    player0Right.setInitiator(0);
    ActionResult blockedPush = game.processAction(player0Right);
    assertTrue(blockedPush instanceof Failed);
    assertSame(player0Right, blockedPush.getAction());
    assertFalse(((Failed) blockedPush).getReason().isEmpty());
    assertNoStateMutation(state, game);

    Left player1Left = Pa22Factory.eINSTANCE.createLeft();
    player1Left.setInitiator(1);
    ActionResult wrongOwner = game.processAction(player1Left);
    assertTrue(wrongOwner instanceof Failed);
    assertFalse(((Failed) wrongOwner).getReason().isEmpty());
    assertNoStateMutation(state, game);

    Left player0Left = Pa22Factory.eINSTANCE.createLeft();
    player0Left.setInitiator(0);
    ActionResult wallMove = game.processAction(player0Left);
    assertTrue(wallMove instanceof Failed);
    assertFalse(((Failed) wallMove).getReason().isEmpty());
    assertNoStateMutation(state, game);

    Up absentPlayer = Pa22Factory.eINSTANCE.createUp();
    absentPlayer.setInitiator(5);
    ActionResult noPlayer = game.processAction(absentPlayer);
    assertTrue(noPlayer instanceof Failed);
    assertFalse(((Failed) noPlayer).getReason().isEmpty());
    assertNoStateMutation(state, game);
  }

  @Test
  public void plainMoveOntoEmptySucceedsAndMovesBackWithoutCheckpoint()
  {
    TerminalSokobanGame game = newGame();
    GameState state = game.getState();

    Up up = Pa22Factory.eINSTANCE.createUp();
    up.setInitiator(0);
    ActionResult upResult = game.processAction(up);
    assertTrue(upResult instanceof Success);
    assertSame(up, upResult.getAction());
    assertEquals(pos(1, 1), state.getPlayerPositionById(0));
    assertTrue(state.getHistory().isEmpty());
    assertEquals(1, state.getCurrentTransition().getMoves().size());

    Down down = Pa22Factory.eINSTANCE.createDown();
    down.setInitiator(0);
    ActionResult downResult = game.processAction(down);
    assertTrue(downResult instanceof Success);
    assertSame(down, downResult.getAction());
    assertEquals(pos(1, 2), state.getPlayerPositionById(0));
    assertTrue(state.getHistory().isEmpty());
    assertEquals(-1, state.getUndoQuota());
    assertFalse(game.isIsExitSpecified());
  }

  @Test
  public void invalidInputActionFailsWithItsMessage()
  {
    TerminalSokobanGame game = newGame();
    GameState state = game.getState();

    InvalidInput invalid = Pa22Factory.eINSTANCE.createInvalidInput();
    invalid.setInitiator(-1);
    invalid.setMessage("bad command");

    ActionResult result = game.processAction(invalid);
    assertTrue(result instanceof Failed);
    assertSame(invalid, result.getAction());
    assertEquals("bad command", ((Failed) result).getReason());
    assertNoStateMutation(state, game);
  }

  @Test
  public void exitActionSucceedsAndMarksGameToStop()
  {
    TerminalSokobanGame game = newGame();
    GameState state = game.getState();
    assertFalse(game.shouldStop());

    Exit exit = Pa22Factory.eINSTANCE.createExit();
    exit.setInitiator(-1);
    ActionResult result = game.processAction(exit);
    assertTrue(result instanceof Success);
    assertSame(exit, result.getAction());
    assertTrue(game.isIsExitSpecified());
    assertTrue(game.shouldStop());
    assertEquals(pos(1, 2), state.getPlayerPositionById(0));
    assertEquals(pos(3, 2), state.getPlayerPositionById(1));
    assertTrue(state.getEntity(pos(2, 2)) instanceof Box);
    assertTrue(state.getHistory().isEmpty());
    assertEquals(-1, state.getUndoQuota());
  }
}
