package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DelayAndWaterFlowScenarioTest {

    private static final String MAP =
            "#####\n" +
            "#...#\n" +
            "#>..#\n" +
            "#...#\n" +
            "#####";

    private Pa19Helper helper;

    @BeforeEach
    void setUp() {
        helper = Pa19Factory.eINSTANCE.createPa19Helper();
    }

    private Cell[][] baseCells() {
        return Deserializer.parseString(5, 5, MAP);
    }

    private Game gameWith(Cell[][] cells, int delay) {
        EList<Pipe> pipes = new BasicEList<Pipe>();
        Pipe first = helper.pipeFromString("HZ");
        pipes.add(first);
        Game game = helper.createGame(5, 5, delay, cells, pipes);
        Map map = game.getMap();
        map.setSourceCell((TerminationCell) cells[2][1]);
        map.setSinkCell((TerminationCell) cells[2][4]);
        return game;
    }

    @Test
    void delayBarCountsDownAndDistanceStaysZeroUntilDelayEnds() {
        Game game = gameWith(baseCells(), 2);
        DelayBar bar = game.getDelayBar();
        assertEquals(2, bar.getCurrentValue());
        assertEquals(2, bar.getInitialValue());
        assertEquals(0, bar.distance());

        bar.countdown();
        assertEquals(1, bar.getCurrentValue());
        assertEquals(0, bar.distance());

        bar.countdown();
        assertEquals(0, bar.getCurrentValue());
        assertEquals(0, bar.distance());

        bar.countdown();
        assertEquals(-1, bar.getCurrentValue());
        assertEquals(1, bar.distance());

        bar.countdown();
        assertEquals(-2, bar.getCurrentValue());
        assertEquals(2, bar.distance());
    }

    @Test
    void fillTilesFillsMutuallyConnectedReachablePipesOnly() {
        Cell[][] cells = baseCells();
        FillableCell connected1 = (FillableCell) cells[2][2];
        FillableCell connected2 = (FillableCell) cells[2][3];
        FillableCell isolated = (FillableCell) cells[1][1];
        connected1.setPipe(helper.pipeFromString("HZ"));
        connected2.setPipe(helper.pipeFromString("HZ"));
        isolated.setPipe(helper.pipeFromString("HZ"));

        Game game = gameWith(cells, 2);
        Map map = game.getMap();

        map.fillTiles(10);

        assertTrue(map.getSourceCell().isFilled());
        assertTrue(connected1.getPipe().isFilled());
        assertTrue(connected2.getPipe().isFilled());
        assertFalse(isolated.getPipe().isFilled());
        assertNotNull(map.getFilledTiles());
        assertFalse(map.getFilledTiles().isEmpty());
    }

    @Test
    void nonMatchingOrientationBlocksWaterFlow() {
        Cell[][] cells = baseCells();
        FillableCell verticalAtGap = (FillableCell) cells[2][2];
        FillableCell horizontalBeyond = (FillableCell) cells[2][3];
        verticalAtGap.setPipe(helper.pipeFromString("VT"));
        horizontalBeyond.setPipe(helper.pipeFromString("HZ"));

        Game game = gameWith(cells, 2);
        Map map = game.getMap();

        map.fillTiles(10);

        assertTrue(map.getSourceCell().isFilled());
        assertFalse(verticalAtGap.getPipe().isFilled());
        assertFalse(horizontalBeyond.getPipe().isFilled());
        assertFalse(map.checkPath());
    }

    @Test
    void gameUpdateStateAdvanceWaterAfterDelayAndFillsPipesOverTime() {
        Cell[][] cells = baseCells();
        FillableCell first = (FillableCell) cells[2][2];
        FillableCell second = (FillableCell) cells[2][3];
        first.setPipe(helper.pipeFromString("HZ"));
        second.setPipe(helper.pipeFromString("HZ"));
        Game game = gameWith(cells, 1);

        game.updateState();
        assertFalse(first.getPipe().isFilled());
        assertFalse(second.getPipe().isFilled());

        int guard = 0;
        while (game.getDelayBar().distance() == 0 && guard++ < 5) {
            game.updateState();
        }
        assertTrue(game.getDelayBar().distance() > 0);
        assertTrue(first.getPipe().isFilled());

        guard = 0;
        while (!second.getPipe().isFilled() && guard++ < 5) {
            game.updateState();
        }
        assertTrue(second.getPipe().isFilled());
    }

    @Test
    void pipeConnectionsReflectShape() {
        Pipe hz = helper.pipeFromString("HZ");
        assertTrue(hz.getConnections().contains(Direction.LEFT));
        assertTrue(hz.getConnections().contains(Direction.RIGHT));
        assertEquals(2, hz.getConnections().size());

        Pipe cross = helper.pipeFromString("CR");
        assertTrue(cross.getConnections().contains(Direction.UP));
        assertTrue(cross.getConnections().contains(Direction.DOWN));
        assertTrue(cross.getConnections().contains(Direction.LEFT));
        assertTrue(cross.getConnections().contains(Direction.RIGHT));

        Pipe corner = helper.pipeFromString("TL");
        assertTrue(corner.getConnections().contains(Direction.UP));
        assertTrue(corner.getConnections().contains(Direction.LEFT));
    }
}
