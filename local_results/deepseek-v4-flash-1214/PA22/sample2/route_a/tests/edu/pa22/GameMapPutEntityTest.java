package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GameMapPutEntityTest {

    private static Position position(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static GameMap newMap() {
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        return helper.createGameMap1(3, 3, null, 0);
    }

    private static Position mapPosition() {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(1);
        p.setY(1);
        return p;
    }

    @Test
    void test_04_game_map_put_entity_01() {
        GameMap map = newMap();
        Position p = mapPosition();
        Player player = Pa22Factory.eINSTANCE.createPlayer();
        player.setId(4);
        map.putEntity(p, player);
        map.putEntity(p, null);
        assertNull(map.getMap().get(p));
        assertTrue(map.getPlayerIds().isEmpty());
    }

    @Test
    void test_04_game_map_put_entity_02() {
        GameMap map = newMap();
        Position p = mapPosition();
        Player player = Pa22Factory.eINSTANCE.createPlayer();
        player.setId(4);
        map.putEntity(p, player);
        assertSame(player, map.getMap().get(p));
        assertEquals(1, map.getPlayerIds().size());
        assertTrue(map.getPlayerIds().contains(4));
    }

    @Test
    void test_04_game_map_put_entity_03() {
        GameMap map = newMap();
        Position p = mapPosition();
        Player player = Pa22Factory.eINSTANCE.createPlayer();
        player.setId(4);
        map.putEntity(p, player);
        Empty empty = Pa22Factory.eINSTANCE.createEmpty();
        map.putEntity(p, empty);
        assertSame(empty, map.getMap().get(p));
        assertTrue(map.getPlayerIds().isEmpty());
    }
}
