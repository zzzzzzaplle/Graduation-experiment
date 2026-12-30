package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DelayAndWaterFlowScenarioTest {

    @Test
    void delayCountsDownThenWaterAdvancesOneFillDistancePerUpdate() {
        Game game = ScenarioFixtures.game(ScenarioFixtures.SIMPLE_MAP, 1, "HZ", "HZ");
        assertTrue(game.placePipe(2, 'B'));
        assertTrue(game.placePipe(2, 'C'));

        DelayBar delay = game.getDelayBar();
        FillableCell cellB = ScenarioFixtures.fillable(game, 2, 2);
        FillableCell cellC = ScenarioFixtures.fillable(game, 2, 3);

        assertEquals(1, delay.getCurrentValue());
        assertEquals(1, delay.distance());

        game.updateState();

        assertEquals(0, delay.getCurrentValue());
        assertEquals(0, delay.distance());
        assertFalse(game.getMap().getSourceCell().isFilled());
        assertFalse(cellB.getPipe().isFilled());

        game.updateState();

        assertEquals(-1, delay.getCurrentValue());
        assertEquals(1, delay.distance());
        assertTrue(game.getMap().getSourceCell().isFilled());
        assertTrue(cellB.getPipe().isFilled());
        assertFalse(cellC.getPipe().isFilled());

        game.updateState();

        assertEquals(-2, delay.getCurrentValue());
        assertEquals(2, delay.distance());
        assertTrue(cellB.getPipe().isFilled());
        assertTrue(cellC.getPipe().isFilled());
    }
}
