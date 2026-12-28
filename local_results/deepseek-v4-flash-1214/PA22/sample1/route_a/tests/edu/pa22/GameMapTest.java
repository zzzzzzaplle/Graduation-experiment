package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.eclipse.emf.common.util.EList;

import org.junit.jupiter.api.Test;

public class GameMapTest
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

  private GameMap newMap()
  {
    PA22Helper helper = factory.createPA22Helper();
    GameMap map = helper.createGameMap1(5, 5, null, -1);
    map.setMap(new HashMap<Position, Entity>());
    return map;
  }

  @Test
  public void getPlayerIds_returnsUniqueAscendingPlayerIds()
  {
    GameMap map = newMap();
    map.getMap().put(position(0, 0), player(3));
    map.getMap().put(position(1, 0), player(1));
    map.getMap().put(position(2, 0), player(1));
    Box box = factory.createBox();
    box.setPlayerId(2);
    map.getMap().put(position(3, 0), box);
    map.getMap().put(position(4, 0), factory.createWall());

    EList<Integer> ids = map.getPlayerIds();

    assertEquals(2, ids.size());
    List<Integer> actual = new ArrayList<Integer>(ids);
    assertEquals(List.of(1, 3), actual);
  }

  @Test
  public void getPlayerIds_returnsEmptyListWhenNoPlayers()
  {
    GameMap map = newMap();
    map.getMap().put(position(0, 0), factory.createWall());
    map.getMap().put(position(1, 0), factory.createEmpty());

    EList<Integer> ids = map.getPlayerIds();

    assertTrue(ids.isEmpty());
  }

  @Test
  public void getPlayerIds_doesNotModifyMap()
  {
    GameMap map = newMap();
    Player p = player(4);
    Position pos = position(2, 3);
    map.getMap().put(pos, p);

    map.getPlayerIds();

    assertEquals(1, map.getMap().size());
    assertSame(p, map.getMap().get(pos));
  }

  @Test
  public void putEntity_storesEntityAtPosition()
  {
    GameMap map = newMap();
    Position pos = position(1, 2);
    Player p = player(0);

    map.putEntity(pos, p);

    assertSame(p, map.getMap().get(pos));
    assertSame(p, map.getMap().get(position(1, 2)));
  }

  @Test
  public void putEntity_replacesExistingEntityAndKeepsOtherEntries()
  {
    GameMap map = newMap();
    Position pos1 = position(1, 2);
    Position pos2 = position(3, 4);
    Player p = player(0);
    Wall wall = factory.createWall();
    Wall replacement = factory.createWall();
    map.getMap().put(pos1, p);
    map.getMap().put(pos2, wall);

    map.putEntity(pos1, replacement);

    assertSame(replacement, map.getMap().get(pos1));
    assertSame(wall, map.getMap().get(pos2));
    assertEquals(2, map.getMap().size());
  }

  @Test
  public void putEntity_nullDenotesAbsentPosition()
  {
    GameMap map = newMap();
    Position pos = position(1, 2);
    map.getMap().put(pos, player(0));

    map.putEntity(pos, null);

    assertNull(map.getMap().get(pos));
  }
}
