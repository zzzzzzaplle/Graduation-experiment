package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ProcessActionMovesTest {

  private TerminalSokobanGame newGame(GameState state) {
    TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
    game.setState(state);
    return game;
  }

  // 08_process_action_moves-01
  @Test
  void testPushOwnedBoxIntoEmptyCell() {
    GameState state = TestFixtures.state(5, 5, 3);
    Position playerFrom = TestFixtures.pos(1, 1);
    Position boxFrom = TestFixtures.pos(2, 1);
    Position boxTo = TestFixtures.pos(3, 1);
    TestFixtures.put(state, playerFrom, TestFixtures.player(0));
    TestFixtures.put(state, boxFrom, TestFixtures.box(0));
    TestFixtures.put(state, boxTo, TestFixtures.empty());
    TerminalSokobanGame game = newGame(state);

    Right rightAction = Pa22Factory.eINSTANCE.createRight();
    rightAction.setInitiator(0);

    ActionResult result = game.processAction(rightAction);

    assertInstanceOf(Success.class, result);
    assertSame(rightAction, result.getAction());
    Entity movedBox = state.getEntity(boxTo);
    assertInstanceOf(Box.class, movedBox);
    assertEquals(0, ((Box) movedBox).getPlayerId());
    Entity movedPlayer = state.getEntity(boxFrom);
    assertInstanceOf(Player.class, movedPlayer);
    assertEquals(0, ((Player) movedPlayer).getId());
    assertInstanceOf(Empty.class, state.getEntity(playerFrom));
    assertEquals(1, state.getHistory().size());
    assertTrue(TestFixtures.noMoves(state));
    assertEquals(3, state.getUndoQuota());
  }

  // 08_process_action_moves-02
  @Test
  void testPlainStepUpIntoEmptyCell() {
    GameState state = TestFixtures.state(5, 5, 3);
    Position playerFrom = TestFixtures.pos(2, 2);
    Position playerTo = TestFixtures.pos(2, 1);
    TestFixtures.put(state, playerFrom, TestFixtures.player(0));
    TestFixtures.put(state, playerTo, TestFixtures.empty());
    TerminalSokobanGame game = newGame(state);
    int historyBefore = state.getHistory().size();

    Up upAction = Pa22Factory.eINSTANCE.createUp();
    upAction.setInitiator(0);
    assertEquals(0, upAction.getInitiator());

    ActionResult result = game.processAction(upAction);

    assertInstanceOf(Success.class, result);
    assertSame(upAction, result.getAction());
    Entity movedPlayer = state.getEntity(playerTo);
    assertInstanceOf(Player.class, movedPlayer);
    assertEquals(0, ((Player) movedPlayer).getId());
    assertInstanceOf(Empty.class, state.getEntity(playerFrom));
    assertEquals(historyBefore, state.getHistory().size());
    assertNotNull(state.getCurrentTransition().getMoves());
    assertEquals(1, state.getCurrentTransition().getMoves().size());
    assertEquals(playerTo, state.getCurrentTransition().getMoves().get(playerFrom));
    assertEquals(3, state.getUndoQuota());
  }

  // 08_process_action_moves-03
  @Test
  void testBlockedPushFailsWithoutChange() {
    GameState state = TestFixtures.state(5, 5, 3);
    Position playerPosition = TestFixtures.pos(1, 1);
    Position boxPosition = TestFixtures.pos(2, 1);
    Position wallPosition = TestFixtures.pos(3, 1);
    TestFixtures.put(state, playerPosition, TestFixtures.player(0));
    TestFixtures.put(state, boxPosition, TestFixtures.box(0));
    TestFixtures.put(state, wallPosition, TestFixtures.wall());
    TerminalSokobanGame game = newGame(state);
    int historyBefore = state.getHistory().size();

    Right blockedMove = Pa22Factory.eINSTANCE.createRight();
    blockedMove.setInitiator(0);

    ActionResult result = game.processAction(blockedMove);

    assertInstanceOf(Failed.class, result);
    String reason = ((Failed) result).getReason();
    assertNotNull(reason);
    assertFalse(reason.isEmpty());
    assertInstanceOf(Player.class, state.getEntity(playerPosition));
    assertInstanceOf(Box.class, state.getEntity(boxPosition));
    assertEquals(historyBefore, state.getHistory().size());
    assertTrue(TestFixtures.noMoves(state));
    assertEquals(3, state.getUndoQuota());
  }

  // 08_process_action_moves-04
  @Test
  void testMoveIntoWallFailsWithoutChange() {
    GameState state = TestFixtures.state(5, 5, 3);
    Position playerPosition = TestFixtures.pos(1, 1);
    Position wallPosition = TestFixtures.pos(2, 1);
    TestFixtures.put(state, playerPosition, TestFixtures.player(0));
    TestFixtures.put(state, wallPosition, TestFixtures.wall());
    TerminalSokobanGame game = newGame(state);
    int historyBefore = state.getHistory().size();

    Right moveAction = Pa22Factory.eINSTANCE.createRight();
    moveAction.setInitiator(0);

    ActionResult result = game.processAction(moveAction);

    assertInstanceOf(Failed.class, result);
    String reason = ((Failed) result).getReason();
    assertNotNull(reason);
    assertFalse(reason.isEmpty());
    assertSame(moveAction, result.getAction());
    assertInstanceOf(Player.class, state.getEntity(playerPosition));
    assertEquals(historyBefore, state.getHistory().size());
    assertTrue(TestFixtures.noMoves(state));
    assertEquals(3, state.getUndoQuota());
  }

  // 08_process_action_moves-05
  @Test
  void testMoveByMissingPlayerFailsWithoutChange() {
    GameState state = TestFixtures.state(5, 5, 3);
    Position playerPosition = TestFixtures.pos(1, 1);
    Position targetPosition = TestFixtures.pos(1, 0);
    TestFixtures.put(state, playerPosition, TestFixtures.player(1));
    TestFixtures.put(state, targetPosition, TestFixtures.empty());
    TerminalSokobanGame game = newGame(state);
    var before = TestFixtures.snapshot(state);
    int historyBefore = state.getHistory().size();

    Up moveAction = Pa22Factory.eINSTANCE.createUp();
    moveAction.setInitiator(0);

    ActionResult result = game.processAction(moveAction);

    assertInstanceOf(Failed.class, result);
    String reason = ((Failed) result).getReason();
    assertNotNull(reason);
    assertFalse(reason.isEmpty());
    assertEquals(before, state.getEntities());
    assertEquals(historyBefore, state.getHistory().size());
    assertTrue(TestFixtures.noMoves(state));
    assertEquals(3, state.getUndoQuota());
  }
}
