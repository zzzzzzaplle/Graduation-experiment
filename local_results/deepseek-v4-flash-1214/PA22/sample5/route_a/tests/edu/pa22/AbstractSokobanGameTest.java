package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

class AbstractSokobanGameTest {
  private static final String STEP_MAP = "0\n######\n#A.@a#\n######";
  private static final String PUSH_MAP = "0\n######\n#Aa.@#\n######";
  private static final String WIN_MAP = "0\n#####\n#Aa@#\n#####";
  private static final String WRONG_OWNER_MAP = "-1\n#######\n#.Ba.A#\n#b@@..#\n#######";
  private static final String BLOCKED_PUSH_MAP = "0\n######\n#Aa#.#\n#...@#\n######";
  private static final String OTHER_PLAYER_MAP = "-1\n#######\n#ABa.b#\n#..@@.#\n#######";

  private void assertFailedWithoutStateChange(GameState state, TerminalSokobanGame game, Action action) {
    Map<Position, Entity> entities = new HashMap<>(state.getEntities());
    GameStateTransition transition = state.getCurrentTransition();
    Map<Position, Position> moves = TestFixtures.movesSnapshot(state);
    int historySize = state.getHistory().size();
    int quota = state.getUndoQuota();
    boolean exit = game.isIsExitSpecified();

    ActionResult result = game.processAction(action);

    assertTrue(result instanceof Failed);
    assertSame(action, result.getAction());
    String reason = ((Failed) result).getReason();
    assertNotNull(reason);
    assertFalse(reason.isEmpty());
    assertEquals(entities, state.getEntities());
    assertSame(transition, state.getCurrentTransition());
    assertEquals(moves, TestFixtures.movesSnapshot(state));
    assertEquals(historySize, state.getHistory().size());
    assertEquals(quota, state.getUndoQuota());
    assertEquals(exit, game.isIsExitSpecified());
  }

  @Test
  void shouldStopFalseWhenNotExitedAndNotWinning() {
    GameState state = TestFixtures.stateFromMap(STEP_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);

    assertFalse(game.isIsExitSpecified());
    assertFalse(state.isWin());
    assertFalse(game.shouldStop());
  }

  @Test
  void shouldStopTrueWhenExitSpecified() {
    GameState state = TestFixtures.stateFromMap(STEP_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);
    game.setIsExitSpecified(true);

    assertTrue(game.shouldStop());
    assertFalse(state.isWin());
    assertTrue(game.isIsExitSpecified());
  }

  @Test
  void shouldStopTrueWhenStateIsWinning() {
    GameState state = TestFixtures.newState(3, 3, 0);
    state.getDestinations().add(TestFixtures.pos(1, 1));
    state.getEntities().put(TestFixtures.pos(1, 1), TestFixtures.box(0));
    TerminalSokobanGame game = TestFixtures.gameFor(state);

    assertTrue(state.isWin());
    assertFalse(game.isIsExitSpecified());
    assertTrue(game.shouldStop());
    assertFalse(game.isIsExitSpecified());
    assertEquals(1, state.getEntities().size());
  }

  @Test
  void processInvalidInputFailsWithReasonAndDoesNotChangeState() {
    GameState state = TestFixtures.stateFromMap(STEP_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);
    InvalidInput invalid = Pa22Factory.eINSTANCE.createInvalidInput();
    invalid.setInitiator(-1);
    invalid.setMessage(StringResources.INVALID_INPUT_MESSAGE);

    ActionResult result = game.processAction(invalid);

    assertTrue(result instanceof Failed);
    assertSame(invalid, result.getAction());
    String reason = ((Failed) result).getReason();
    assertNotNull(reason);
    assertFalse(reason.isEmpty());
    assertFalse(game.isIsExitSpecified());
    assertTrue(state.getHistory().isEmpty());
    assertEquals(0, state.getUndoQuota());
  }

  @Test
  void processExitSucceedsAndSetsExitFlag() {
    GameState state = TestFixtures.stateFromMap(STEP_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);
    Map<Position, Entity> entities = new HashMap<>(state.getEntities());
    Exit exit = TestFixtures.exitAction();

    ActionResult result = game.processAction(exit);

    assertTrue(result instanceof Success);
    assertSame(exit, result.getAction());
    assertTrue(game.isIsExitSpecified());
    assertTrue(game.shouldStop());
    assertEquals(entities, state.getEntities());
    assertTrue(state.getHistory().isEmpty());
    assertTrue(TestFixtures.transitionEmpty(state));
    assertEquals(0, state.getUndoQuota());
  }

  @Test
  void processPlainMoveSucceedsWithoutCreatingCheckpoint() {
    GameState state = TestFixtures.stateFromMap(STEP_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);
    Right action = TestFixtures.rightMove(0);

    ActionResult result = game.processAction(action);

    assertTrue(result instanceof Success);
    assertSame(action, result.getAction());
    assertTrue(TestFixtures.at(state, 2, 1) instanceof Player);
    assertTrue(TestFixtures.at(state, 1, 1) instanceof Empty);
    assertTrue(TestFixtures.at(state, 4, 1) instanceof Box);
    assertEquals(1, state.getCurrentTransition().getMoves().size());
    assertEquals(TestFixtures.pos(2, 1),
        state.getCurrentTransition().getMoves().get(TestFixtures.pos(1, 1)));
    assertTrue(state.getHistory().isEmpty());
    assertEquals(0, state.getUndoQuota());
    assertFalse(game.isIsExitSpecified());
    assertFalse(state.isWin());
  }

  @Test
  void processPushSucceedsWithTwoMovesAndOneCheckpoint() {
    GameState state = TestFixtures.stateFromMap(PUSH_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);
    Right action = TestFixtures.rightMove(0);

    ActionResult result = game.processAction(action);

    assertTrue(result instanceof Success);
    assertSame(action, result.getAction());
    assertTrue(TestFixtures.at(state, 3, 1) instanceof Box);
    assertTrue(TestFixtures.at(state, 2, 1) instanceof Player);
    assertTrue(TestFixtures.at(state, 1, 1) instanceof Empty);
    assertEquals(1, state.getHistory().size());
    assertTrue(TestFixtures.transitionEmpty(state));
    Map<Position, Position> checkpointMoves = state.getHistory().peek().getMoves();
    assertEquals(2, checkpointMoves.size());
    assertEquals(TestFixtures.pos(3, 1), checkpointMoves.get(TestFixtures.pos(2, 1)));
    assertEquals(TestFixtures.pos(2, 1), checkpointMoves.get(TestFixtures.pos(1, 1)));
    assertEquals(0, state.getUndoQuota());
    assertFalse(game.isIsExitSpecified());
    assertFalse(state.isWin());
  }

  @Test
  void processPushOntoDestinationMakesStateWinButDoesNotSetExitFlag() {
    GameState state = TestFixtures.stateFromMap(WIN_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);

    ActionResult result = game.processAction(TestFixtures.rightMove(0));

    assertTrue(result instanceof Success);
    assertTrue(TestFixtures.at(state, 3, 1) instanceof Box);
    assertTrue(state.isWin());
    assertFalse(game.isIsExitSpecified());
    assertTrue(game.shouldStop());
    assertEquals(1, state.getHistory().size());
  }

  @Test
  void processMoveByAbsentPlayerFailsWithoutStateChange() {
    GameState state = TestFixtures.stateFromMap(STEP_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);

    assertFailedWithoutStateChange(state, game, TestFixtures.rightMove(9));
    assertFalse(state.isWin());
  }

  @Test
  void processMoveIntoWallFailsWithoutStateChange() {
    GameState state = TestFixtures.stateFromMap(STEP_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);

    assertFailedWithoutStateChange(state, game, TestFixtures.upMove(0));
    assertTrue(TestFixtures.at(state, 1, 1) instanceof Player);
  }

  @Test
  void processPushBlockedByWallFailsWithoutStateChange() {
    GameState state = TestFixtures.stateFromMap(BLOCKED_PUSH_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);

    assertFailedWithoutStateChange(state, game, TestFixtures.rightMove(0));
    assertTrue(TestFixtures.at(state, 2, 1) instanceof Box);
    assertTrue(TestFixtures.at(state, 1, 1) instanceof Player);
  }

  @Test
  void processPushOfOtherPlayersBoxFailsWithoutStateChange() {
    GameState state = TestFixtures.stateFromMap(WRONG_OWNER_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);

    assertFailedWithoutStateChange(state, game, TestFixtures.rightMove(1));
    assertTrue(TestFixtures.at(state, 3, 1) instanceof Box);
    assertTrue(TestFixtures.at(state, 2, 1) instanceof Player);
  }

  @Test
  void processMoveIntoOtherPlayerFailsWithoutStateChange() {
    GameState state = TestFixtures.stateFromMap(OTHER_PLAYER_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);

    assertFailedWithoutStateChange(state, game, TestFixtures.leftMove(1));
    assertTrue(TestFixtures.at(state, 1, 1) instanceof Player);
    assertTrue(TestFixtures.at(state, 2, 1) instanceof Player);
  }

  @Test
  void processUndoWithZeroQuotaFailsWithoutStateChange() {
    GameState state = TestFixtures.stateFromMap(STEP_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);

    assertFailedWithoutStateChange(state, game, TestFixtures.undoAction(0));
  }

  @Test
  void processUndoWithPositiveQuotaRevertsUncheckpointedMoveAndKeepsQuota() {
    GameState state = TestFixtures.stateFromMap("2\n######\n#A.@a#\n######");
    TerminalSokobanGame game = TestFixtures.gameFor(state);
    ActionResult moveResult = game.processAction(TestFixtures.rightMove(0));
    assertTrue(moveResult instanceof Success);
    assertEquals(2, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());

    Undo undo = TestFixtures.undoAction(0);
    ActionResult result = game.processAction(undo);

    assertTrue(result instanceof Success);
    assertSame(undo, result.getAction());
    assertTrue(TestFixtures.at(state, 1, 1) instanceof Player);
    assertTrue(TestFixtures.at(state, 2, 1) instanceof Empty);
    assertTrue(TestFixtures.transitionEmpty(state));
    assertTrue(state.getHistory().isEmpty());
    assertEquals(2, state.getUndoQuota());
    assertFalse(game.isIsExitSpecified());
  }

  @Test
  void processUndoWithCheckpointDecrementsFiniteQuotaAndRevertsPush() {
    GameState state = TestFixtures.stateFromMap("2\n######\n#Aa.@#\n######");
    TerminalSokobanGame game = TestFixtures.gameFor(state);
    ActionResult moveResult = game.processAction(TestFixtures.rightMove(0));
    assertTrue(moveResult instanceof Success);
    assertEquals(1, state.getHistory().size());
    assertEquals(2, state.getUndoQuota());

    Undo undo = TestFixtures.undoAction(0);
    ActionResult result = game.processAction(undo);

    assertTrue(result instanceof Success);
    assertSame(undo, result.getAction());
    assertTrue(TestFixtures.at(state, 1, 1) instanceof Player);
    assertTrue(TestFixtures.at(state, 2, 1) instanceof Box);
    assertTrue(TestFixtures.at(state, 3, 1) instanceof Empty);
    assertTrue(state.getHistory().isEmpty());
    assertTrue(TestFixtures.transitionEmpty(state));
    assertEquals(1, state.getUndoQuota());
    assertFalse(game.isIsExitSpecified());
  }

  @Test
  void processUndoWithUnlimitedQuotaKeepsMinusOne() {
    GameState state = TestFixtures.stateFromMap("-1\n######\n#Aa.@#\n######");
    TerminalSokobanGame game = TestFixtures.gameFor(state);
    assertTrue(game.processAction(TestFixtures.rightMove(0)) instanceof Success);
    assertEquals(-1, state.getUndoQuota());

    ActionResult result = game.processAction(TestFixtures.undoAction(0));

    assertTrue(result instanceof Success);
    assertTrue(TestFixtures.at(state, 1, 1) instanceof Player);
    assertTrue(TestFixtures.at(state, 2, 1) instanceof Box);
    assertTrue(state.getHistory().isEmpty());
    assertEquals(-1, state.getUndoQuota());
  }

  @Test
  void processUndoWithPositiveQuotaAndNoMovesSucceedsWithoutChanges() {
    GameState state = TestFixtures.stateFromMap("1\n######\n#A.@a#\n######");
    TerminalSokobanGame game = TestFixtures.gameFor(state);
    Map<Position, Entity> entities = new HashMap<>(state.getEntities());

    ActionResult result = game.processAction(TestFixtures.undoAction(0));

    assertTrue(result instanceof Success);
    assertEquals(entities, state.getEntities());
    assertTrue(state.getHistory().isEmpty());
    assertTrue(TestFixtures.transitionEmpty(state));
    assertEquals(1, state.getUndoQuota());
    assertFalse(game.isIsExitSpecified());
  }
}
