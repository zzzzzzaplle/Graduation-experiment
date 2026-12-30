package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Stack;

import org.junit.jupiter.api.Test;

public class AbstractSokobanGameTest
{
  private final Pa22Factory factory = Pa22Factory.eINSTANCE;

  private Position position(int x, int y)
  {
    Position p = factory.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  private Player player(int id)
  {
    Player p = factory.createPlayer();
    p.setId(id);
    return p;
  }

  private Box box(int playerId)
  {
    Box b = factory.createBox();
    b.setPlayerId(playerId);
    return b;
  }

  private GameState newState()
  {
    GameState state = factory.createGameState();
    state.setEntities(new HashMap<Position, Entity>());
    state.setHistory(new Stack<GameStateTransition>());
    state.setCurrentTransition(factory.createGameStateTransition());
    state.setUndoQuota(-1);
    state.setBoardWidth(6);
    state.setBoardHeight(6);
    return state;
  }

  private TerminalSokobanGame newGame(GameState state)
  {
    TerminalSokobanGame game = factory.createTerminalSokobanGame();
    game.setState(state);
    game.setIsExitSpecified(false);
    return game;
  }

  private void put(GameState state, Position p, Entity entity)
  {
    state.getEntities().put(p, entity);
  }

  private void assertFailedWithoutMovement(GameState state, ActionResult result, Action action,
      Position playerPos, Player player)
  {
    assertInstanceOf(Failed.class, result);
    assertSame(action, result.getAction());
    String reason = ((Failed) result).getReason();
    assertNotNull(reason);
    assertFalse(reason.isEmpty());
    assertSame(player, state.getEntity(playerPos));
    assertTrue(state.getHistory().isEmpty());
    assertTrue(state.getCurrentTransition().getMoves() == null
        || state.getCurrentTransition().getMoves().isEmpty());
  }

  @Test
  public void shouldStop_falseWhenNotWonAndExitNotSpecified()
  {
    GameState state = newState();
    put(state, position(0, 0), player(0));
    put(state, position(2, 0), factory.createEmpty());
    state.getDestinations().add(position(2, 0));
    TerminalSokobanGame game = newGame(state);

    assertFalse(game.shouldStop());
  }

  @Test
  public void shouldStop_trueWhenExitSpecified()
  {
    GameState state = newState();
    put(state, position(0, 0), player(0));
    put(state, position(2, 0), factory.createEmpty());
    state.getDestinations().add(position(2, 0));
    TerminalSokobanGame game = newGame(state);
    game.setIsExitSpecified(true);

    assertTrue(game.shouldStop());
  }

  @Test
  public void shouldStop_trueWhenGameIsWon()
  {
    GameState state = newState();
    Position destination = position(1, 0);
    put(state, destination, box(0));
    state.getDestinations().add(destination);
    TerminalSokobanGame game = newGame(state);
    game.setIsExitSpecified(false);

    assertTrue(game.shouldStop());
  }

  @Test
  public void processAction_invalidInputFailsWithoutStateChange()
  {
    GameState state = newState();
    Position pos = position(0, 0);
    Player p = player(0);
    put(state, pos, p);
    put(state, position(2, 0), factory.createEmpty());
    state.getDestinations().add(position(2, 0));
    TerminalSokobanGame game = newGame(state);
    InvalidInput action = factory.createInvalidInput();
    action.setInitiator(-1);
    action.setMessage(StringResources.INVALID_INPUT_MESSAGE);

    ActionResult result = game.processAction(action);

    assertInstanceOf(Failed.class, result);
    assertSame(action, result.getAction());
    String reason = ((Failed) result).getReason();
    assertNotNull(reason);
    assertFalse(reason.isEmpty());
    assertFalse(game.isIsExitSpecified());
    assertSame(p, state.getEntity(pos));
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  public void processAction_exitSucceedsAndMarksExitSpecified()
  {
    GameState state = newState();
    Position pos = position(0, 0);
    Player p = player(0);
    put(state, pos, p);
    TerminalSokobanGame game = newGame(state);
    Exit action = factory.createExit();
    action.setInitiator(-1);

    ActionResult result = game.processAction(action);

    assertInstanceOf(Success.class, result);
    assertSame(action, result.getAction());
    assertTrue(game.isIsExitSpecified());
    assertSame(p, state.getEntity(pos));
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  public void processAction_undoFailsWhenQuotaIsZero()
  {
    GameState state = newState();
    state.setUndoQuota(0);
    Position from = position(0, 0);
    Position to = position(1, 0);
    Player p = player(0);
    put(state, from, factory.createEmpty());
    put(state, to, p);
    state.getCurrentTransition().add(from, to);
    TerminalSokobanGame game = newGame(state);
    Undo action = factory.createUndo();
    action.setInitiator(0);

    ActionResult result = game.processAction(action);

    assertInstanceOf(Failed.class, result);
    assertSame(action, result.getAction());
    String reason = ((Failed) result).getReason();
    assertNotNull(reason);
    assertFalse(reason.isEmpty());
    assertSame(p, state.getEntity(to));
    assertInstanceOf(Empty.class, state.getEntity(from));
    assertEquals(0, state.getUndoQuota());
  }

  @Test
  public void processAction_undoWithPositiveQuotaDelegatesToStateUndo()
  {
    GameState state = newState();
    state.setUndoQuota(2);
    Position emptyPos = position(0, 0);
    Position boxPos = position(1, 0);
    Position newBoxPos = position(2, 0);
    Player p = player(0);
    Box b = box(0);
    put(state, emptyPos, factory.createEmpty());
    put(state, boxPos, p);
    put(state, newBoxPos, b);
    GameStateTransition checkpoint = factory.createGameStateTransition();
    checkpoint.add(boxPos, newBoxPos);
    checkpoint.add(emptyPos, boxPos);
    state.getHistory().push(checkpoint);
    TerminalSokobanGame game = newGame(state);
    Undo action = factory.createUndo();
    action.setInitiator(0);

    ActionResult result = game.processAction(action);

    assertInstanceOf(Success.class, result);
    assertSame(action, result.getAction());
    assertSame(p, state.getEntity(emptyPos));
    assertSame(b, state.getEntity(boxPos));
    assertInstanceOf(Empty.class, state.getEntity(newBoxPos));
    assertEquals(1, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  public void processAction_plainMoveInEachDirectionMovesPlayerOnceWithoutCheckpoint()
  {
    Action[] actions = {
        factory.createUp(),
        factory.createDown(),
        factory.createLeft(),
        factory.createRight()
    };
    int[][] deltas = { { 0, -1 }, { 0, 1 }, { -1, 0 }, { 1, 0 } };

    for (int i = 0; i < actions.length; i++)
    {
      GameState state = newState();
      Position from = position(2, 2);
      Position to = position(2 + deltas[i][0], 2 + deltas[i][1]);
      Player p = player(0);
      put(state, from, p);
      put(state, to, factory.createEmpty());
      TerminalSokobanGame game = newGame(state);
      Action action = actions[i];
      action.setInitiator(0);

      ActionResult result = game.processAction(action);

      assertInstanceOf(Success.class, result);
      assertSame(action, result.getAction());
      assertSame(p, state.getEntity(to));
      assertInstanceOf(Empty.class, state.getEntity(from));
      assertTrue(state.getHistory().isEmpty());
      assertEquals(1, state.getCurrentTransition().getMoves().size());
      assertEquals(to, state.getCurrentTransition().getMoves().get(from));
    }
  }

  @Test
  public void processAction_failsWhenInitiatingPlayerDoesNotExist()
  {
    GameState state = newState();
    Position pos = position(0, 0);
    Player p = player(0);
    put(state, pos, p);
    put(state, position(1, 0), factory.createEmpty());
    TerminalSokobanGame game = newGame(state);
    Right action = factory.createRight();
    action.setInitiator(5);

    ActionResult result = game.processAction(action);

    assertFailedWithoutMovement(state, result, action, pos, p);
  }

  @Test
  public void processAction_failsWhenPlayerMovesIntoWall()
  {
    GameState state = newState();
    Position pos = position(1, 1);
    Player p = player(0);
    Wall wall = factory.createWall();
    put(state, pos, p);
    put(state, position(2, 1), wall);
    TerminalSokobanGame game = newGame(state);
    Right action = factory.createRight();
    action.setInitiator(0);

    ActionResult result = game.processAction(action);

    assertFailedWithoutMovement(state, result, action, pos, p);
    assertSame(wall, state.getEntity(position(2, 1)));
  }

  @Test
  public void processAction_failsWhenPlayerMovesIntoOtherPlayer()
  {
    GameState state = newState();
    Position pos = position(1, 1);
    Position otherPos = position(2, 1);
    Player p = player(0);
    Player other = player(1);
    put(state, pos, p);
    put(state, otherPos, other);
    TerminalSokobanGame game = newGame(state);
    Right action = factory.createRight();
    action.setInitiator(0);

    ActionResult result = game.processAction(action);

    assertFailedWithoutMovement(state, result, action, pos, p);
    assertSame(other, state.getEntity(otherPos));
  }

  @Test
  public void processAction_failsWhenPushingOtherPlayersBox()
  {
    GameState state = newState();
    Position pos = position(1, 1);
    Position boxPos = position(2, 1);
    Position behind = position(3, 1);
    Player p = player(0);
    Box otherBox = box(1);
    put(state, pos, p);
    put(state, boxPos, otherBox);
    put(state, behind, factory.createEmpty());
    TerminalSokobanGame game = newGame(state);
    Right action = factory.createRight();
    action.setInitiator(0);

    ActionResult result = game.processAction(action);

    assertFailedWithoutMovement(state, result, action, pos, p);
    assertSame(otherBox, state.getEntity(boxPos));
    assertInstanceOf(Empty.class, state.getEntity(behind));
  }

  @Test
  public void processAction_failsWhenSpaceBehindBoxIsNotEmpty()
  {
    GameState state = newState();
    Position pos = position(1, 1);
    Position boxPos = position(2, 1);
    Position behind = position(3, 1);
    Player p = player(0);
    Box ownBox = box(0);
    Wall wall = factory.createWall();
    put(state, pos, p);
    put(state, boxPos, ownBox);
    put(state, behind, wall);
    TerminalSokobanGame game = newGame(state);
    Right action = factory.createRight();
    action.setInitiator(0);

    ActionResult result = game.processAction(action);

    assertFailedWithoutMovement(state, result, action, pos, p);
    assertSame(ownBox, state.getEntity(boxPos));
    assertSame(wall, state.getEntity(behind));
  }

  @Test
  public void processAction_pushMovesBoxAndPlayerAndRecordsOneCheckpoint()
  {
    GameState state = newState();
    Position playerPos = position(1, 1);
    Position boxPos = position(2, 1);
    Position behind = position(3, 1);
    Player p = player(0);
    Box ownBox = box(0);
    put(state, playerPos, p);
    put(state, boxPos, ownBox);
    put(state, behind, factory.createEmpty());
    TerminalSokobanGame game = newGame(state);
    Right action = factory.createRight();
    action.setInitiator(0);

    ActionResult result = game.processAction(action);

    assertInstanceOf(Success.class, result);
    assertSame(action, result.getAction());
    assertSame(p, state.getEntity(boxPos));
    assertSame(ownBox, state.getEntity(behind));
    assertInstanceOf(Empty.class, state.getEntity(playerPos));
    assertEquals(1, state.getHistory().size());
    assertNotNull(state.getHistory().peek());
    assertTrue(state.getCurrentTransition().getMoves() == null
        || state.getCurrentTransition().getMoves().isEmpty());
    assertNotNull(state.getHistory().peek().getMoves());
    assertEquals(2, state.getHistory().peek().getMoves().size());
    assertEquals(behind, state.getHistory().peek().getMoves().get(boxPos));
    assertEquals(boxPos, state.getHistory().peek().getMoves().get(playerPos));
  }
}
