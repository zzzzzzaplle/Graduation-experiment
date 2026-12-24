package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Stack;

import org.junit.jupiter.api.Test;

class UndoHistoryTest
{
  private static final String MAP_FINITE_2 = "2\n#########\n#A.a..@.#\n#########\n";
  private static final String MAP_FINITE_1 = "1\n#########\n#A.a..@.#\n#########\n";
  private static final String MAP_UNLIMITED = "-1\n#########\n#A.a..@.#\n#########\n";
  private static final String MAP_FINITE_5 = "5\n#########\n#A.a..@.#\n#########\n";

  private static Position pos(final int x, final int y)
  {
    final Position p = Pa22Factory.eINSTANCE.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  private static GameState stateFrom(final String mapText)
  {
    final GameMap map = Pa22Factory.eINSTANCE.createPA22Helper().parseGameMap(mapText);
    final GameState state = Pa22Factory.eINSTANCE.createGameState();
    state.setUndoQuota(map.getUndoLimit());
    state.setBoardWidth(map.getMaxWidth());
    state.setBoardHeight(map.getMaxHeight());
    state.getDestinations().addAll(map.getDestinations());
    state.setEntities(new HashMap<Position, Entity>(map.getMap()));
    state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
    state.setHistory(new Stack<GameStateTransition>());
    return state;
  }

  private static TerminalSokobanGame gameFor(final GameState state)
  {
    final TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
    game.setState(state);
    return game;
  }

  private static Action action(final String className, final int initiator)
  {
    final Action a;
    if ("Right".equals(className))
    {
      a = Pa22Factory.eINSTANCE.createRight();
    }
    else
    {
      a = Pa22Factory.eINSTANCE.createUndo();
    }
    a.setInitiator(initiator);
    return a;
  }

  private static boolean transitionEmpty(final GameStateTransition transition)
  {
    return transition == null || transition.getMoves() == null || transition.getMoves().isEmpty();
  }

  @Test
  void directMoveCheckpointUndoRestoresAllEntitiesAtomically()
  {
    final GameState state = stateFrom(MAP_FINITE_2);
    final Position p1 = pos(1, 1);
    final Position p2 = pos(2, 1);
    final Position b3 = pos(3, 1);
    final Position b4 = pos(4, 1);

    state.move(p1, p2);
    assertTrue(state.getEntity(p2) instanceof Player);
    assertTrue(state.getEntity(p1) instanceof Empty);
    assertNotNull(state.getCurrentTransition());
    assertEquals(p2, state.getCurrentTransition().getMoves().get(p1));
    assertEquals(0, state.getHistory().size());

    state.move(b3, b4);
    assertTrue(state.getEntity(b4) instanceof Box);
    assertTrue(state.getEntity(b3) instanceof Empty);

    state.move(p2, b3);
    assertTrue(state.getEntity(b3) instanceof Player);
    assertTrue(state.getEntity(p2) instanceof Empty);
    assertEquals(0, state.getHistory().size());

    state.checkpoint();
    assertEquals(1, state.getHistory().size());
    assertTrue(transitionEmpty(state.getCurrentTransition()));
    assertEquals(2, state.getUndoQuota());
    assertTrue(state.getEntity(p1) instanceof Empty);
    assertTrue(state.getEntity(b4) instanceof Box);

    state.undo();
    assertTrue(state.getEntity(p1) instanceof Player);
    assertTrue(state.getEntity(b3) instanceof Box);
    assertTrue(state.getEntity(p2) instanceof Empty);
    assertTrue(state.getEntity(b4) instanceof Empty);
    assertEquals(0, state.getHistory().size());
    assertEquals(1, state.getUndoQuota());
    assertTrue(transitionEmpty(state.getCurrentTransition()));
  }

  @Test
  void checkpointWithEmptyTransitionChangesNothing()
  {
    final GameState state = stateFrom(MAP_FINITE_2);
    state.checkpoint();
    assertEquals(0, state.getHistory().size());
    assertTrue(transitionEmpty(state.getCurrentTransition()));
    assertTrue(state.getEntity(pos(1, 1)) instanceof Player);
    assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
    assertEquals(2, state.getUndoQuota());
  }

  @Test
  void plainMoveUndoWithoutCheckpointDoesNotDecrementQuota()
  {
    final GameState state = stateFrom(MAP_FINITE_5);
    final TerminalSokobanGame game = gameFor(state);

    assertTrue(game.processAction(action("Right", 0)) instanceof Success);
    assertTrue(state.getEntity(pos(2, 1)) instanceof Player);
    assertTrue(state.getHistory().isEmpty());
    assertEquals(5, state.getUndoQuota());

    final ActionResult firstUndo = game.processAction(action("Undo", 0));
    assertTrue(firstUndo instanceof Success);
    assertTrue(state.getEntity(pos(1, 1)) instanceof Player);
    assertTrue(state.getEntity(pos(2, 1)) instanceof Empty);
    assertEquals(0, state.getHistory().size());
    assertEquals(5, state.getUndoQuota());
    assertTrue(transitionEmpty(state.getCurrentTransition()));

    final ActionResult secondUndo = game.processAction(action("Undo", 0));
    assertTrue(secondUndo instanceof Success);
    assertTrue(state.getEntity(pos(1, 1)) instanceof Player);
    assertEquals(5, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  void undoAfterPushRewindsStepAndPushTogetherThenNoCheckpointUndoIsFree()
  {
    final GameState state = stateFrom(MAP_FINITE_2);
    final TerminalSokobanGame game = gameFor(state);

    assertTrue(game.processAction(action("Right", 0)) instanceof Success);
    assertTrue(game.processAction(action("Right", 0)) instanceof Success);
    assertTrue(state.getEntity(pos(3, 1)) instanceof Player);
    assertTrue(state.getEntity(pos(4, 1)) instanceof Box);
    assertEquals(1, state.getHistory().size());
    assertEquals(2, state.getUndoQuota());

    final ActionResult undo = game.processAction(action("Undo", 0));
    assertTrue(undo instanceof Success);
    assertTrue(state.getEntity(pos(1, 1)) instanceof Player);
    assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
    assertTrue(state.getEntity(pos(2, 1)) instanceof Empty);
    assertTrue(state.getEntity(pos(4, 1)) instanceof Empty);
    assertEquals(0, state.getHistory().size());
    assertEquals(1, state.getUndoQuota());
    assertTrue(transitionEmpty(state.getCurrentTransition()));

    final ActionResult freeUndo = game.processAction(action("Undo", 0));
    assertTrue(freeUndo instanceof Success);
    assertTrue(state.getEntity(pos(1, 1)) instanceof Player);
    assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
    assertEquals(1, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  void finiteQuotaExhaustionRejectsFurtherUndo()
  {
    final GameState state = stateFrom(MAP_FINITE_1);
    final TerminalSokobanGame game = gameFor(state);

    assertTrue(game.processAction(action("Right", 0)) instanceof Success);
    assertTrue(game.processAction(action("Right", 0)) instanceof Success);
    assertEquals(1, state.getHistory().size());

    final ActionResult undo = game.processAction(action("Undo", 0));
    assertTrue(undo instanceof Success);
    assertEquals(0, state.getUndoQuota());
    assertTrue(state.getEntity(pos(1, 1)) instanceof Player);
    assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
    assertEquals(0, state.getHistory().size());

    final Action rejected = action("Undo", 0);
    final ActionResult failed = game.processAction(rejected);
    assertTrue(failed instanceof Failed);
    assertSame(rejected, failed.getAction());
    assertNotNull(((Failed) failed).getReason());
    assertFalse(((Failed) failed).getReason().isBlank());

    assertEquals(0, state.getUndoQuota());
    assertTrue(state.getEntity(pos(1, 1)) instanceof Player);
    assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
    assertFalse(state.getEntity(pos(1, 1)) instanceof Empty);
  }

  @Test
  void unlimitedQuotaNeverChangesOnUndo()
  {
    final GameState state = stateFrom(MAP_UNLIMITED);
    final TerminalSokobanGame game = gameFor(state);

    assertTrue(game.processAction(action("Right", 0)) instanceof Success);
    assertTrue(game.processAction(action("Right", 0)) instanceof Success);
    assertEquals(1, state.getHistory().size());

    final ActionResult undo = game.processAction(action("Undo", 0));
    assertTrue(undo instanceof Success);
    assertEquals(-1, state.getUndoQuota());
    assertTrue(state.getEntity(pos(1, 1)) instanceof Player);
    assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
    assertEquals(0, state.getHistory().size());
  }
}
