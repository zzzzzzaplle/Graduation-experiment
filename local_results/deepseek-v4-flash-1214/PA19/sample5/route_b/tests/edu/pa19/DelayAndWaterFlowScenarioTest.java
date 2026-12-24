package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DelayAndWaterFlowScenarioTest {

    private static final String PATH_MAP =
            "#####\n" +
            "#>..<\n" +
            "#...#\n" +
            "#...#\n" +
            "#####";

    private Pa19Helper helper;

    @BeforeEach
    void setUp() {
        helper = Pa19Factory.eINSTANCE.createPa19Helper();
    }

    private Coordinate coord(int row, int col) {
        Coordinate c = Pa19Factory.eINSTANCE.createCoordinate();
        c.setRow(row);
        c.setCol(col);
        return c;
    }

    @Test
    void delayBarCountsDownAndRevealsDistanceAfterPassingZero() {
        Game game = helper.gameFromString(5, 5, 2, PATH_MAP, null);
        DelayBar bar = game.getDelayBar();

        assertEquals(2, bar.getInitialValue());
        assertEquals(2, bar.getCurrentValue());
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
        assertEquals(2, bar.getInitialValue());
    }

    @Test
    void mapFillTilesExpandsBreadthFirstUpToDistance() {
        Map map = helper.mapFromString(5, 5, PATH_MAP);
        Pipe h1 = helper.pipeFromString("HZ");
        Pipe h2 = helper.pipeFromString("HZ");
        assertTrue(map.tryPlacePipe(1, 2, h1));
        assertTrue(map.tryPlacePipe(1, 3, h2));

        assertFalse(map.hasLost());
        map.fillTiles(-1);
        assertFalse(map.getSourceCell().isFilled());
        assertFalse(h1.isFilled());
        assertFalse(h2.isFilled());

        map.fillTiles(0);
        assertTrue(map.getSourceCell().isFilled());
        assertFalse(h1.isFilled());
        assertFalse(h2.isFilled());

        map.fillTiles(1);
        assertTrue(h1.isFilled());
        assertFalse(h2.isFilled());
        assertTrue(map.getFilledTiles().contains(coord(1, 2)));
        assertFalse(map.getFilledTiles().contains(coord(1, 3)));
        assertEquals(Integer.valueOf(1), map.getPrevFilledDistance());

        map.fillTiles(2);
        assertTrue(h2.isFilled());
        assertTrue(map.getFilledTiles().contains(coord(1, 3)));
        assertEquals(1, map.getFilledTiles().stream().filter(c -> c.equals(coord(1, 2))).count());

        map.fillTiles(10);
        assertTrue(map.getSinkCell().isFilled());
    }

    @Test
    void gameUpdateStateAdvancesWaterOneDistancePerRoundAfterDelay() {
        EList<Pipe> pipes = new BasicEList<Pipe>();
        for (int i = 0; i < 5; i++) {
            pipes.add(helper.pipeFromString("HZ"));
        }
        Game game = helper.gameFromString(5, 5, 1, PATH_MAP, pipes);
        Pipe h1 = helper.pipeFromString("HZ");
        Pipe h2 = helper.pipeFromString("HZ");
        assertTrue(game.getMap().tryPlacePipe(1, 2, h1));
        assertTrue(game.getMap().tryPlacePipe(1, 3, h2));

        game.updateState();
        assertEquals(0, game.getDelayBar().getCurrentValue());
        assertTrue(game.getMap().getSourceCell().isFilled());
        assertFalse(h1.isFilled());
        assertFalse(h2.isFilled());
        assertFalse(game.hasLost());

        game.updateState();
        assertEquals(-1, game.getDelayBar().getCurrentValue());
        assertTrue(h1.isFilled());
        assertFalse(h2.isFilled());
        assertFalse(game.hasLost());

        game.updateState();
        assertEquals(-2, game.getDelayBar().getCurrentValue());
        assertTrue(h2.isFilled());
        assertFalse(game.hasLost());

        assertEquals(0, game.getNumOfSteps());
        assertTrue(game.getCellStack().getStack().isEmpty());
        assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    }
}
