package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Stack;

import org.eclipse.emf.common.util.EList;

import org.junit.jupiter.api.Test;

class GameStateTest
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

  private static void assertTransitionEmpty(GameStateTransition transition)
  {
    assertTrue(transition.getMoves() == null || transition.getMoves().isEmpty());
  }

  @Test
  void moveRelocatesEntityAndRecordsTransition()
  {
    GameState state = newState(3, 1, -1);
    Player player = player(0);
    Wall wall = Pa22Factory.eINSTANCE.createWall();
    state.getEntities().put(pos(0, 0), wall);
    state.getEntities().put(pos(1, 0), player);
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());

    state.move(pos(1, 0), pos(2, 0));

    assertSame(player, state.getEntities().get(pos(2, 0)));
    assertInstanceOf(Empty.class, state.getEntities().get(pos(1, 0)));
    assertSame(wall, state.getEntities().get(pos(0, 0)));
    assertEquals(pos(2, 0), state.getCurrentTransition().getMoves().get(pos(1, 0)));
  }

  @Test
  void checkpointPushesCurrentTransitionAndStartsNewEmptyTransition()
  {
    GameState state = newState(3, 1, -1);
    state.getEntities().put(pos(0, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getEntities().put(pos(1, 0), player(0));
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());

    state.move(pos(1, 0), pos(2, 0));
    GameStateTransition recorded = state.getCurrentTransition();
    state.checkpoint();

    assertEquals(1, state.getHistory().size());
    assertSame(recorded, state.getHistory().peek());
    assertNotSame(recorded, state.getCurrentTransition());
    assertTransitionEmpty(state.getCurrentTransition());

    state.getEntities().put(pos(0, 0), player(0));
    state.move(pos(0, 0), pos(1, 0));
    GameStateTransition second = state.getCurrentTransition();
    state.checkpoint();

    assertEquals(2, state.getHistory().size());
    assertSame(recorded, state.getHistory().get(0));
    assertSame(second, state.getHistory().peek());
    assertTransitionEmpty(state.getCurrentTransition());
  }

  @Test
  void undoRevertsCurrentUncheckpointedTransitionWithoutTouchingHistoryOrQuota()
  {
    GameState state = newState(3, 1, 2);
    Player player = player(0);
    state.getEntities().put(pos(1, 0), player);
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());

    state.move(pos(1, 0), pos(2, 0));
    state.undo();

    assertSame(player, state.getEntities().get(pos(1, 0)));
    assertInstanceOf(Empty.class, state.getEntities().get(pos(2, 0)));
    assertTrue(state.getHistory().isEmpty());
    assertEquals(2, state.getUndoQuota());
    assertTransitionEmpty(state.getCurrentTransition());
  }

  @Test
  void undoPrefersCurrentTransitionThenPopsCheckpointAndDecrementsQuota()
  {
    GameState state = newState(5, 1, 2);
    Player player = player(0);
    Box box = box(0);
    state.getEntities().put(pos(0, 0), player);
    state.getEntities().put(pos(1, 0), box);
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getEntities().put(pos(3, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getEntities().put(pos(4, 0), Pa22Factory.eINSTANCE.createEmpty());

    state.move(pos(1, 0), pos(2, 0));
    state.move(pos(0, 0), pos(1, 0));
    state.checkpoint();
    state.move(pos(1, 0), pos(0, 0));

    state.undo();
    assertSame(player, state.getEntities().get(pos(1, 0)));
    assertSame(box, state.getEntities().get(pos(2, 0)));
    assertInstanceOf(Empty.class, state.getEntities().get(pos(0, 0)));
    assertEquals(1, state.getHistory().size());
    assertEquals(2, state.getUndoQuota());

    state.undo();
    assertSame(player, state.getEntities().get(pos(0, 0)));
    assertSame(box, state.getEntities().get(pos(1, 0)));
    assertInstanceOf(Empty.class, state.getEntities().get(pos(2, 0)));
    assertTrue(state.getHistory().isEmpty());
    assertEquals(1, state.getUndoQuota());
    assertTransitionEmpty(state.getCurrentTransition());
  }

  @Test
  void undoLeavesStateUnchangedWhenQuotaIsZero()
  {
    GameState state = newState(3, 1, 0);
    Player player = player(0);
    state.getEntities().put(pos(1, 0), player);
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.move(pos(1, 0), pos(2, 0));
    GameStateTransition transition = state.getCurrentTransition();
    int movesBefore = transition.getMoves().size();

    state.undo();

    assertSame(player, state.getEntities().get(pos(2, 0)));
    assertInstanceOf(Empty.class, state.getEntities().get(pos(1, 0)));
    assertEquals(movesBefore, state.getCurrentTransition().getMoves().size());
    assertEquals(0, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  void undoLeavesStateUnchangedWhenNothingToUndo()
  {
    GameState state = newState(2, 2, 3);
    Player player = player(0);
    state.getEntities().put(pos(0, 0), player);

    state.undo();

    assertSame(player, state.getEntities().get(pos(0, 0)));
    assertEquals(3, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
    assertTransitionEmpty(state.getCurrentTransition());
  }

  @Test
  void undoKeepsUnlimitedQuota()
  {
    GameState state = newState(3, 1, -1);
    Player player = player(0);
    state.getEntities().put(pos(1, 0), player);
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.move(pos(1, 0), pos(2, 0));
    state.checkpoint();

    state.undo();

    assertSame(player, state.getEntities().get(pos(1, 0)));
    assertEquals(-1, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  void isWinRequiresAllDestinationsOccupiedByBoxes()
  {
    GameState state = newState(3, 1, -1);
    Position d1 = pos(0, 0);
    Position d2 = pos(2, 0);
    state.getDestinations().add(d1);
    state.getDestinations().add(d2);
    state.getEntities().put(d1, box(0));
    state.getEntities().put(d2, Pa22Factory.eINSTANCE.createEmpty());

    assertFalse(state.isWin());

    state.getEntities().put(d2, box(0));
    assertTrue(state.isWin());

    state.getEntities().put(d2, player(0));
    assertFalse(state.isWin());
  }

  @Test
  void isWinFalseWhenOneOfMultipleDestinationsIsMissingBox()
  {
    GameState state = newState(4, 1, -1);
    state.getDestinations().add(pos(0, 0));
    state.getDestinations().add(pos(3, 0));
    state.getEntities().put(pos(0, 0), box(0));
    state.getEntities().put(pos(3, 0), Pa22Factory.eINSTANCE.createEmpty());

    assertFalse(state.isWin());
  }

  @Test
  void getPlayerPositionByIdFindsPresentPlayerAndReturnsNullOtherwise()
  {
    GameState state = newState(4, 3, -1);
    Player p0 = player(0);
    Player p1 = player(1);
    state.getEntities().put(pos(1, 0), p0);
    state.getEntities().put(pos(2, 2), p1);

    assertEquals(pos(1, 0), state.getPlayerPositionById(0));
    assertEquals(pos(2, 2), state.getPlayerPositionById(1));
    assertNull(state.getPlayerPositionById(5));
    assertNull(state.getPlayerPositionById(-1));
  }

  @Test
  void getAllPlayerPositionsReturnsPlayerPositionsInRowMajorOrder()
  {
    GameState state = newState(4, 3, -1);
    state.getEntities().put(pos(2, 0), player(1));
    state.getEntities().put(pos(0, 1), player(0));
    state.getEntities().put(pos(1, 1), player(5));
    state.getEntities().put(pos(3, 2), box(0));
    state.getEntities().put(pos(0, 0), Pa22Factory.eINSTANCE.createWall());

    EList<Position> positions = state.getAllPlayerPositions();

    assertEquals(Arrays.asList(pos(2, 0), pos(0, 1), pos(1, 1)), new ArrayList<>(positions));
  }

  @Test
  void getAllPlayerPositionsReturnsEmptyListWhenNoPlayers()
  {
    GameState state = newState(2, 2, -1);
    state.getEntities().put(pos(0, 0), box(0));

    EList<Position> positions = state.getAllPlayerPositions();

    assertTrue(positions.isEmpty());
  }

  @Test
  void getEntityReturnsEntityOrNullForAbsentAndOutOfBoundsPositions()
  {
    GameState state = newState(2, 2, -1);
    Player player = player(0);
    Wall wall = Pa22Factory.eINSTANCE.createWall();
    state.getEntities().put(pos(0, 0), player);
    state.getEntities().put(pos(1, 0), wall);

    assertSame(player, state.getEntity(pos(0, 0)));
    assertSame(wall, state.getEntity(pos(1, 0)));
    assertNull(state.getEntity(pos(1, 1)));
    assertNull(state.getEntity(pos(-1, 0)));
    assertNull(state.getEntity(pos(2, 0)));
    assertNull(state.getEntity(pos(0, 2)));
  }
}
