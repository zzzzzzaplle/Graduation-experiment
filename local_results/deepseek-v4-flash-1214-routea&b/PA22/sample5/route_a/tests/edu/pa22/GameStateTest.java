package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;

import org.eclipse.emf.common.util.EList;

import org.junit.jupiter.api.Test;

class GameStateTest {
  @Test
  void moveRelocatesPlayerAndRecordsTransition() {
    GameState state = TestFixtures.newState(4, 4, 0);
    Player player = TestFixtures.player(0);
    state.getEntities().put(TestFixtures.pos(1, 1), player);
    state.getEntities().put(TestFixtures.pos(2, 1), Pa22Factory.eINSTANCE.createEmpty());
    state.getDestinations().add(TestFixtures.pos(3, 3));

    state.move(TestFixtures.pos(1, 1), TestFixtures.pos(2, 1));

    assertSame(player, TestFixtures.at(state, 2, 1));
    assertTrue(TestFixtures.at(state, 1, 1) instanceof Empty);
    assertFalse(TestFixtures.transitionEmpty(state));
    assertEquals(TestFixtures.pos(2, 1),
        state.getCurrentTransition().getMoves().get(TestFixtures.pos(1, 1)));
    assertEquals(1, state.getCurrentTransition().getMoves().size());
    assertEquals(1, state.getDestinations().size());
    assertTrue(state.getHistory().isEmpty());
    assertEquals(0, state.getUndoQuota());
  }

  @Test
  void moveRelocatesBoxAndRecordsTransition() {
    GameState state = TestFixtures.newState(4, 4, 2);
    Box box = TestFixtures.box(1);
    state.getEntities().put(TestFixtures.pos(0, 2), box);
    state.getEntities().put(TestFixtures.pos(0, 1), Pa22Factory.eINSTANCE.createEmpty());
    state.getDestinations().add(TestFixtures.pos(3, 3));

    state.move(TestFixtures.pos(0, 2), TestFixtures.pos(0, 1));

    assertSame(box, TestFixtures.at(state, 0, 1));
    assertTrue(TestFixtures.at(state, 0, 2) instanceof Empty);
    assertEquals(TestFixtures.pos(0, 1),
        state.getCurrentTransition().getMoves().get(TestFixtures.pos(0, 2)));
    assertEquals(2, state.getUndoQuota());
    assertEquals(1, state.getDestinations().size());
  }

  @Test
  void checkpointStoresNonEmptyTransitionInHistoryAndClearsCurrentTransition() {
    GameState state = TestFixtures.newState(3, 3, 5);
    GameStateTransition transition = Pa22Factory.eINSTANCE.createGameStateTransition();
    transition.add(TestFixtures.pos(0, 0), TestFixtures.pos(1, 0));
    state.setCurrentTransition(transition);
    state.getEntities().put(TestFixtures.pos(1, 0), TestFixtures.player(0));
    state.getDestinations().add(TestFixtures.pos(2, 2));

    state.checkpoint();

    assertEquals(1, state.getHistory().size());
    assertSame(transition, state.getHistory().peek());
    assertNotNull(state.getCurrentTransition());
    assertTrue(TestFixtures.movesEmpty(state.getCurrentTransition()));
    assertNotNull(TestFixtures.at(state, 1, 0));
    assertEquals(1, state.getDestinations().size());
    assertEquals(5, state.getUndoQuota());
  }

  @Test
  void checkpointWithEmptyTransitionChangesNothing() {
    GameState state = TestFixtures.newState(3, 3, 1);
    GameStateTransition before = state.getCurrentTransition();

    state.checkpoint();

    assertTrue(state.getHistory().isEmpty());
    assertSame(before, state.getCurrentTransition());
    assertTrue(TestFixtures.transitionEmpty(state));
    assertEquals(1, state.getUndoQuota());
  }

  @Test
  void repeatedCheckpointAfterEmptyTransitionDoesNotGrowHistory() {
    GameState state = TestFixtures.newState(3, 3, 1);
    GameStateTransition transition = Pa22Factory.eINSTANCE.createGameStateTransition();
    transition.add(TestFixtures.pos(0, 0), TestFixtures.pos(0, 1));
    state.setCurrentTransition(transition);

    state.checkpoint();
    state.checkpoint();

    assertEquals(1, state.getHistory().size());
    assertTrue(TestFixtures.transitionEmpty(state));
  }

  @Test
  void undoWithEmptyHistoryAndEmptyTransitionChangesNothing() {
    GameState state = TestFixtures.newState(3, 3, 0);
    Player player = TestFixtures.player(0);
    state.getEntities().put(TestFixtures.pos(1, 1), player);

    state.undo();

    assertSame(player, TestFixtures.at(state, 1, 1));
    assertTrue(state.getHistory().isEmpty());
    assertTrue(TestFixtures.transitionEmpty(state));
    assertEquals(0, state.getUndoQuota());
  }

  @Test
  void undoWithEmptyHistoryRevertsUncheckpointedMovesWithoutChangingQuota() {
    GameState state = TestFixtures.newState(3, 3, 2);
    Player player = TestFixtures.player(0);
    state.getEntities().put(TestFixtures.pos(0, 0), player);
    state.getEntities().put(TestFixtures.pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());
    GameStateTransition transition = Pa22Factory.eINSTANCE.createGameStateTransition();
    transition.add(TestFixtures.pos(0, 0), TestFixtures.pos(1, 0));
    state.setCurrentTransition(transition);
    state.getEntities().put(TestFixtures.pos(0, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getEntities().put(TestFixtures.pos(1, 0), player);

    state.undo();

    assertSame(player, TestFixtures.at(state, 0, 0));
    assertTrue(TestFixtures.at(state, 1, 0) instanceof Empty);
    assertTrue(state.getHistory().isEmpty());
    assertTrue(TestFixtures.transitionEmpty(state));
    assertEquals(2, state.getUndoQuota());
  }

  @Test
  void undoWithCheckpointRevertsPushAndDecrementsFiniteQuota() {
    GameState state = TestFixtures.newState(5, 3, 2);
    Player player = TestFixtures.player(0);
    Box box = TestFixtures.box(0);
    state.getEntities().put(TestFixtures.pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getEntities().put(TestFixtures.pos(2, 0), player);
    state.getEntities().put(TestFixtures.pos(3, 0), box);
    GameStateTransition checkpoint = Pa22Factory.eINSTANCE.createGameStateTransition();
    checkpoint.add(TestFixtures.pos(2, 0), TestFixtures.pos(3, 0));
    checkpoint.add(TestFixtures.pos(1, 0), TestFixtures.pos(2, 0));
    state.getHistory().push(checkpoint);
    state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());

    state.undo();

    assertSame(player, TestFixtures.at(state, 1, 0));
    assertSame(box, TestFixtures.at(state, 2, 0));
    assertTrue(TestFixtures.at(state, 3, 0) instanceof Empty);
    assertEquals(1, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
    assertTrue(TestFixtures.transitionEmpty(state));
  }

  @Test
  void undoWithUnlimitedQuotaKeepsMinusOne() {
    GameState state = TestFixtures.newState(5, 3, -1);
    Player player = TestFixtures.player(0);
    Box box = TestFixtures.box(0);
    state.getEntities().put(TestFixtures.pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getEntities().put(TestFixtures.pos(2, 0), player);
    state.getEntities().put(TestFixtures.pos(3, 0), box);
    GameStateTransition checkpoint = Pa22Factory.eINSTANCE.createGameStateTransition();
    checkpoint.add(TestFixtures.pos(2, 0), TestFixtures.pos(3, 0));
    checkpoint.add(TestFixtures.pos(1, 0), TestFixtures.pos(2, 0));
    state.getHistory().push(checkpoint);
    state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());

    state.undo();

    assertSame(player, TestFixtures.at(state, 1, 0));
    assertSame(box, TestFixtures.at(state, 2, 0));
    assertTrue(TestFixtures.at(state, 3, 0) instanceof Empty);
    assertTrue(state.getHistory().isEmpty());
    assertEquals(-1, state.getUndoQuota());
  }

  @Test
  void undoAtomicallyRevertsUncheckpointedMoveAndCheckpoint() {
    GameState state = TestFixtures.newState(6, 5, 3);
    Player player = TestFixtures.player(0);
    Box box = TestFixtures.box(0);
    state.getEntities().put(TestFixtures.pos(1, 1), Pa22Factory.eINSTANCE.createEmpty());
    state.getEntities().put(TestFixtures.pos(2, 1), Pa22Factory.eINSTANCE.createEmpty());
    state.getEntities().put(TestFixtures.pos(3, 1), box);
    state.getEntities().put(TestFixtures.pos(2, 2), player);
    GameStateTransition checkpoint = Pa22Factory.eINSTANCE.createGameStateTransition();
    checkpoint.add(TestFixtures.pos(2, 1), TestFixtures.pos(3, 1));
    checkpoint.add(TestFixtures.pos(1, 1), TestFixtures.pos(2, 1));
    state.getHistory().push(checkpoint);
    GameStateTransition current = Pa22Factory.eINSTANCE.createGameStateTransition();
    current.add(TestFixtures.pos(2, 1), TestFixtures.pos(2, 2));
    state.setCurrentTransition(current);

    state.undo();

    assertSame(player, TestFixtures.at(state, 1, 1));
    assertSame(box, TestFixtures.at(state, 2, 1));
    assertTrue(TestFixtures.at(state, 3, 1) instanceof Empty);
    assertTrue(TestFixtures.at(state, 2, 2) instanceof Empty);
    assertEquals(2, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
    assertTrue(TestFixtures.transitionEmpty(state));
  }

  @Test
  void undoKeepsPositiveQuotaWhenNoMovesOrCheckpointsExist() {
    GameState state = TestFixtures.newState(3, 3, 4);

    state.undo();

    assertEquals(4, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
    assertTrue(TestFixtures.transitionEmpty(state));
  }

  @Test
  void isWinTrueWhenEveryDestinationContainsBox() {
    GameState state = TestFixtures.newState(4, 2, 0);
    state.getDestinations().add(TestFixtures.pos(1, 1));
    state.getDestinations().add(TestFixtures.pos(2, 1));
    state.getEntities().put(TestFixtures.pos(1, 1), TestFixtures.box(0));
    state.getEntities().put(TestFixtures.pos(2, 1), TestFixtures.box(4));

    assertTrue(state.isWin());
    assertEquals(2, state.getEntities().size());
  }

  @Test
  void isWinFalseWhenAnyDestinationIsEmptyOrPlayer() {
    GameState state = TestFixtures.newState(4, 2, 0);
    state.getDestinations().add(TestFixtures.pos(1, 1));
    state.getDestinations().add(TestFixtures.pos(2, 1));
    state.getEntities().put(TestFixtures.pos(1, 1), TestFixtures.box(0));
    state.getEntities().put(TestFixtures.pos(2, 1), Pa22Factory.eINSTANCE.createEmpty());

    assertFalse(state.isWin());

    state.getEntities().put(TestFixtures.pos(2, 1), TestFixtures.player(0));
    assertFalse(state.isWin());
  }

  @Test
  void isWinIgnoresBoxesNotOnDestinations() {
    GameState state = TestFixtures.newState(4, 2, 0);
    state.getDestinations().add(TestFixtures.pos(1, 1));
    state.getEntities().put(TestFixtures.pos(1, 1), TestFixtures.box(0));
    state.getEntities().put(TestFixtures.pos(3, 1), TestFixtures.box(1));

    assertTrue(state.isWin());
  }

  @Test
  void getPlayerPositionByIdFindsMatchingPlayer() {
    GameState state = TestFixtures.newState(5, 5, 0);
    state.getEntities().put(TestFixtures.pos(1, 1), TestFixtures.player(0));
    state.getEntities().put(TestFixtures.pos(3, 4), TestFixtures.player(2));
    state.getEntities().put(TestFixtures.pos(2, 2), TestFixtures.box(0));

    assertEquals(TestFixtures.pos(1, 1), state.getPlayerPositionById(0));
    assertEquals(TestFixtures.pos(3, 4), state.getPlayerPositionById(2));
  }

  @Test
  void getPlayerPositionByIdReturnsNullForAbsentId() {
    GameState state = TestFixtures.newState(5, 5, 0);
    state.getEntities().put(TestFixtures.pos(1, 1), TestFixtures.player(0));

    assertNull(state.getPlayerPositionById(1));
    assertNull(state.getPlayerPositionById(-1));
    assertNull(state.getPlayerPositionById(99));
    assertEquals(1, state.getEntities().size());
  }

  @Test
  void getAllPlayerPositionsReturnsPlayersInRowMajorOrder() {
    GameState state = TestFixtures.newState(4, 4, 0);
    state.getEntities().put(TestFixtures.pos(1, 2), TestFixtures.player(2));
    state.getEntities().put(TestFixtures.pos(2, 0), TestFixtures.player(1));
    state.getEntities().put(TestFixtures.pos(0, 0), TestFixtures.player(0));
    state.getEntities().put(TestFixtures.pos(3, 1), TestFixtures.box(0));
    state.getEntities().put(TestFixtures.pos(2, 2), Pa22Factory.eINSTANCE.createWall());

    EList<Position> positions = state.getAllPlayerPositions();

    assertEquals(3, positions.size());
    assertEquals(TestFixtures.pos(0, 0), positions.get(0));
    assertEquals(TestFixtures.pos(2, 0), positions.get(1));
    assertEquals(TestFixtures.pos(1, 2), positions.get(2));
    assertEquals(3, new HashSet<>(positions).size());
  }

  @Test
  void getAllPlayerPositionsReturnsEmptyListWhenNoPlayersExist() {
    GameState state = TestFixtures.newState(3, 3, 0);
    state.getEntities().put(TestFixtures.pos(0, 0), Pa22Factory.eINSTANCE.createWall());
    state.getEntities().put(TestFixtures.pos(1, 1), TestFixtures.box(0));

    List<Position> positions = state.getAllPlayerPositions();

    assertTrue(positions.isEmpty());
  }

  @Test
  void getEntityReturnsStoredEntityIncludingEmpty() {
    GameState state = TestFixtures.newState(4, 4, 0);
    Player player = TestFixtures.player(0);
    Box box = TestFixtures.box(1);
    Empty empty = Pa22Factory.eINSTANCE.createEmpty();
    Wall wall = Pa22Factory.eINSTANCE.createWall();
    state.getEntities().put(TestFixtures.pos(0, 0), wall);
    state.getEntities().put(TestFixtures.pos(1, 1), player);
    state.getEntities().put(TestFixtures.pos(2, 1), box);
    state.getEntities().put(TestFixtures.pos(3, 1), empty);

    assertSame(wall, state.getEntity(TestFixtures.pos(0, 0)));
    assertSame(player, state.getEntity(TestFixtures.pos(1, 1)));
    assertSame(box, state.getEntity(TestFixtures.pos(2, 1)));
    assertSame(empty, state.getEntity(TestFixtures.pos(3, 1)));
    assertEquals(4, state.getEntities().size());
  }

  @Test
  void getEntityReturnsNullForAbsentOrOutOfBoundsPosition() {
    GameState state = TestFixtures.newState(4, 4, 0);
    state.getEntities().put(TestFixtures.pos(0, 0), Pa22Factory.eINSTANCE.createWall());

    assertNull(state.getEntity(TestFixtures.pos(3, 3)));
    assertNull(state.getEntity(TestFixtures.pos(-1, 0)));
    assertNull(state.getEntity(TestFixtures.pos(4, 0)));
    assertNull(state.getEntity(TestFixtures.pos(0, 4)));
    assertEquals(1, state.getEntities().size());
  }
}
