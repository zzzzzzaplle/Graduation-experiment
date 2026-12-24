package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Stack;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

/**
 * Scenario 01: map parsing, GameMap queries/updates, and GameState initialization.
 */
public class MapInitializationScenarioTest {

    private static final String TWO_PLAYER_MAP = String.join("\n",
            "-1",
            "#######",
            "#..B..#",
            "#A.a.b#",
            "#.@.@.#",
            "#######");

    private final Pa22Factory factory = Pa22Factory.eINSTANCE;

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static GameState stateFromMap(GameMap map) {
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

    @Test
    public void parseMapAndInitializeState() {
        PA22Helper helper = factory.createPA22Helper();
        GameMap map = helper.parseGameMap(TWO_PLAYER_MAP);

        assertEquals(7, map.getMaxWidth());
        assertEquals(5, map.getMaxHeight());
        assertEquals(-1, map.getUndoLimit());
        assertEquals(2, map.getDestinations().size());
        assertTrue(map.getDestinations().contains(pos(2, 3)));
        assertTrue(map.getDestinations().contains(pos(4, 3)));

        assertEquals(Arrays.asList(0, 1), new ArrayList<>(map.getPlayerIds()));

        assertInstanceOf(Wall.class, map.getMap().get(pos(0, 0)));
        assertInstanceOf(Player.class, map.getMap().get(pos(3, 1)));
        assertEquals(1, ((Player) map.getMap().get(pos(3, 1))).getId());
        assertInstanceOf(Player.class, map.getMap().get(pos(1, 2)));
        assertEquals(0, ((Player) map.getMap().get(pos(1, 2))).getId());

        assertInstanceOf(Box.class, map.getMap().get(pos(3, 2)));
        assertEquals(0, ((Box) map.getMap().get(pos(3, 2))).getPlayerId());
        assertInstanceOf(Box.class, map.getMap().get(pos(5, 2)));
        assertEquals(1, ((Box) map.getMap().get(pos(5, 2))).getPlayerId());
        assertInstanceOf(Empty.class, map.getMap().get(pos(2, 3)));
        assertInstanceOf(Empty.class, map.getMap().get(pos(4, 3)));

        GameState state = stateFromMap(map);
        assertEquals(-1, state.getUndoQuota());
        assertEquals(7, state.getBoardWidth());
        assertEquals(5, state.getBoardHeight());
        assertEquals(2, state.getDestinations().size());
        assertNotNull(state.getCurrentTransition());
        assertNotNull(state.getHistory());
        assertTrue(state.getHistory().isEmpty());

        assertEquals(pos(1, 2), state.getPlayerPositionById(0));
        assertEquals(pos(3, 1), state.getPlayerPositionById(1));
        assertNull(state.getPlayerPositionById(2));
        assertNull(state.getPlayerPositionById(-1));

        EList<Position> allPlayers = state.getAllPlayerPositions();
        assertEquals(2, allPlayers.size());
        assertEquals(pos(3, 1), allPlayers.get(0));
        assertEquals(pos(1, 2), allPlayers.get(1));

        assertInstanceOf(Wall.class, state.getEntity(pos(0, 0)));
        assertInstanceOf(Empty.class, state.getEntity(pos(2, 3)));
        assertNull(state.getEntity(pos(7, 0)));
        assertNull(state.getEntity(pos(-1, 1)));
        assertNull(state.getEntity(pos(0, 9)));

        assertFalse(state.isWin());
    }

    @Test
    public void putEntityStoresReplacesAndClearsCells() {
        PA22Helper helper = factory.createPA22Helper();
        GameMap map = helper.createGameMap1(3, 2, new BasicEList<Position>(), 0);

        Player p5 = factory.createPlayer();
        p5.setId(5);
        Player p2 = factory.createPlayer();
        p2.setId(2);

        map.putEntity(pos(2, 1), p5);
        map.putEntity(pos(0, 0), p2);

        assertSame(p5, map.getMap().get(pos(2, 1)));
        assertSame(p2, map.getMap().get(pos(0, 0)));
        assertEquals(Arrays.asList(2, 5), new ArrayList<>(map.getPlayerIds()));

        Player replacement = factory.createPlayer();
        replacement.setId(5);
        map.putEntity(pos(2, 1), replacement);
        assertSame(replacement, map.getMap().get(pos(2, 1)));
        assertEquals(Arrays.asList(2, 5), new ArrayList<>(map.getPlayerIds()));

        map.putEntity(pos(2, 1), null);
        assertNull(map.getMap().get(pos(2, 1)));
        assertEquals(Arrays.asList(2), new ArrayList<>(map.getPlayerIds()));
    }

    @Test
    public void getPlayerIdsEmptyMapReturnsEmptyList() {
        PA22Helper helper = factory.createPA22Helper();
        GameMap map = helper.createGameMap1(2, 2, new BasicEList<Position>(), 0);
        assertNotNull(map.getMap());
        assertTrue(map.getPlayerIds().isEmpty());
    }
}
