package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import org.junit.jupiter.api.Test;

class AbstractSokobanGameTest
{
  private static final class UnknownAction extends Action
  {
  }

  private static TerminalSokobanGame gameWith(final GameState state)
  {
    final TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
    game.setState(state);
    return game;
  }

  private static boolean isEmptyTransition(final GameStateTransition transition)
  {
    return transition == null
        || transition.getMoves() == null
        || transition.getMoves().isEmpty();
  }

  private static GameStateTransition transitionWithMove(final Position from, final Position to)
  {
    final GameStateTransition transition = Pa22Factory.eINSTANCE.createGameStateTransition();
    transition.add(from, to);
    return transition;
  }

  private static void assertFailed(final ActionResult result)
  {
    assertTrue(result instanceof Failed);
    final String reason = ((Failed) result).getReason();
    assertNotNull(reason);
    assertFalse(reason.isEmpty());
  }

  @Test
  void shouldStopIsFalseWhenNotExitedAndNotWon()
  {
    final Position destination = TestFixtures.pos(1, 0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(TestFixtures.pos(0, 0), TestFixtures.player(0));
    map.put(destination, TestFixtures.empty());
    final GameState state = TestFixtures.state(2, 1, -1, map, destination);
    final TerminalSokobanGame game = gameWith(state);

    assertFalse(game.shouldStop());
  }

  @Test
  void shouldStopIsTrueWhenStateIsWon()
  {
    final Position destination = TestFixtures.pos(1, 0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(TestFixtures.pos(0, 0), TestFixtures.player(0));
    map.put(destination, TestFixtures.box(0));
    final GameState state = TestFixtures.state(2, 1, -1, map, destination);
    final TerminalSokobanGame game = gameWith(state);

    assertTrue(game.shouldStop());
  }

  @Test
  void shouldStopIsTrueWhenExitWasSpecified()
  {
    final Position destination = TestFixtures.pos(1, 0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(TestFixtures.pos(0, 0), TestFixtures.player(0));
    map.put(destination, TestFixtures.empty());
    final GameState state = TestFixtures.state(2, 1, -1, map, destination);
    final TerminalSokobanGame game = gameWith(state);
    game.setIsExitSpecified(true);

    assertTrue(game.shouldStop());
  }

  @Test
  void processActionExitSucceedsAndMarksExitSpecified()
  {
    final Position playerPos = TestFixtures.pos(0, 0);
    final Position destination = TestFixtures.pos(1, 0);
    final Player player = TestFixtures.player(0);
    final Empty destEntity = TestFixtures.empty();
    final Map<Position, Entity> map = new HashMap<>();
    map.put(playerPos, player);
    map.put(destination, destEntity);
    final GameState state = TestFixtures.state(2, 1, -1, map, destination);
    final TerminalSokobanGame game = gameWith(state);
    final Exit exit = Pa22Factory.eINSTANCE.createExit();
    exit.setInitiator(-1);

    final ActionResult result = game.processAction(exit);

    assertTrue(result instanceof Success);
    assertTrue(game.isIsExitSpecified());
    assertTrue(game.shouldStop());
    assertSame(player, state.getEntity(playerPos));
    assertSame(destEntity, state.getEntity(destination));
  }

  @Test
  void processActionInvalidInputFailsWithoutChangingBoard()
  {
    final Position playerPos = TestFixtures.pos(0, 0);
    final Position destination = TestFixtures.pos(1, 0);
    final Player player = TestFixtures.player(0);
    final Empty destEntity = TestFixtures.empty();
    final Map<Position, Entity> map = new HashMap<>();
    map.put(playerPos, player);
    map.put(destination, destEntity);
    final GameState state = TestFixtures.state(2, 1, -1, map, destination);
    final TerminalSokobanGame game = gameWith(state);
    final InvalidInput invalid = Pa22Factory.eINSTANCE.createInvalidInput();
    invalid.setInitiator(-1);
    invalid.setMessage(StringResources.INVALID_INPUT_MESSAGE);

    final ActionResult result = game.processAction(invalid);

    assertFailed(result);
    assertFalse(game.isIsExitSpecified());
    assertSame(player, state.getEntity(playerPos));
    assertSame(destEntity, state.getEntity(destination));
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  void processActionUnknownActionFailsWithoutChangingBoard()
  {
    final Position playerPos = TestFixtures.pos(0, 0);
    final Player player = TestFixtures.player(0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(playerPos, player);
    final GameState state = TestFixtures.state(1, 1, -1, map);
    final TerminalSokobanGame game = gameWith(state);

    final ActionResult result = game.processAction(new UnknownAction());

    assertFailed(result);
    assertSame(player, state.getEntity(playerPos));
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  void processActionUndoFailsWhenUndoQuotaIsZero()
  {
    final Position from = TestFixtures.pos(0, 0);
    final Position to = TestFixtures.pos(1, 0);
    final Player player = TestFixtures.player(0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(from, TestFixtures.empty());
    map.put(to, player);
    final GameState state = TestFixtures.state(2, 1, 0, map);
    final Stack<GameStateTransition> history = new Stack<>();
    history.push(transitionWithMove(from, to));
    state.setHistory(history);
    final TerminalSokobanGame game = gameWith(state);
    final Undo undo = Pa22Factory.eINSTANCE.createUndo();
    undo.setInitiator(0);

    final ActionResult result = game.processAction(undo);

    assertFailed(result);
    assertSame(player, state.getEntity(to));
    assertEquals(1, state.getHistory().size());
    assertEquals(0, state.getUndoQuota());
  }

  @Test
  void processActionUndoSucceedsAndDecrementsQuotaWhenCheckpointExists()
  {
    final Position from = TestFixtures.pos(0, 0);
    final Position to = TestFixtures.pos(1, 0);
    final Player player = TestFixtures.player(0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(from, TestFixtures.empty());
    map.put(to, player);
    final GameState state = TestFixtures.state(2, 1, 2, map);
    final Stack<GameStateTransition> history = new Stack<>();
    history.push(transitionWithMove(from, to));
    state.setHistory(history);
    final TerminalSokobanGame game = gameWith(state);
    final Undo undo = Pa22Factory.eINSTANCE.createUndo();
    undo.setInitiator(0);

    final ActionResult result = game.processAction(undo);

    assertTrue(result instanceof Success);
    assertSame(player, state.getEntity(from));
    assertTrue(state.getEntity(to) instanceof Empty);
    assertTrue(state.getHistory().isEmpty());
    assertEquals(1, state.getUndoQuota());
  }

  @Test
  void processActionUndoKeepsUnlimitedQuotaUnchanged()
  {
    final Position from = TestFixtures.pos(0, 0);
    final Position to = TestFixtures.pos(1, 0);
    final Player player = TestFixtures.player(0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(from, TestFixtures.empty());
    map.put(to, player);
    final GameState state = TestFixtures.state(2, 1, -1, map);
    final Stack<GameStateTransition> history = new Stack<>();
    history.push(transitionWithMove(from, to));
    state.setHistory(history);
    final TerminalSokobanGame game = gameWith(state);
    final Undo undo = Pa22Factory.eINSTANCE.createUndo();
    undo.setInitiator(1);

    final ActionResult result = game.processAction(undo);

    assertTrue(result instanceof Success);
    assertSame(player, state.getEntity(from));
    assertTrue(state.getHistory().isEmpty());
    assertEquals(-1, state.getUndoQuota());
  }

  @Test
  void processActionUndoDoesNotDecrementQuotaWithoutCheckpoint()
  {
    final Position from = TestFixtures.pos(0, 0);
    final Position to = TestFixtures.pos(1, 0);
    final Player player = TestFixtures.player(0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(from, TestFixtures.empty());
    map.put(to, player);
    final GameState state = TestFixtures.state(2, 1, 2, map);
    state.getCurrentTransition().add(from, to);
    final TerminalSokobanGame game = gameWith(state);
    final Undo undo = Pa22Factory.eINSTANCE.createUndo();
    undo.setInitiator(0);

    final ActionResult result = game.processAction(undo);

    assertTrue(result instanceof Success);
    assertSame(player, state.getEntity(from));
    assertTrue(state.getEntity(to) instanceof Empty);
    assertTrue(state.getHistory().isEmpty());
    assertEquals(2, state.getUndoQuota());
  }

  @Test
  void processActionPlainMoveSucceedsWithoutCheckpoint()
  {
    final Position from = TestFixtures.pos(0, 1);
    final Position to = TestFixtures.pos(1, 1);
    final Player player = TestFixtures.player(0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(from, player);
    map.put(to, TestFixtures.empty());
    final Position destination = TestFixtures.pos(2, 1);
    map.put(destination, TestFixtures.empty());
    final GameState state = TestFixtures.state(3, 2, -1, map, destination);
    final TerminalSokobanGame game = gameWith(state);
    final Right right = Pa22Factory.eINSTANCE.createRight();
    right.setInitiator(0);

    final ActionResult result = game.processAction(right);

    assertTrue(result instanceof Success);
    assertSame(player, state.getEntity(to));
    assertTrue(state.getEntity(from) instanceof Empty);
    assertTrue(state.getHistory().isEmpty());
    assertFalse(isEmptyTransition(state.getCurrentTransition()));
    assertEquals(to, state.getCurrentTransition().getMoves().get(from));
    assertEquals(-1, state.getUndoQuota());
  }

  @Test
  void processActionMoveIntoWallFailsWithoutStateChange()
  {
    final Position from = TestFixtures.pos(0, 1);
    final Position wallPos = TestFixtures.pos(1, 1);
    final Player player = TestFixtures.player(0);
    final Wall wall = TestFixtures.wall();
    final Map<Position, Entity> map = new HashMap<>();
    map.put(from, player);
    map.put(wallPos, wall);
    final GameState state = TestFixtures.state(3, 2, -1, map);
    final TerminalSokobanGame game = gameWith(state);
    final Right right = Pa22Factory.eINSTANCE.createRight();
    right.setInitiator(0);

    final ActionResult result = game.processAction(right);

    assertFailed(result);
    assertSame(player, state.getEntity(from));
    assertSame(wall, state.getEntity(wallPos));
    assertTrue(state.getHistory().isEmpty());
    assertTrue(isEmptyTransition(state.getCurrentTransition()));
  }

  @Test
  void processActionMoveOutOfBoundsFailsWithoutStateChange()
  {
    final Position from = TestFixtures.pos(2, 0);
    final Player player = TestFixtures.player(0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(from, player);
    final GameState state = TestFixtures.state(3, 1, -1, map);
    final TerminalSokobanGame game = gameWith(state);
    final Right right = Pa22Factory.eINSTANCE.createRight();
    right.setInitiator(0);

    final ActionResult result = game.processAction(right);

    assertFailed(result);
    assertSame(player, state.getEntity(from));
    assertTrue(state.getHistory().isEmpty());
    assertTrue(isEmptyTransition(state.getCurrentTransition()));
  }

  @Test
  void processActionMoveIntoAnotherPlayerFails()
  {
    final Position from = TestFixtures.pos(0, 0);
    final Position otherPos = TestFixtures.pos(1, 0);
    final Player player = TestFixtures.player(0);
    final Player other = TestFixtures.player(1);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(from, player);
    map.put(otherPos, other);
    final GameState state = TestFixtures.state(3, 1, -1, map);
    final TerminalSokobanGame game = gameWith(state);
    final Right right = Pa22Factory.eINSTANCE.createRight();
    right.setInitiator(0);

    final ActionResult result = game.processAction(right);

    assertFailed(result);
    assertSame(player, state.getEntity(from));
    assertSame(other, state.getEntity(otherPos));
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  void processActionMoveWithUnknownPlayerFails()
  {
    final Position from = TestFixtures.pos(1, 0);
    final Position to = TestFixtures.pos(2, 0);
    final Player player = TestFixtures.player(0);
    final Empty empty = TestFixtures.empty();
    final Map<Position, Entity> map = new HashMap<>();
    map.put(from, player);
    map.put(to, empty);
    final GameState state = TestFixtures.state(3, 1, -1, map);
    final TerminalSokobanGame game = gameWith(state);
    final Right right = Pa22Factory.eINSTANCE.createRight();
    right.setInitiator(5);

    final ActionResult result = game.processAction(right);

    assertFailed(result);
    assertSame(player, state.getEntity(from));
    assertSame(empty, state.getEntity(to));
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  void processActionPushSucceedsMovesBothAndCheckpointsOnce()
  {
    final Position playerFrom = TestFixtures.pos(0, 0);
    final Position boxFrom = TestFixtures.pos(1, 0);
    final Position boxTo = TestFixtures.pos(2, 0);
    final Player player = TestFixtures.player(0);
    final Box box = TestFixtures.box(0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(playerFrom, player);
    map.put(boxFrom, box);
    map.put(boxTo, TestFixtures.empty());
    final GameState state = TestFixtures.state(3, 1, -1, map);
    final TerminalSokobanGame game = gameWith(state);
    final Right right = Pa22Factory.eINSTANCE.createRight();
    right.setInitiator(0);

    final ActionResult result = game.processAction(right);

    assertTrue(result instanceof Success);
    assertSame(box, state.getEntity(boxTo));
    assertSame(player, state.getEntity(boxFrom));
    assertTrue(state.getEntity(playerFrom) instanceof Empty);
    assertEquals(1, state.getHistory().size());
    assertTrue(isEmptyTransition(state.getCurrentTransition()));
    final Map<Position, Position> moves = state.getHistory().peek().getMoves();
    assertNotNull(moves);
    assertEquals(boxTo, moves.get(boxFrom));
    assertEquals(boxFrom, moves.get(playerFrom));
    assertEquals(-1, state.getUndoQuota());
  }

  @Test
  void processActionPushOntoDestinationSatisfiesWinCondition()
  {
    final Position playerFrom = TestFixtures.pos(0, 0);
    final Position boxFrom = TestFixtures.pos(1, 0);
    final Position destination = TestFixtures.pos(2, 0);
    final Player player = TestFixtures.player(0);
    final Box box = TestFixtures.box(0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(playerFrom, player);
    map.put(boxFrom, box);
    map.put(destination, TestFixtures.empty());
    final GameState state = TestFixtures.state(3, 1, -1, map, destination);
    final TerminalSokobanGame game = gameWith(state);
    final Right right = Pa22Factory.eINSTANCE.createRight();
    right.setInitiator(0);

    final ActionResult result = game.processAction(right);

    assertTrue(result instanceof Success);
    assertSame(box, state.getEntity(destination));
    assertSame(player, state.getEntity(boxFrom));
    assertTrue(state.isWin());
    assertTrue(game.shouldStop());
    assertFalse(game.isIsExitSpecified());
  }

  @Test
  void processActionPushBlockedByWallFailsWithoutStateChange()
  {
    final Position playerPos = TestFixtures.pos(0, 0);
    final Position boxPos = TestFixtures.pos(1, 0);
    final Position wallPos = TestFixtures.pos(2, 0);
    final Player player = TestFixtures.player(0);
    final Box box = TestFixtures.box(0);
    final Wall wall = TestFixtures.wall();
    final Map<Position, Entity> map = new HashMap<>();
    map.put(playerPos, player);
    map.put(boxPos, box);
    map.put(wallPos, wall);
    final GameState state = TestFixtures.state(3, 1, -1, map);
    final TerminalSokobanGame game = gameWith(state);
    final Right right = Pa22Factory.eINSTANCE.createRight();
    right.setInitiator(0);

    final ActionResult result = game.processAction(right);

    assertFailed(result);
    assertSame(player, state.getEntity(playerPos));
    assertSame(box, state.getEntity(boxPos));
    assertSame(wall, state.getEntity(wallPos));
    assertTrue(state.getHistory().isEmpty());
    assertTrue(isEmptyTransition(state.getCurrentTransition()));
  }

  @Test
  void processActionPushOfOtherPlayersBoxFails()
  {
    final Position playerPos = TestFixtures.pos(0, 0);
    final Position boxPos = TestFixtures.pos(1, 0);
    final Position behindBox = TestFixtures.pos(2, 0);
    final Player player = TestFixtures.player(0);
    final Box box = TestFixtures.box(1);
    final Empty empty = TestFixtures.empty();
    final Map<Position, Entity> map = new HashMap<>();
    map.put(playerPos, player);
    map.put(boxPos, box);
    map.put(behindBox, empty);
    final GameState state = TestFixtures.state(3, 1, -1, map);
    final TerminalSokobanGame game = gameWith(state);
    final Right right = Pa22Factory.eINSTANCE.createRight();
    right.setInitiator(0);

    final ActionResult result = game.processAction(right);

    assertFailed(result);
    assertSame(player, state.getEntity(playerPos));
    assertSame(box, state.getEntity(boxPos));
    assertSame(empty, state.getEntity(behindBox));
    assertTrue(state.getHistory().isEmpty());
    assertTrue(isEmptyTransition(state.getCurrentTransition()));
  }
}
