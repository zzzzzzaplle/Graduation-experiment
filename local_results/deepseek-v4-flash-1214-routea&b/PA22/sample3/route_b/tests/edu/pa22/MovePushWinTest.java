package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Stack;

import org.junit.jupiter.api.Test;

class MovePushWinTest
{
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

  private static Action right(final int initiator)
  {
    final Action action = Pa22Factory.eINSTANCE.createRight();
    action.setInitiator(initiator);
    return action;
  }

  private static boolean transitionEmpty(final GameStateTransition transition)
  {
    return transition == null || transition.getMoves() == null || transition.getMoves().isEmpty();
  }

  @Test
  void moveDirectionsComputeNextPositionsWithoutBoundaryCheck()
  {
    final Position origin = pos(3, 4);
    assertEquals(pos(3, 3), Pa22Factory.eINSTANCE.createUp().nextPosition(origin));
    assertEquals(pos(3, 5), Pa22Factory.eINSTANCE.createDown().nextPosition(origin));
    assertEquals(pos(2, 4), Pa22Factory.eINSTANCE.createLeft().nextPosition(origin));
    assertEquals(pos(4, 4), Pa22Factory.eINSTANCE.createRight().nextPosition(origin));

    final Position corner = pos(0, 0);
    assertEquals(pos(0, -1), Pa22Factory.eINSTANCE.createUp().nextPosition(corner));
    assertEquals(pos(-1, 0), Pa22Factory.eINSTANCE.createLeft().nextPosition(corner));
  }

  @Test
  void plainStepThenPushWinsAndRecordsCheckpoint()
  {
    final GameState state = stateFrom("2\n#######\n#A.a@.#\n#######\n");
    final TerminalSokobanGame game = gameFor(state);

    final Action step = right(0);
    final ActionResult stepResult = game.processAction(step);
    assertTrue(stepResult instanceof Success);
    assertSame(step, stepResult.getAction());

    assertTrue(state.getEntity(pos(2, 1)) instanceof Player);
    assertEquals(0, ((Player) state.getEntity(pos(2, 1))).getId());
    assertTrue(state.getEntity(pos(1, 1)) instanceof Empty);
    assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
    assertTrue(state.getHistory().isEmpty());
    assertNotNull(state.getCurrentTransition());
    assertFalse(transitionEmpty(state.getCurrentTransition()));
    assertEquals(2, state.getUndoQuota());
    assertFalse(state.isWin());
    assertFalse(game.shouldStop());

    final Action push = right(0);
    final ActionResult pushResult = game.processAction(push);
    assertTrue(pushResult instanceof Success);
    assertSame(push, pushResult.getAction());

    assertTrue(state.getEntity(pos(4, 1)) instanceof Box);
    assertTrue(state.getEntity(pos(3, 1)) instanceof Player);
    assertTrue(state.getEntity(pos(2, 1)) instanceof Empty);
    assertEquals(1, state.getHistory().size());
    assertTrue(transitionEmpty(state.getCurrentTransition()));
    assertEquals(2, state.getUndoQuota());
    assertTrue(state.isWin());
    assertTrue(game.shouldStop());
  }

  @Test
  void pushBlockedByWallFailsWithoutChangingState()
  {
    final GameState state = stateFrom("1\n#######\n#Aa#.@#\n#######\n");
    final TerminalSokobanGame game = gameFor(state);
    final Action action = right(0);

    final ActionResult result = game.processAction(action);
    assertTrue(result instanceof Failed);
    assertSame(action, result.getAction());
    assertNotNull(((Failed) result).getReason());
    assertFalse(((Failed) result).getReason().isBlank());

    assertTrue(state.getEntity(pos(1, 1)) instanceof Player);
    assertTrue(state.getEntity(pos(2, 1)) instanceof Box);
    assertTrue(state.getHistory().isEmpty());
    assertTrue(transitionEmpty(state.getCurrentTransition()));
    assertEquals(1, state.getUndoQuota());
    assertFalse(state.isWin());
    assertFalse(game.shouldStop());
  }

  @Test
  void playerCannotPushAnotherPlayersBox()
  {
    final GameState state = stateFrom("1\n#########\n#Aba.@B@#\n#########\n");
    final TerminalSokobanGame game = gameFor(state);
    assertTrue(state.getEntity(pos(2, 1)) instanceof Box);
    assertEquals(1, ((Box) state.getEntity(pos(2, 1))).getPlayerId());

    final Action action = right(0);
    final ActionResult result = game.processAction(action);
    assertTrue(result instanceof Failed);
    assertNotNull(((Failed) result).getReason());
    assertFalse(((Failed) result).getReason().isBlank());

    assertTrue(state.getEntity(pos(1, 1)) instanceof Player);
    assertTrue(state.getEntity(pos(2, 1)) instanceof Box);
    assertTrue(state.getHistory().isEmpty());
    assertTrue(transitionEmpty(state.getCurrentTransition()));
    assertFalse(game.shouldStop());
  }
}
