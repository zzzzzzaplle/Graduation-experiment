package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Stack;

import org.eclipse.emf.common.util.EList;

import org.junit.jupiter.api.Test;

public class GameStateTest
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
    state.setBoardWidth(5);
    state.setBoardHeight(5);
    return state;
  }

  private void put(GameState state, Position p, Entity entity)
  {
    state.getEntities().put(p, entity);
  }

  @Test
  public void move_movesPlayerToEmptyPosition()
  {
    GameState state = newState();
    Position from = position(1, 1);
    Position to = position(2, 1);
    Position untouched = position(4, 4);
    Player p = player(0);
    Wall wall = factory.createWall();
    put(state, from, p);
    put(state, to, factory.createEmpty());
    put(state, untouched, wall);
    state.getDestinations().add(untouched);

    state.move(from, to);

    assertSame(p, state.getEntity(to));
    assertInstanceOf(Empty.class, state.getEntity(from));
    assertSame(wall, state.getEntity(untouched));
    assertEquals(1, state.getDestinations().size());
    assertTrue(state.getDestinations().contains(untouched));
    assertNotNull(state.getCurrentTransition());
    assertNotNull(state.getCurrentTransition().getMoves());
    assertEquals(to, state.getCurrentTransition().getMoves().get(from));
  }

  @Test
  public void move_movesBoxToEmptyPosition()
  {
    GameState state = newState();
    Position from = position(1, 1);
    Position to = position(2, 1);
    Box b = box(3);
    put(state, from, b);
    put(state, to, factory.createEmpty());

    state.move(from, to);

    assertSame(b, state.getEntity(to));
    assertInstanceOf(Empty.class, state.getEntity(from));
    assertEquals(to, state.getCurrentTransition().getMoves().get(from));
  }

  @Test
  public void checkpoint_pushesCurrentTransitionAndStartsNewOne()
  {
    GameState state = newState();
    Position from = position(0, 0);
    Position to = position(1, 0);
    Player p = player(0);
    put(state, from, p);
    GameStateTransition current = state.getCurrentTransition();
    current.add(from, to);

    state.checkpoint();

    assertEquals(1, state.getHistory().size());
    assertSame(current, state.getHistory().peek());
    assertNotNull(state.getCurrentTransition());
    assertNotSame(current, state.getCurrentTransition());
    assertTrue(state.getCurrentTransition().getMoves() == null
        || state.getCurrentTransition().getMoves().isEmpty());
    assertSame(p, state.getEntity(from));
  }

  @Test
  public void undo_quotaZeroDoesNothing()
  {
    GameState state = newState();
    state.setUndoQuota(0);
    Position from = position(0, 0);
    Position to = position(1, 0);
    Player p = player(0);
    put(state, from, factory.createEmpty());
    put(state, to, p);
    GameStateTransition checkpoint = factory.createGameStateTransition();
    checkpoint.add(from, to);
    state.getHistory().push(checkpoint);
    GameStateTransition current = state.getCurrentTransition();

    state.undo();

    assertEquals(0, state.getUndoQuota());
    assertEquals(1, state.getHistory().size());
    assertSame(checkpoint, state.getHistory().peek());
    assertSame(current, state.getCurrentTransition());
    assertSame(p, state.getEntity(to));
    assertInstanceOf(Empty.class, state.getEntity(from));
  }

  @Test
  public void undo_restoresCheckpointStateAndDecrementsFiniteQuota()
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

    state.undo();

    assertSame(p, state.getEntity(emptyPos));
    assertSame(b, state.getEntity(boxPos));
    assertInstanceOf(Empty.class, state.getEntity(newBoxPos));
    assertEquals(1, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
    assertNotNull(state.getCurrentTransition());
    assertTrue(state.getCurrentTransition().getMoves() == null
        || state.getCurrentTransition().getMoves().isEmpty());
  }

  @Test
  public void undo_unlimitedQuotaRemainsUnlimited()
  {
    GameState state = newState();
    state.setUndoQuota(-1);
    Position from = position(0, 0);
    Position to = position(1, 0);
    Player p = player(0);
    put(state, from, factory.createEmpty());
    put(state, to, p);
    GameStateTransition checkpoint = factory.createGameStateTransition();
    checkpoint.add(from, to);
    state.getHistory().push(checkpoint);

    state.undo();

    assertSame(p, state.getEntity(from));
    assertInstanceOf(Empty.class, state.getEntity(to));
    assertEquals(-1, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  public void undo_restoresAccumulatedMovesWithoutCheckpointAndKeepsQuota()
  {
    GameState state = newState();
    state.setUndoQuota(3);
    Position from = position(0, 0);
    Position to = position(1, 0);
    Player p = player(0);
    put(state, from, factory.createEmpty());
    put(state, to, p);
    GameStateTransition current = state.getCurrentTransition();
    current.add(from, to);

    state.undo();

    assertSame(p, state.getEntity(from));
    assertInstanceOf(Empty.class, state.getEntity(to));
    assertEquals(3, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
    assertNotNull(state.getCurrentTransition());
    assertTrue(state.getCurrentTransition().getMoves() == null
        || state.getCurrentTransition().getMoves().isEmpty());
  }

  @Test
  public void undo_restoresCheckpointAndSubsequentAccumulatedMovesAtomically()
  {
    GameState state = newState();
    state.setUndoQuota(5);
    Position p0 = position(0, 0);
    Position p1 = position(1, 0);
    Position p2 = position(2, 0);
    Player p = player(0);
    put(state, p0, factory.createEmpty());
    put(state, p1, factory.createEmpty());
    put(state, p2, p);
    GameStateTransition checkpoint = factory.createGameStateTransition();
    checkpoint.add(p0, p1);
    state.getHistory().push(checkpoint);
    state.getCurrentTransition().add(p1, p2);

    state.undo();

    assertSame(p, state.getEntity(p0));
    assertInstanceOf(Empty.class, state.getEntity(p1));
    assertInstanceOf(Empty.class, state.getEntity(p2));
    assertEquals(4, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
    assertTrue(state.getCurrentTransition().getMoves() == null
        || state.getCurrentTransition().getMoves().isEmpty());
  }

  @Test
  public void undo_withNeitherCheckpointNorMovesChangesNothing()
  {
    GameState state = newState();
    state.setUndoQuota(2);
    Position pos = position(1, 1);
    Player p = player(0);
    put(state, pos, p);

    state.undo();

    assertSame(p, state.getEntity(pos));
    assertEquals(2, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  public void isWin_trueWhenAllDestinationsHoldBoxes()
  {
    GameState state = newState();
    Position d1 = position(1, 0);
    Position d2 = position(2, 0);
    state.getDestinations().add(d1);
    state.getDestinations().add(d2);
    put(state, d1, box(0));
    put(state, d2, box(1));
    put(state, position(0, 0), player(0));

    assertTrue(state.isWin());
  }

  @Test
  public void isWin_falseWhenAnyDestinationIsNotABox()
  {
    GameState state = newState();
    Position d1 = position(1, 0);
    Position d2 = position(2, 0);
    state.getDestinations().add(d1);
    state.getDestinations().add(d2);
    put(state, d1, box(0));
    put(state, d2, factory.createEmpty());

    assertFalse(state.isWin());
  }

  @Test
  public void isWin_falseWhenDestinationHoldsAPlayer()
  {
    GameState state = newState();
    Position destination = position(1, 0);
    state.getDestinations().add(destination);
    put(state, destination, player(0));

    assertFalse(state.isWin());
  }

  @Test
  public void getPlayerPositionById_returnsMatchingPlayerPosition()
  {
    GameState state = newState();
    Position pos0 = position(1, 1);
    Position pos25 = position(2, 2);
    put(state, pos0, player(0));
    put(state, pos25, player(25));
    put(state, position(3, 3), box(5));

    assertEquals(pos0, state.getPlayerPositionById(0));
    assertEquals(pos25, state.getPlayerPositionById(25));
  }

  @Test
  public void getPlayerPositionById_returnsNullWhenPlayerDoesNotExist()
  {
    GameState state = newState();
    put(state, position(1, 1), player(0));
    put(state, position(2, 2), box(1));

    assertNull(state.getPlayerPositionById(1));
    assertNull(state.getPlayerPositionById(-1));
    assertNull(state.getPlayerPositionById(26));
  }

  @Test
  public void getAllPlayerPositions_returnsExactlyAllPlayerPositions()
  {
    GameState state = newState();
    Position pos0 = position(1, 1);
    Position pos2 = position(3, 4);
    put(state, pos0, player(0));
    put(state, pos2, player(2));
    put(state, position(0, 0), box(0));
    put(state, position(4, 4), factory.createWall());
    put(state, position(2, 2), factory.createEmpty());

    EList<Position> positions = state.getAllPlayerPositions();

    assertEquals(2, positions.size());
    assertTrue(positions.contains(pos0));
    assertTrue(positions.contains(pos2));
    assertFalse(positions.contains(position(0, 0)));
  }

  @Test
  public void getAllPlayerPositions_returnsEmptyListWhenNoPlayers()
  {
    GameState state = newState();
    put(state, position(0, 0), factory.createEmpty());
    put(state, position(1, 0), box(0));

    EList<Position> positions = state.getAllPlayerPositions();

    assertTrue(positions.isEmpty());
  }

  @Test
  public void getEntity_returnsEntityAtPositionOrNullWhenAbsent()
  {
    GameState state = newState();
    Position pos = position(2, 3);
    Player p = player(4);
    put(state, pos, p);

    assertSame(p, state.getEntity(position(2, 3)));
    assertNull(state.getEntity(position(0, 0)));
  }

  @Test
  public void getEntity_returnsWallAndUpdateDoesNotModifyState()
  {
    GameState state = newState();
    Position pos = position(0, 0);
    Wall wall = factory.createWall();
    put(state, pos, wall);

    assertSame(wall, state.getEntity(pos));
    assertEquals(1, state.getEntities().size());
  }
}
