package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CheckpointAndUndoTest {

  private GameState pushableState(int quota) {
    GameState state = TestFixtures.state(5, 5, quota);
    TestFixtures.put(state, TestFixtures.pos(1, 1), TestFixtures.box(0));
    TestFixtures.put(state, TestFixtures.pos(2, 1), TestFixtures.empty());
    TestFixtures.put(state, TestFixtures.pos(1, 3), TestFixtures.player(0));
    TestFixtures.put(state, TestFixtures.pos(2, 3), TestFixtures.empty());
    return state;
  }

  // 04_checkpoint_and_undo-01
  @Test
  void testCheckpointAndUndoWithFiniteQuota() {
    GameState state = pushableState(2);
    Position boxFrom = TestFixtures.pos(1, 1);
    Position boxTo = TestFixtures.pos(2, 1);
    Position playerFrom = TestFixtures.pos(1, 3);
    Position playerTo = TestFixtures.pos(2, 3);

    state.move(boxFrom, boxTo);
    assertInstanceOf(Box.class, state.getEntity(boxTo));
    assertInstanceOf(Empty.class, state.getEntity(boxFrom));
    assertNotNull(state.getCurrentTransition().getMoves());
    assertEquals(1, state.getCurrentTransition().getMoves().size());

    state.move(playerFrom, playerTo);
    assertInstanceOf(Player.class, state.getEntity(playerTo));
    assertInstanceOf(Empty.class, state.getEntity(playerFrom));
    assertEquals(2, state.getCurrentTransition().getMoves().size());

    state.checkpoint();
    assertEquals(1, state.getHistory().size());
    assertTrue(TestFixtures.noMoves(state));
    assertEquals(2, state.getUndoQuota());

    state.undo();
    assertInstanceOf(Box.class, state.getEntity(boxFrom));
    assertInstanceOf(Player.class, state.getEntity(playerFrom));
    assertInstanceOf(Empty.class, state.getEntity(boxTo));
    assertInstanceOf(Empty.class, state.getEntity(playerTo));
    assertTrue(state.getHistory().isEmpty());
    assertTrue(TestFixtures.noMoves(state));
    assertEquals(1, state.getUndoQuota());
  }

  // 04_checkpoint_and_undo-02
  @Test
  void testCheckpointAndUndoWithUnlimitedQuota() {
    GameState state = pushableState(-1);
    Position boxFrom = TestFixtures.pos(1, 1);
    Position boxTo = TestFixtures.pos(2, 1);
    Position playerFrom = TestFixtures.pos(1, 3);
    Position playerTo = TestFixtures.pos(2, 3);

    state.move(boxFrom, boxTo);
    assertInstanceOf(Box.class, state.getEntity(boxTo));

    state.move(playerFrom, playerTo);
    assertInstanceOf(Player.class, state.getEntity(playerTo));

    state.checkpoint();
    assertEquals(1, state.getHistory().size());
    assertTrue(TestFixtures.noMoves(state));

    state.undo();
    assertInstanceOf(Box.class, state.getEntity(boxFrom));
    assertInstanceOf(Player.class, state.getEntity(playerFrom));
    assertEquals(-1, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
  }

  // 04_checkpoint_and_undo-03
  @Test
  void testUndoWithoutCheckpointKeepsQuota() {
    GameState state = TestFixtures.state(5, 5, 2);
    Position playerPosition = TestFixtures.pos(1, 1);
    Position boxPosition = TestFixtures.pos(2, 2);
    TestFixtures.put(state, playerPosition, TestFixtures.player(0));
    TestFixtures.put(state, boxPosition, TestFixtures.box(0));
    var before = TestFixtures.snapshot(state);

    state.undo();

    assertEquals(2, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
    assertTrue(TestFixtures.noMoves(state));
    assertEquals(before, state.getEntities());
  }

  // 04_checkpoint_and_undo-04
  @Test
  void testCheckpointWithEmptyTransitionDoesNothing() {
    GameState state = TestFixtures.state(5, 5, 2);
    Position playerPosition = TestFixtures.pos(1, 1);
    TestFixtures.put(state, playerPosition, TestFixtures.player(0));
    var before = TestFixtures.snapshot(state);
    int historyBefore = state.getHistory().size();

    state.checkpoint();

    assertEquals(historyBefore, state.getHistory().size());
    assertTrue(TestFixtures.noMoves(state));
    assertEquals(2, state.getUndoQuota());
    assertEquals(before, state.getEntities());
  }
}
