package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class GameMapPlayerIdsTest {

    private static final String MAP_TEXT = "1\n#####\n#A.B#\n#a.b#\n#@.@#\n#####";

    @Test
    void test_03_game_map_player_ids_01() {
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        GameMap map = helper.parseGameMap(MAP_TEXT);
        int before = map.getMap().size();
        EList<Integer> playerIds = map.getPlayerIds();
        assertEquals(2, playerIds.size());
        assertTrue(playerIds.contains(0));
        assertTrue(playerIds.contains(1));
        assertEquals(before, map.getMap().size());
    }

    @Test
    void test_03_game_map_player_ids_02() {
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        helper.parseGameMap(MAP_TEXT);
        GameMap emptyMap = helper.createGameMap1(3, 3, null, 0);
        EList<Integer> playerIds = emptyMap.getPlayerIds();
        assertNotNull(playerIds);
        assertTrue(playerIds.isEmpty());
    }
}
