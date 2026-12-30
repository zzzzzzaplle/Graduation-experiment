package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LossDetectionScenarioTest {

    private static final String PATH_MAP =
            "#####\n" +
            "#>..<\n" +
            "#...#\n" +
            "#...#\n" +
            "#####";

    private static final String BLOCKED_SOURCE_MAP =
            "#####\n" +
            "#^..#\n" +
            "#...#\n" +
            "#...#\n" +
            "##^##";

    private Pa19Helper helper;

    @BeforeEach
    void setUp() {
        helper = Pa19Factory.eINSTANCE.createPa19Helper();
    }

    @Test
    void mapHasLostOnlyAfterAnActiveUpdateFillsNoNewPipe() {
        Map map = helper.mapFromString(5, 5, PATH_MAP);

        assertFalse(map.hasLost());
        map.fillTiles(-1);
        assertFalse(map.hasLost());
        map.fillTiles(0);
        assertFalse(map.hasLost());

        map.fillTiles(1);
        assertTrue(map.hasLost());
    }

    @Test
    void gameReportsLossAfterDelayEndsAndWaterAdvancesWithNoNewPipe() {
        Game game = helper.gameFromString(5, 5, 1, BLOCKED_SOURCE_MAP, null);

        assertFalse(game.hasLost());
        game.updateState();
        assertEquals(0, game.getDelayBar().getCurrentValue());
        assertTrue(game.getMap().getSourceCell().isFilled());
        assertFalse(game.hasLost());

        game.updateState();
        assertEquals(-1, game.getDelayBar().getCurrentValue());
        assertTrue(game.hasLost());
        assertEquals(0, game.getNumOfSteps());
        assertTrue(game.getCellStack().getStack().isEmpty());
    }
}
