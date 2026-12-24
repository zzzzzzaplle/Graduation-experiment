package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Stack;

import org.junit.jupiter.api.Test;

public class MapStateQueriesTest
{
  private static final String SORTED_MAP =
      "1\n######\n#BaAb#\n#@.@.#\n######";

  private static Position pos(int x, int y)
  {
    Position p = Pa22Factory.eINSTANCE.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  private static GameState stateFrom(GameMap map)
  {
    GameState state = Pa22Factory.eINSTANCE.createGameState();
    state.setUndoQuota(map.getUndoLimit());
    state.setBoardWidth(map.getMaxWidth());
    state.setBoardHeight(map.getMaxHeight());
    state.getDestinations().addAll(map.getDestinations());
    state.setEntities(new HashMap<>(map.getMap()));
    state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
    state.setHistory(new Stack<>());
    return state;
  }

  private static GameState newEmptyState(int width, int height, int undoQuota)
  {
    GameState state = Pa22Factory.eINSTANCE.createGameState();
    state.setBoardWidth(width);
    state.setBoardHeight(height);
    state.setUndoQuota(undoQuota);
    state.setEntities(new HashMap<>());
    state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
    state.setHistory(new Stack<>());
    return state;
  }

  @Test
  public void parsedMapExposesSortedPlayerIdsAndMapQueries()
  {
    GameMap map = Pa22Factory.eINSTANCE.createPA22Helper().parseGameMap(SORTED_MAP);

    assertEquals(6, map.getMaxWidth());
    assertEquals(4, map.getMaxHeight());
    assertEquals(1, map.getUndoLimit());
    assertEquals(2, map.getDestinations().size());

    assertEquals(2, map.getPlayerIds().size());
    assertEquals(Integer.valueOf(0), map.getPlayerIds().get(0));
    assertEquals(Integer.valueOf(1), map.getPlayerIds().get(1));

    GameState state = stateFrom(map);

    assertEquals(pos(3, 1), state.getPlayerPositionById(0));
    assertEquals(pos(1, 1), state.getPlayerPositionById(1));
    assertNull(state.getPlayerPositionById(5));
    assertNull(state.getPlayerPositionById(-1));

    assertEquals(2, state.getAllPlayerPositions().size());
    assertEquals(pos(1, 1), state.getAllPlayerPositions().get(0));
    assertEquals(pos(3, 1), state.getAllPlayerPositions().get(1));

    Entity player = state.getEntity(pos(1, 1));
    assertTrue(player instanceof Player);
    assertEquals(1, ((Player) player).getId());
    Entity box = state.getEntity(pos(2, 1));
    assertTrue(box instanceof Box);
    assertEquals(0, ((Box) box).getPlayerId());
    assertTrue(state.getEntity(pos(1, 2)) instanceof Empty);
    assertTrue(state.getEntity(pos(0, 0)) instanceof Wall);
    assertNull(state.getEntity(pos(-1, 0)));
    assertNull(state.getEntity(pos(6, 1)));
  }

  @Test
  public void putEntityStoresAndClearsMapCells()
  {
    GameMap map = Pa22Factory.eINSTANCE.createGameMap();
    map.setMaxWidth(3);
    map.setMaxHeight(2);
    map.setUndoLimit(0);
    map.setMap(new HashMap<>());

    Wall wall = Pa22Factory.eINSTANCE.createWall();
    map.putEntity(pos(1, 1), wall);
    assertSame(wall, map.getMap().get(pos(1, 1)));

    map.putEntity(pos(1, 1), null);
    assertNull(map.getMap().get(pos(1, 1)));

    GameState state = newEmptyState(3, 2, 0);
    state.setEntities(new HashMap<>(map.getMap()));
    assertNull(state.getEntity(pos(1, 1)));
    assertNull(state.getEntity(pos(2, 1)));
  }

  @Test
  public void moveCheckpointAndUndoOperateOnEntitiesAndTransitions()
  {
    GameState state = newEmptyState(3, 3, 2);
    Player player = Pa22Factory.eINSTANCE.createPlayer();
    player.setId(0);
    state.getEntities().put(pos(0, 0), player);
    state.getEntities().put(pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());

    state.move(pos(0, 0), pos(1, 0));

    assertSame(player, state.getEntity(pos(1, 0)));
    assertTrue(state.getEntity(pos(0, 0)) instanceof Empty);
    assertEquals(pos(1, 0), state.getPlayerPositionById(0));
    assertEquals(1, state.getCurrentTransition().getMoves().size());
    assertEquals(pos(1, 0), state.getCurrentTransition().getMoves().get(pos(0, 0)));
    assertTrue(state.getHistory().isEmpty());
    assertEquals(2, state.getUndoQuota());

    state.checkpoint();

    assertEquals(1, state.getHistory().size());
    assertEquals(1, state.getHistory().peek().getMoves().size());
    assertTrue(state.getCurrentTransition() == null
        || state.getCurrentTransition().getMoves() == null
        || state.getCurrentTransition().getMoves().isEmpty());
    assertEquals(2, state.getUndoQuota());

    state.checkpoint();
    assertEquals(1, state.getHistory().size());

    state.undo();

    assertSame(player, state.getEntity(pos(0, 0)));
    assertTrue(state.getEntity(pos(1, 0)) instanceof Empty);
    assertEquals(pos(0, 0), state.getPlayerPositionById(0));
    assertTrue(state.getHistory().isEmpty());
    assertEquals(1, state.getUndoQuota());
  }

  @Test
  public void isWinRequiresEveryDestinationToHoldAnyBox()
  {
    GameState state = newEmptyState(4, 3, -1);
    state.getDestinations().add(pos(1, 1));
    state.getDestinations().add(pos(2, 1));

    assertFalse(state.isWin());

    Box first = Pa22Factory.eINSTANCE.createBox();
    first.setPlayerId(7);
    state.getEntities().put(pos(1, 1), first);
    assertFalse(state.isWin());

    Box second = Pa22Factory.eINSTANCE.createBox();
    second.setPlayerId(9);
    state.getEntities().put(pos(2, 1), second);
    assertTrue(state.isWin());

    state.getEntities().put(pos(2, 1), Pa22Factory.eINSTANCE.createEmpty());
    assertFalse(state.isWin());
    assertEquals(-1, state.getUndoQuota());
  }
}
