package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Stack;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class MapAndStateQueryTest
{
  private static Position pos(final int x, final int y)
  {
    final Position p = Pa22Factory.eINSTANCE.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  private static PA22Helper helper()
  {
    return Pa22Factory.eINSTANCE.createPA22Helper();
  }

  private static GameState stateFrom(final String mapText)
  {
    final GameMap map = helper().parseGameMap(mapText);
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

  @Test
  void parseMapAndQueryEntities()
  {
    final GameMap map = helper().parseGameMap("2\n########\n#A.Ba@b@#\n########\n");

    assertEquals(9, map.getMaxWidth());
    assertEquals(3, map.getMaxHeight());
    assertEquals(2, map.getUndoLimit());
    assertEquals(2, map.getDestinations().size());

    final EList<Integer> playerIds = map.getPlayerIds();
    assertEquals(2, playerIds.size());
    assertTrue(playerIds.contains(Integer.valueOf(0)));
    assertTrue(playerIds.contains(Integer.valueOf(1)));

    final GameState state = stateFrom("2\n########\n#A.Ba@b@#\n########\n");

    final Entity playerA = state.getEntity(pos(1, 1));
    assertTrue(playerA instanceof Player);
    assertEquals(0, ((Player) playerA).getId());

    final Entity playerB = state.getEntity(pos(3, 1));
    assertTrue(playerB instanceof Player);
    assertEquals(1, ((Player) playerB).getId());

    final Entity boxA = state.getEntity(pos(4, 1));
    assertTrue(boxA instanceof Box);
    assertEquals(0, ((Box) boxA).getPlayerId());

    final Entity boxB = state.getEntity(pos(6, 1));
    assertTrue(boxB instanceof Box);
    assertEquals(1, ((Box) boxB).getPlayerId());

    assertTrue(state.getEntity(pos(0, 0)) instanceof Wall);
    assertTrue(state.getEntity(pos(5, 1)) instanceof Empty);
    assertNotNull(state.getEntity(pos(5, 1)), "destination cell is Empty, not null");

    assertNull(state.getEntity(pos(-1, 0)));
    assertNull(state.getEntity(pos(9, 0)));
    assertNull(state.getEntity(pos(0, 3)));

    assertEquals(pos(1, 1), state.getPlayerPositionById(0));
    assertEquals(pos(3, 1), state.getPlayerPositionById(1));
    assertNull(state.getPlayerPositionById(5));
    assertNull(state.getPlayerPositionById(-1));
    assertNull(state.getPlayerPositionById(26));

    final EList<Position> allPlayers = state.getAllPlayerPositions();
    assertEquals(2, allPlayers.size());
    assertEquals(pos(1, 1), allPlayers.get(0));
    assertEquals(pos(3, 1), allPlayers.get(1));

    assertFalse(state.isWin());
  }

  @Test
  void parseUnevenMapTreatsAbsentCellsAsNull()
  {
    final GameMap map = helper().parseGameMap("0\n#####\n#A.a\n#@..#\n#####\n");
    assertEquals(5, map.getMaxWidth());
    assertEquals(4, map.getMaxHeight());

    final GameState state = stateFrom("0\n#####\n#A.a\n#@..#\n#####\n");
    assertNull(state.getEntity(pos(4, 1)));
    assertNull(state.getEntity(pos(4, 2)));
    assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
    assertTrue(state.getEntity(pos(1, 2)) instanceof Empty);

    final EList<Integer> ids = map.getPlayerIds();
    assertEquals(1, ids.size());
    assertEquals(Integer.valueOf(0), ids.get(0));
    assertEquals(1, state.getAllPlayerPositions().size());
    assertEquals(pos(1, 1), state.getPlayerPositionById(0));
  }

  @Test
  void gameMapPutEntitySetsAndClearsCell()
  {
    final BasicEList<Position> destinations = new BasicEList<Position>();
    destinations.add(pos(2, 1));
    final GameMap map = helper().createGameMap1(3, 2, destinations, 1);

    final Player p3a = Pa22Factory.eINSTANCE.createPlayer();
    p3a.setId(3);
    final Player p3b = Pa22Factory.eINSTANCE.createPlayer();
    p3b.setId(3);
    final Player p7 = Pa22Factory.eINSTANCE.createPlayer();
    p7.setId(7);

    map.putEntity(pos(0, 0), p3a);
    map.putEntity(pos(1, 0), p3b);
    map.putEntity(pos(2, 0), p7);

    assertSame(p3a, map.getMap().get(pos(0, 0)));
    assertSame(p3b, map.getMap().get(pos(1, 0)));
    assertSame(p7, map.getMap().get(pos(2, 0)));

    final EList<Integer> ids = map.getPlayerIds();
    assertEquals(2, ids.size());
    assertTrue(ids.contains(Integer.valueOf(3)));
    assertTrue(ids.contains(Integer.valueOf(7)));

    map.putEntity(pos(1, 0), null);
    assertNull(map.getMap().get(pos(1, 0)));

    final EList<Integer> afterClear = map.getPlayerIds();
    assertEquals(2, afterClear.size());
    assertTrue(afterClear.contains(Integer.valueOf(3)));
    assertTrue(afterClear.contains(Integer.valueOf(7)));

    map.putEntity(pos(2, 0), null);
    assertEquals(1, map.getPlayerIds().size());
    assertTrue(map.getPlayerIds().contains(Integer.valueOf(3)));
  }
}
