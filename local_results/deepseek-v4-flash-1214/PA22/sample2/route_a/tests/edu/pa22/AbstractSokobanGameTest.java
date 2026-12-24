package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Stack;

import org.junit.jupiter.api.Test;

class AbstractSokobanGameTest
{
  private static Position pos(int x, int y)
  {
    Position p = Pa22Factory.eINSTANCE.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  private static Player player(int id)
  {
    Player p = Pa22Factory.eINSTANCE.createPlayer();
    p.setId(id);
    return p;
  }

  private static Box box(int id)
  {
    Box b = Pa22Factory.eINSTANCE.createBox();
    b.setPlayerId(id);
    return b;
  }

  private static GameState newState(int width, int height, int quota)
  {
    GameState state = Pa22Factory.eINSTANCE.createGameState();
    state.setBoardWidth(width);
    state.setBoardHeight(height);
    state.setUndoQuota(quota);
    state.setEntities(new HashMap<>());
    state.setHistory(new Stack<>());
    state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
    return state;
  }

  private static TerminalSokobanGame newGame(GameState state)
  {
    TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
    game.setState(state);
    return game;
  }

  private static Move right(int initiator)
  {
    Right action = Pa22Factory.eINSTANCE.createRight();
    action.setInitiator(initiator);
    return action;
  }

  private static void assertTransitionEmpty(GameStateTransition transition)
  {
    assertTrue(transition.getMoves() == null || transition.getMoves().isEmpty());
  }

  @Test
  void shouldStopFalseInitiallyAndTrueAfterExitSpecified()
  {
    GameState state = newState(3, 1, -1);
    state.getEntities().put(pos(0, 0), player(0));
    state.getEntities().put(pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getDestinations().add(pos(2, 0));
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());
    TerminalSokobanGame game = newGame(state);

    assertFalse(game.shouldStop());

    game.setIsExitSpecified(true);
    assertTrue(game.shouldStop());
  }

  @Test
  void shouldStopTrueWhenStateIsWon()
  {
    GameState state = newState(2, 1, -1);
    state.getDestinations().add(pos(1, 0));
    state.getEntities().put(pos(0, 0), player(0));
    state.getEntities().put(pos(1, 0), box(0));
    TerminalSokobanGame game = newGame(state);

    assertTrue(game.shouldStop());
    assertFalse(game.isIsExitSpecified());
  }

  @Test
  void processActionInvalidInputFailsWithReasonAndLeavesStateUnchanged()
  {
    GameState state = newState(2, 1, -1);
    Player p = player(0);
    state.getEntities().put(pos(0, 0), p);
    state.getEntities().put(pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());
    TerminalSokobanGame game = newGame(state);
    InvalidInput invalid = Pa22Factory.eINSTANCE.createInvalidInput();
    invalid.setInitiator(-1);
    invalid.setMessage("bogus");

    ActionResult result = game.processAction(invalid);

    assertInstanceOf(Failed.class, result);
    String reason = ((Failed) result).getReason();
    assertNotNull(reason);
    assertFalse(reason.isEmpty());
    assertSame(p, state.getEntities().get(pos(0, 0)));
    assertFalse(game.isIsExitSpecified());
    assertTrue(state.getHistory().isEmpty());
    assertTransitionEmpty(state.getCurrentTransition());
  }

  @Test
  void processActionExitSucceedsAndMarksExitSpecified()
  {
    GameState state = newState(2, 1, -1);
    Player p = player(0);
    state.getEntities().put(pos(0, 0), p);
    TerminalSokobanGame game = newGame(state);
    Exit exit = Pa22Factory.eINSTANCE.createExit();
    exit.setInitiator(-1);

    ActionResult result = game.processAction(exit);

    assertInstanceOf(Success.class, result);
    assertTrue(game.isIsExitSpecified());
    assertSame(p, state.getEntities().get(pos(0, 0)));
  }

  @Test
  void processActionUndoFailsWhenQuotaIsZero()
  {
    GameState state = newState(3, 1, 0);
    Player p = player(0);
    state.getEntities().put(pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getEntities().put(pos(2, 0), p);
    state.getCurrentTransition().add(pos(1, 0), pos(2, 0));
    TerminalSokobanGame game = newGame(state);
    Undo undo = Pa22Factory.eINSTANCE.createUndo();
    undo.setInitiator(0);

    ActionResult result = game.processAction(undo);

    assertInstanceOf(Failed.class, result);
    String reason = ((Failed) result).getReason();
    assertNotNull(reason);
    assertFalse(reason.isEmpty());
    assertSame(p, state.getEntities().get(pos(2, 0)));
    assertEquals(0, state.getUndoQuota());
  }

  @Test
  void processActionUndoDelegatesToStateWhenQuotaAllows()
  {
    GameState state = newState(3, 1, 1);
    Player p = player(0);
    state.getEntities().put(pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getEntities().put(pos(2, 0), p);
    state.getCurrentTransition().add(pos(1, 0), pos(2, 0));
    TerminalSokobanGame game = newGame(state);
    Undo undo = Pa22Factory.eINSTANCE.createUndo();
    undo.setInitiator(0);

    ActionResult result = game.processAction(undo);

    assertInstanceOf(Success.class, result);
    assertSame(p, state.getEntities().get(pos(1, 0)));
    assertInstanceOf(Empty.class, state.getEntities().get(pos(2, 0)));
    assertTransitionEmpty(state.getCurrentTransition());
    assertEquals(1, state.getUndoQuota());
  }

  @Test
  void processActionPlainMoveSucceedsWithoutCheckpoint()
  {
    GameState state = newState(3, 1, -1);
    Player p = player(0);
    state.getEntities().put(pos(0, 0), p);
    state.getEntities().put(pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getDestinations().add(pos(2, 0));
    TerminalSokobanGame game = newGame(state);

    ActionResult result = game.processAction(right(0));

    assertInstanceOf(Success.class, result);
    assertInstanceOf(Empty.class, state.getEntities().get(pos(0, 0)));
    assertSame(p, state.getEntities().get(pos(1, 0)));
    assertTrue(state.getHistory().isEmpty());
    assertEquals(pos(1, 0), state.getCurrentTransition().getMoves().get(pos(0, 0)));
  }

  @Test
  void processActionPushSucceedsMovesBoxAndPlayerAndCreatesCheckpoint()
  {
    GameState state = newState(4, 1, -1);
    Player p = player(0);
    Box b = box(0);
    state.getEntities().put(pos(0, 0), p);
    state.getEntities().put(pos(1, 0), b);
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getDestinations().add(pos(3, 0));
    state.getEntities().put(pos(3, 0), Pa22Factory.eINSTANCE.createEmpty());
    TerminalSokobanGame game = newGame(state);

    ActionResult result = game.processAction(right(0));

    assertInstanceOf(Success.class, result);
    assertInstanceOf(Empty.class, state.getEntities().get(pos(0, 0)));
    assertSame(p, state.getEntities().get(pos(1, 0)));
    assertSame(b, state.getEntities().get(pos(2, 0)));
    assertEquals(1, state.getHistory().size());
    assertFalse(state.getHistory().peek().getMoves().isEmpty());
    assertTransitionEmpty(state.getCurrentTransition());
  }

  @Test
  void processActionMoveIntoWallFailsAndLeavesStateUnchanged()
  {
    GameState state = newState(3, 1, -1);
    Player p = player(0);
    Wall wall = Pa22Factory.eINSTANCE.createWall();
    state.getEntities().put(pos(0, 0), p);
    state.getEntities().put(pos(1, 0), wall);
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getDestinations().add(pos(2, 0));
    TerminalSokobanGame game = newGame(state);

    ActionResult result = game.processAction(right(0));

    assertInstanceOf(Failed.class, result);
    assertFalse(((Failed) result).getReason().isEmpty());
    assertSame(p, state.getEntities().get(pos(0, 0)));
    assertSame(wall, state.getEntities().get(pos(1, 0)));
    assertTrue(state.getHistory().isEmpty());
    assertTransitionEmpty(state.getCurrentTransition());
  }

  @Test
  void processActionPushOfOtherPlayersBoxFailsAndLeavesStateUnchanged()
  {
    GameState state = newState(4, 1, -1);
    Player p = player(0);
    Box b = box(1);
    state.getEntities().put(pos(0, 0), p);
    state.getEntities().put(pos(1, 0), b);
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getEntities().put(pos(3, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getDestinations().add(pos(3, 0));
    TerminalSokobanGame game = newGame(state);

    ActionResult result = game.processAction(right(0));

    assertInstanceOf(Failed.class, result);
    assertSame(p, state.getEntities().get(pos(0, 0)));
    assertSame(b, state.getEntities().get(pos(1, 0)));
    assertTrue(state.getHistory().isEmpty());
    assertTransitionEmpty(state.getCurrentTransition());
  }

  @Test
  void processActionPushBlockedByWallBehindBoxFailsAndLeavesStateUnchanged()
  {
    GameState state = newState(4, 1, -1);
    Player p = player(0);
    Box b = box(0);
    Wall wall = Pa22Factory.eINSTANCE.createWall();
    state.getEntities().put(pos(0, 0), p);
    state.getEntities().put(pos(1, 0), b);
    state.getEntities().put(pos(2, 0), wall);
    state.getEntities().put(pos(3, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getDestinations().add(pos(3, 0));
    TerminalSokobanGame game = newGame(state);

    ActionResult result = game.processAction(right(0));

    assertInstanceOf(Failed.class, result);
    assertSame(p, state.getEntities().get(pos(0, 0)));
    assertSame(b, state.getEntities().get(pos(1, 0)));
    assertSame(wall, state.getEntities().get(pos(2, 0)));
    assertTrue(state.getHistory().isEmpty());
    assertTransitionEmpty(state.getCurrentTransition());
  }

  @Test
  void processActionMoveWithUnknownInitiatorFailsAndLeavesStateUnchanged()
  {
    GameState state = newState(3, 1, -1);
    Player p = player(0);
    state.getEntities().put(pos(0, 0), p);
    state.getEntities().put(pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getDestinations().add(pos(2, 0));
    TerminalSokobanGame game = newGame(state);

    ActionResult result = game.processAction(right(5));

    assertInstanceOf(Failed.class, result);
    assertSame(p, state.getEntities().get(pos(0, 0)));
    assertInstanceOf(Empty.class, state.getEntities().get(pos(1, 0)));
    assertTrue(state.getHistory().isEmpty());
    assertTransitionEmpty(state.getCurrentTransition());
  }
}
