package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import org.junit.jupiter.api.Test;

class GameStateTest
{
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

  @Test
  void moveRelocatesEntityAndRecordsTransition()
  {
    final Position from = TestFixtures.pos(1, 1);
    final Position to = TestFixtures.pos(2, 1);
    final Player player = TestFixtures.player(0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(from, player);
    map.put(to, TestFixtures.empty());
    final Position destination = TestFixtures.pos(0, 0);
    final GameState state = TestFixtures.state(4, 3, -1, map, destination);

    state.move(from, to);

    assertSame(player, state.getEntity(to));
    assertTrue(state.getEntity(from) instanceof Empty);
    assertNotNull(state.getCurrentTransition());
    final Map<Position, Position> moves = state.getCurrentTransition().getMoves();
    assertNotNull(moves);
    assertEquals(to, moves.get(from));
    assertTrue(state.getHistory().isEmpty());
    assertEquals(1, state.getDestinations().size());
  }

  @Test
  void moveBoxRelocatesBoxAndLeavesEmptyBehind()
  {
    final Position from = TestFixtures.pos(1, 0);
    final Position to = TestFixtures.pos(2, 0);
    final Box box = TestFixtures.box(0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(from, box);
    map.put(to, TestFixtures.empty());
    final GameState state = TestFixtures.state(3, 1, -1, map);

    state.move(from, to);

    assertSame(box, state.getEntity(to));
    assertTrue(state.getEntity(from) instanceof Empty);
    assertEquals(to, state.getCurrentTransition().getMoves().get(from));
  }

  @Test
  void checkpointCommitsNonEmptyTransitionToHistory()
  {
    final Position from = TestFixtures.pos(0, 0);
    final Position to = TestFixtures.pos(1, 0);
    final GameState state = TestFixtures.state(2, 1, 5, new HashMap<>());
    state.getCurrentTransition().add(from, to);

    state.checkpoint();

    assertEquals(1, state.getHistory().size());
    final GameStateTransition committed = state.getHistory().peek();
    assertNotNull(committed.getMoves());
    assertEquals(to, committed.getMoves().get(from));
    assertTrue(isEmptyTransition(state.getCurrentTransition()));
  }

  @Test
  void checkpointWithEmptyTransitionChangesNothing()
  {
    final GameState state = TestFixtures.state(2, 1, 5, new HashMap<>());

    state.checkpoint();

    assertTrue(state.getHistory().isEmpty());
    assertTrue(isEmptyTransition(state.getCurrentTransition()));
  }

  @Test
  void repeatedCheckpointDoesNotPushEmptyTransition()
  {
    final Position from = TestFixtures.pos(0, 0);
    final Position to = TestFixtures.pos(1, 0);
    final GameState state = TestFixtures.state(2, 1, 5, new HashMap<>());
    state.getCurrentTransition().add(from, to);
    state.checkpoint();

    state.checkpoint();

    assertEquals(1, state.getHistory().size());
  }

  @Test
  void undoReversesUncheckpointedMovesWithoutDecrementingQuota()
  {
    final Position from = TestFixtures.pos(0, 0);
    final Position to = TestFixtures.pos(1, 0);
    final Player player = TestFixtures.player(0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(from, TestFixtures.empty());
    map.put(to, player);
    final GameState state = TestFixtures.state(2, 1, 5, map);
    state.getCurrentTransition().add(from, to);

    state.undo();

    assertSame(player, state.getEntity(from));
    assertTrue(state.getEntity(to) instanceof Empty);
    assertTrue(isEmptyTransition(state.getCurrentTransition()));
    assertTrue(state.getHistory().isEmpty());
    assertEquals(5, state.getUndoQuota());
  }

  @Test
  void undoReversesLatestCheckpointAndDecrementsFiniteQuota()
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

    state.undo();

    assertSame(player, state.getEntity(from));
    assertTrue(state.getEntity(to) instanceof Empty);
    assertTrue(state.getHistory().isEmpty());
    assertTrue(isEmptyTransition(state.getCurrentTransition()));
    assertEquals(1, state.getUndoQuota());
  }

  @Test
  void undoLeavesUnlimitedQuotaUnchanged()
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

    state.undo();

    assertSame(player, state.getEntity(from));
    assertTrue(state.getHistory().isEmpty());
    assertEquals(-1, state.getUndoQuota());
  }

  @Test
  void undoPopsOnlyMostRecentCheckpointAndKeepsEarlierOnes()
  {
    final Position p0 = TestFixtures.pos(0, 0);
    final Position p1 = TestFixtures.pos(1, 0);
    final Position p2 = TestFixtures.pos(2, 0);
    final Player player = TestFixtures.player(0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(p0, TestFixtures.empty());
    map.put(p1, TestFixtures.empty());
    map.put(p2, player);
    final GameState state = TestFixtures.state(3, 1, 3, map);
    final GameStateTransition first = transitionWithMove(p0, p1);
    final GameStateTransition second = transitionWithMove(p1, p2);
    final Stack<GameStateTransition> history = new Stack<>();
    history.push(first);
    history.push(second);
    state.setHistory(history);

    state.undo();

    assertSame(player, state.getEntity(p1));
    assertTrue(state.getEntity(p2) instanceof Empty);
    assertEquals(1, state.getHistory().size());
    assertSame(first, state.getHistory().peek());
    assertEquals(2, state.getUndoQuota());
  }

  @Test
  void undoAtomicallyRevertsCurrentTransitionAndCheckpoint()
  {
    final Position p0 = TestFixtures.pos(0, 0);
    final Position p1 = TestFixtures.pos(1, 0);
    final Position p2 = TestFixtures.pos(2, 0);
    final Player player = TestFixtures.player(0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(p0, TestFixtures.empty());
    map.put(p1, TestFixtures.empty());
    map.put(p2, player);
    final GameState state = TestFixtures.state(3, 1, 2, map);
    state.getCurrentTransition().add(p1, p2);
    final Stack<GameStateTransition> history = new Stack<>();
    history.push(transitionWithMove(p0, p1));
    state.setHistory(history);

    state.undo();

    assertSame(player, state.getEntity(p0));
    assertTrue(state.getEntity(p1) instanceof Empty);
    assertTrue(state.getEntity(p2) instanceof Empty);
    assertTrue(state.getHistory().isEmpty());
    assertTrue(isEmptyTransition(state.getCurrentTransition()));
    assertEquals(1, state.getUndoQuota());
  }

  @Test
  void undoWithNoTransitionsChangesNothing()
  {
    final Position p0 = TestFixtures.pos(0, 0);
    final Player player = TestFixtures.player(0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(p0, player);
    final GameState state = TestFixtures.state(2, 1, 3, map);

    state.undo();

    assertSame(player, state.getEntity(p0));
    assertTrue(state.getHistory().isEmpty());
    assertTrue(isEmptyTransition(state.getCurrentTransition()));
    assertEquals(3, state.getUndoQuota());
  }

  @Test
  void isWinIsTrueWhenEveryDestinationHoldsABox()
  {
    final Position d1 = TestFixtures.pos(1, 0);
    final Position d2 = TestFixtures.pos(2, 0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(d1, TestFixtures.box(0));
    map.put(d2, TestFixtures.box(1));
    final GameState state = TestFixtures.state(3, 1, 0, map, d1, d2);

    assertTrue(state.isWin());
  }

  @Test
  void isWinIsFalseWhenAnyDestinationIsNotABox()
  {
    final Position d1 = TestFixtures.pos(1, 0);
    final Position d2 = TestFixtures.pos(2, 0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(d1, TestFixtures.box(0));
    map.put(d2, TestFixtures.empty());
    final GameState state = TestFixtures.state(3, 1, 0, map, d1, d2);

    assertFalse(state.isWin());
  }

  @Test
  void isWinIsFalseWhenDestinationHoldsPlayer()
  {
    final Position d1 = TestFixtures.pos(1, 0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(d1, TestFixtures.player(0));
    final GameState state = TestFixtures.state(2, 1, 0, map, d1);

    assertFalse(state.isWin());
  }

  @Test
  void getPlayerPositionByIdFindsMatchingPlayer()
  {
    final Position p0 = TestFixtures.pos(1, 0);
    final Position p1 = TestFixtures.pos(2, 1);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(p0, TestFixtures.player(0));
    map.put(p1, TestFixtures.player(1));
    map.put(TestFixtures.pos(0, 1), TestFixtures.box(0));
    final GameState state = TestFixtures.state(4, 3, -1, map);

    assertEquals(p1, state.getPlayerPositionById(1));
    assertEquals(p0, state.getPlayerPositionById(0));
    assertNull(state.getPlayerPositionById(2));
    assertNull(state.getPlayerPositionById(-1));
    assertNull(state.getPlayerPositionById(26));
  }

  @Test
  void getAllPlayerPositionsIsOrderedByRowMajorScan()
  {
    final Map<Position, Entity> map = new HashMap<>();
    map.put(TestFixtures.pos(0, 0), TestFixtures.empty());
    map.put(TestFixtures.pos(1, 0), TestFixtures.empty());
    map.put(TestFixtures.pos(2, 0), TestFixtures.player(0));
    map.put(TestFixtures.pos(0, 1), TestFixtures.player(1));
    map.put(TestFixtures.pos(1, 1), TestFixtures.player(2));
    map.put(TestFixtures.pos(2, 1), TestFixtures.box(0));
    final GameState state = TestFixtures.state(3, 2, -1, map);

    final List<Position> expected = List.of(
        TestFixtures.pos(2, 0),
        TestFixtures.pos(0, 1),
        TestFixtures.pos(1, 1));

    assertEquals(expected, new ArrayList<>(state.getAllPlayerPositions()));
  }

  @Test
  void getAllPlayerPositionsIsEmptyWhenNoPlayerExists()
  {
    final Map<Position, Entity> map = new HashMap<>();
    map.put(TestFixtures.pos(0, 0), TestFixtures.wall());
    map.put(TestFixtures.pos(1, 0), TestFixtures.box(0));
    final GameState state = TestFixtures.state(2, 1, -1, map);

    assertTrue(state.getAllPlayerPositions().isEmpty());
  }

  @Test
  void getEntityReturnsStoredEntityAndNullOtherwise()
  {
    final Position wallPos = TestFixtures.pos(1, 1);
    final Position emptyPos = TestFixtures.pos(0, 0);
    final Wall wall = TestFixtures.wall();
    final Empty empty = TestFixtures.empty();
    final Map<Position, Entity> map = new HashMap<>();
    map.put(wallPos, wall);
    map.put(emptyPos, empty);
    final GameState state = TestFixtures.state(3, 3, -1, map);

    assertSame(wall, state.getEntity(TestFixtures.pos(1, 1)));
    assertSame(empty, state.getEntity(TestFixtures.pos(0, 0)));
    assertNull(state.getEntity(TestFixtures.pos(2, 2)));
    assertNull(state.getEntity(TestFixtures.pos(-1, 0)));
    assertNull(state.getEntity(TestFixtures.pos(3, 0)));
  }
}
