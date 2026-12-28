package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.emf.common.util.BasicEList;
import org.junit.jupiter.api.Test;

public class MapSetupAndRenderingTest {

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static GameState stateFrom(GameMap map) {
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setUndoQuota(map.getUndoLimit());
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(map.getMap());
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
        state.setHistory(new java.util.Stack<>());
        return state;
    }

    @Test
    public void parseMapYieldsAscendingPlayerIdsAndPutEntityReplacesCells() {
        String mapText = "0\n#######\n#B.A..#\n#b.a@@#\n#######";
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        GameMap map = helper.parseGameMap(mapText);

        assertEquals(java.util.List.of(0, 1), map.getPlayerIds());
        assertEquals(7, map.getMaxWidth());
        assertEquals(4, map.getMaxHeight());
        assertEquals(2, map.getDestinations().size());

        GameMap built = helper.createGameMap1(3, 2, new BasicEList<>(), -1);
        Position p = pos(1, 1);

        Wall wall = Pa22Factory.eINSTANCE.createWall();
        built.putEntity(p, wall);
        assertSame(wall, built.getMap().get(pos(1, 1)));

        Empty empty = Pa22Factory.eINSTANCE.createEmpty();
        built.putEntity(p, empty);
        assertSame(empty, built.getMap().get(pos(1, 1)));

        Box box = Pa22Factory.eINSTANCE.createBox();
        box.setPlayerId(3);
        built.putEntity(p, box);
        assertSame(box, built.getMap().get(pos(1, 1)));

        built.putEntity(p, null);
        assertNull(built.getMap().get(pos(1, 1)));
    }

    @Test
    public void renderWritesExactGridWithSymbolsDestinationsAndSpacesForAbsentCells() {
        String mapText = "0\n#####\n#A@a#\n###";
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        GameMap map = helper.parseGameMap(mapText);
        GameState state = stateFrom(map);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalRenderingEngine renderer = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        renderer.setOutputStream(new PrintStream(out));

        renderer.render(state);

        String expected = "#####\n#A@a#\n###  \n";
        String actual = new String(out.toByteArray(), StandardCharsets.UTF_8).replace("\r\n", "\n");
        assertEquals(expected, actual);
    }

    @Test
    public void renderShowsBoxLetterOnDestinationAndStateQueriesReturnExpectedValues() {
        String mapText = "0\n#####\n#Aa@#\n#####";
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        GameMap map = helper.parseGameMap(mapText);

        map.getMap().put(pos(1, 1), Pa22Factory.eINSTANCE.createEmpty());
        map.getMap().put(pos(2, 1), Pa22Factory.eINSTANCE.createEmpty());
        Box movedBox = Pa22Factory.eINSTANCE.createBox();
        movedBox.setPlayerId(0);
        map.getMap().put(pos(3, 1), movedBox);

        GameState state = stateFrom(map);

        assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
        assertEquals(0, ((Box) state.getEntity(pos(3, 1))).getPlayerId());
        assertNull(state.getEntity(pos(4, 1)));
        assertTrue(state.getEntity(pos(1, 1)) instanceof Empty);

        Position playerPosition = state.getPlayerPositionById(0);
        assertEquals(pos(1, 1), playerPosition);
        assertNull(state.getPlayerPositionById(1));
        assertNull(state.getPlayerPositionById(25));
        assertTrue(state.getPlayerPositionById(0) != null);
        assertTrue(state.getEntity(playerPosition) instanceof Player);
        assertEquals(0, ((Player) state.getEntity(playerPosition)).getId());

        assertEquals(1, state.getAllPlayerPositions().size());
        assertTrue(state.getAllPlayerPositions().contains(pos(1, 1)));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalRenderingEngine renderer = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        renderer.setOutputStream(new PrintStream(out));
        renderer.render(state);

        String expected = "#####\n#.Aa#\n#####\n";
        String actual = new String(out.toByteArray(), StandardCharsets.UTF_8).replace("\r\n", "\n");
        assertEquals(expected, actual);
    }
}
