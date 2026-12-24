package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LossConditionScenarioTest {

    @Test
    void hasLostBecomesTrueWhenWaterAdvancesButFillsNoNewPipe() {
        Game game = ScenarioFixtures.game(ScenarioFixtures.SIMPLE_MAP, 1,
                "HZ", "HZ", "HZ", "HZ", "HZ");
        assertTrue(game.placePipe(1, 'C'));

        assertFalse(game.hasLost());

        game.updateState();
        assertFalse(game.hasLost());

        game.updateState();
        assertTrue(game.hasLost());
        assertTrue(game.getMap().getSourceCell().isFilled());
        assertFalse(ScenarioFixtures.fillable(game, 1, 3).getPipe().isFilled());
    }
}
