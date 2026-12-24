package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WinPathScenarioTest {

    @Test
    void hasWonDetectsConnectedSourceToSinkPathRegardlessOfFill() {
        Game game = ScenarioFixtures.game(ScenarioFixtures.SIMPLE_MAP, 1, "HZ", "HZ");

        assertFalse(game.hasWon());
        assertTrue(game.placePipe(2, 'B'));
        assertFalse(game.hasWon());

        assertTrue(game.placePipe(2, 'C'));
        assertTrue(game.hasWon());
        assertFalse(ScenarioFixtures.fillable(game, 2, 2).getPipe().isFilled());
        assertFalse(ScenarioFixtures.fillable(game, 2, 3).getPipe().isFilled());

        assertTrue(game.undoStep());
        assertFalse(game.hasWon());
    }
}
