package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.eclipse.emf.common.util.EList;

import org.junit.jupiter.api.Test;

class GameMapTest
{
  private static Position pos(int x, int y)
  {
    Position p = Pa22Factory.eINSTANCE.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  @Test
  void getPlayerIdsReturnsUniqueSortedIds()
  {
    GameMap gameMap = Pa22Factory.eINSTANCE.createGameMap();
    Map<Position, Entity> map = new HashMap<>();
    Player p2 = Pa22Factory.eINSTANCE.createPlayer();
    p2.setId(2);
    Player p0 = Pa22Factory.eINSTANCE.createPlayer();
    p0.setId(0);
    Player p1 = Pa22Factory.eINSTANCE.createPlayer();
    p1.setId(1);
    Player p0Duplicate = Pa22Factory.eINSTANCE.createPlayer();
    p0Duplicate.setId(0);
    map.put(pos(0, 0), p2);
    map.put(pos(1, 0), p0);
    map.put(pos(2, 0), p1);
    map.put(pos(3, 0), p0Duplicate);
    map.put(pos(4, 0), Pa22Factory.eINSTANCE.createWall());
    map.put(pos(5, 0), Pa22Factory.eINSTANCE.createEmpty());
    gameMap.setMap(map);

    EList<Integer> ids = gameMap.getPlayerIds();

    assertEquals(Arrays.asList(0, 1, 2), new ArrayList<>(ids));
  }

  @Test
  void getPlayerIdsReturnsEmptyListWhenNoPlayers()
  {
    GameMap gameMap = Pa22Factory.eINSTANCE.createGameMap();
    Map<Position, Entity> map = new HashMap<>();
    map.put(pos(0, 0), Pa22Factory.eINSTANCE.createWall());
    map.put(pos(1, 0), Pa22Factory.eINSTANCE.createBox());
    gameMap.setMap(map);

    EList<Integer> ids = gameMap.getPlayerIds();

    assertTrue(ids.isEmpty());
  }

  @Test
  void putEntityPlacesEntityAtPosition()
  {
    GameMap gameMap = Pa22Factory.eINSTANCE.createGameMap();
    gameMap.setMaxWidth(3);
    gameMap.setMaxHeight(3);
    Map<Position, Entity> map = new HashMap<>();
    gameMap.setMap(map);
    Wall wall = Pa22Factory.eINSTANCE.createWall();
    Player player = Pa22Factory.eINSTANCE.createPlayer();
    player.setId(0);

    gameMap.putEntity(pos(1, 1), wall);

    assertSame(wall, gameMap.getMap().get(pos(1, 1)));

    gameMap.putEntity(pos(1, 1), player);

    assertSame(player, gameMap.getMap().get(pos(1, 1)));
    assertEquals(1, gameMap.getMap().size());
  }

  @Test
  void putEntityDoesNotAffectOtherPositionsAndSupportsNullToClear()
  {
    GameMap gameMap = Pa22Factory.eINSTANCE.createGameMap();
    gameMap.setMaxWidth(3);
    gameMap.setMaxHeight(3);
    Map<Position, Entity> map = new HashMap<>();
    Wall wall = Pa22Factory.eINSTANCE.createWall();
    Empty empty = Pa22Factory.eINSTANCE.createEmpty();
    map.put(pos(0, 0), wall);
    gameMap.setMap(map);

    gameMap.putEntity(pos(2, 2), empty);
    assertSame(wall, gameMap.getMap().get(pos(0, 0)));
    assertSame(empty, gameMap.getMap().get(pos(2, 2)));

    gameMap.putEntity(pos(2, 2), null);
    assertNull(gameMap.getMap().get(pos(2, 2)));
    assertSame(wall, gameMap.getMap().get(pos(0, 0)));
  }
}
