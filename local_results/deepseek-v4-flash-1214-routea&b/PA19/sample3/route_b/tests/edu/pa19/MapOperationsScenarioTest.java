package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MapOperationsScenarioTest {

    @Test
    void mapPlaceUndoFillPathAndLossOperations() {
        Pa19Helper helper = ScenarioFixtures.helper();
        Map map = helper.mapFromString(5, 5, ScenarioFixtures.SIMPLE_MAP);

        assertNotNull(map.getSourceCell());
        assertNotNull(map.getSinkCell());

        Pipe h1 = helper.pipeFromString("HZ");
        assertTrue(map.tryPlacePipe(1, 1, h1));
        FillableCell cell11 = (FillableCell) map.getCell()[1][1];
        assertSame(h1, cell11.getPipe());
        assertFalse(map.tryPlacePipe(1, 1, helper.pipeFromString("VT")));
        assertFalse(map.tryPlacePipe(0, 1, helper.pipeFromString("HZ")));

        map.undo(ScenarioFixtures.coord(1, 1));
        assertNull(cell11.getPipe());

        Pipe hB = helper.pipeFromString("HZ");
        Pipe hC = helper.pipeFromString("HZ");
        assertTrue(map.tryPlacePipe(2, 2, hB));
        assertTrue(map.tryPlacePipe(2, 3, hC));
        assertTrue(map.checkPath());

        map.fillTiles(1);
        assertTrue(map.getSourceCell().isFilled());
        FillableCell cellB = (FillableCell) map.getCell()[2][2];
        FillableCell cellC = (FillableCell) map.getCell()[2][3];
        assertTrue(cellB.getPipe().isFilled());
        assertFalse(cellC.getPipe().isFilled());

        map.fillTiles(2);
        assertTrue(cellC.getPipe().isFilled());
        assertEquals(Integer.valueOf(2), map.getPrevFilledDistance());
        assertTrue(map.getFilledTiles().size() >= 2);
        assertFalse(map.hasLost());

        map.undo(ScenarioFixtures.coord(2, 3));
        assertFalse(map.checkPath());
    }
}
