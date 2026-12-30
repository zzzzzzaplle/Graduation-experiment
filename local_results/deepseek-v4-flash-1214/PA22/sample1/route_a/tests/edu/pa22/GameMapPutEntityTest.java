package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class GameMapPutEntityTest {

  @Test
  void test05_gamemap_put_entity_01_nonNullEntity() {
    PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
    GameMap map = helper.createGameMap1(3, 2, TestFixtures.noPositions(), 1);
    Wall wall = TestFixtures.wall();
    Position wallPosition = TestFixtures.pos(0, 0);
    map.putEntity(wallPosition, wall);

    Position position = TestFixtures.pos(1, 0);
    Player player = TestFixtures.player(1);
    map.putEntity(position, player);

    assertSame(player, map.getMap().get(position));
    assertSame(wall, map.getMap().get(wallPosition));
  }

  @Test
  void test05_gamemap_put_entity_02_nullRemovesMapping() {
    PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
    GameMap map = helper.createGameMap1(3, 2, TestFixtures.noPositions(), 1);
    Wall wall = TestFixtures.wall();
    Position wallPosition = TestFixtures.pos(0, 0);
    map.putEntity(wallPosition, wall);

    Position position = TestFixtures.pos(1, 0);
    Player player = TestFixtures.player(1);
    map.putEntity(position, player);
    assertSame(player, map.getMap().get(position));

    map.putEntity(position, null);
    assertFalse(map.getMap().containsKey(position));
    assertSame(wall, map.getMap().get(wallPosition));
    assertTrue(map.getMap().size() == 1);
  }
}
