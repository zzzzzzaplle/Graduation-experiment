package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

import java.util.Stack;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class MapSetupAndRenderingTest {

    private final Pa22Factory factory = Pa22Factory.eINSTANCE;

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private GameState stateFromMap(GameMap map) {
        GameState state = factory.createGameState();
        state.setUndoQuota(map.getUndoLimit());
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(new HashMap<>(map.getMap()));
        state.setCurrentTransition(factory.createGameStateTransition());
        state.setHistory(new Stack<>());
        return state;
    }

    private static String[] lines(String text) {
        return text.split("\\R");
    }

    @Test
    public void parseMapExposesDimensionsEntitiesAndPlayers() {
        String mapText = String.join("\n",
                "2",
                "#####",
                "#AB@#",
                "#ab@#",
                "#####");

        PA22Helper helper = factory.createPA22Helper();
        GameMap map = helper.parseGameMap(mapText);

        assertEquals(5, map.getMaxWidth());
        assertEquals(4, map.getMaxHeight());
        assertEquals(2, map.getUndoLimit());
        assertEquals(2, map.getDestinations().size());
        assertTrue(map.getDestinations().contains(pos(3, 1)));
        assertTrue(map.getDestinations().contains(pos(3, 2)));

        EList<Integer> playerIds = map.getPlayerIds();
        assertEquals(2, playerIds.size());
        assertEquals(0, playerIds.get(0));
        assertEquals(1, playerIds.get(1));

        GameState state = stateFromMap(map);
        assertEquals(5, state.getBoardWidth());
        assertEquals(4, state.getBoardHeight());
        assertEquals(2, state.getUndoQuota());
        assertFalse(state.isWin());

        assertTrue(state.getEntity(pos(0, 0)) instanceof Wall);
        assertTrue(state.getEntity(pos(3, 1)) instanceof Empty);

        Entity player0 = state.getEntity(pos(1, 1));
        assertTrue(player0 instanceof Player);
        assertEquals(0, ((Player) player0).getId());

        Entity box1 = state.getEntity(pos(2, 2));
        assertTrue(box1 instanceof Box);
        assertEquals(1, ((Box) box1).getPlayerId());

        EList<Position> allPlayers = state.getAllPlayerPositions();
        assertEquals(2, allPlayers.size());
        assertEquals(pos(1, 1), allPlayers.get(0));
        assertEquals(pos(2, 1), allPlayers.get(1));

        assertEquals(pos(2, 1), state.getPlayerPositionById(1));
        assertNull(state.getPlayerPositionById(7));
        assertNull(state.getEntity(pos(9, 9)));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalRenderingEngine rendering = factory.createTerminalRenderingEngine();
        rendering.setOutputStream(new PrintStream(out, true, StandardCharsets.UTF_8));
        rendering.render(state);

        String[] renderedLines = lines(out.toString(StandardCharsets.UTF_8));
        assertEquals(4, renderedLines.length);
        assertEquals("#####", renderedLines[0]);
        assertEquals("#AB@#", renderedLines[1]);
        assertEquals("#ab@#", renderedLines[2]);
        assertEquals("#####", renderedLines[3]);
    }

    @Test
    public void gameMapPutEntityAndPlayerIdsOrdering() {
        EList<Position> destinations = new BasicEList<>();
        GameMap map = factory.createPA22Helper().createGameMap1(3, 2, destinations, 0);

        Player player2 = factory.createPlayer();
        player2.setId(2);
        Player player0 = factory.createPlayer();
        player0.setId(0);

        map.putEntity(pos(0, 0), player2);
        map.putEntity(pos(2, 1), player0);
        assertTrue(map.getMap().get(pos(0, 0)) == player2);
        assertTrue(map.getMap().get(pos(2, 1)) == player0);

        EList<Integer> ids = map.getPlayerIds();
        assertEquals(2, ids.size());
        assertEquals(0, ids.get(0));
        assertEquals(2, ids.get(1));

        map.putEntity(pos(1, 0), factory.createWall());
        assertTrue(map.getMap().get(pos(1, 0)) instanceof Wall);

        Empty replacement = factory.createEmpty();
        map.putEntity(pos(1, 0), replacement);
        assertTrue(map.getMap().get(pos(1, 0)) == replacement);

        map.putEntity(pos(1, 0), null);
        assertNull(map.getMap().get(pos(1, 0)));
    }
}
