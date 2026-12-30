package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PlaceFailureScenarioTest {

    private Game game;
    private Pipe front;

    @BeforeEach
    void setUp() {
        game = ScenarioFixtures.game(ScenarioFixtures.FAILURE_MAP, 1,
                "HZ", "VT", "TL", "TR", "BL");
        front = game.getPipeQueue().peek();
    }

    @Test
    void failedPlacementsLeaveGameStateUnchanged() {
        assertFalse(game.placePipe(0, 'A'));
        assertFalse(game.placePipe(1, 'D'));
        assertFalse(game.placePipe(1, 'B'));
        assertFalse(game.placePipe(2, 'A'));
        assertFalse(game.placePipe(2, 'D'));
        assertFalse(game.placePipe(1, 'Z'));

        assertEquals(0, game.getNumOfSteps());
        assertEquals(0, game.getCellStack().getStack().size());
        assertEquals(5, game.getPipeQueue().getPipeQueue().size());
        assertSame(front, game.getPipeQueue().peek());
        assertNull(ScenarioFixtures.fillable(game, 1, 1).getPipe());
        assertNull(ScenarioFixtures.fillable(game, 1, 3).getPipe());
    }
}
