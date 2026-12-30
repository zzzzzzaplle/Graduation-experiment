package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SkipAndEmptyUndoScenarioTest {

    private Game game;

    @BeforeEach
    void setUp() {
        game = ScenarioFixtures.game(ScenarioFixtures.SIMPLE_MAP, 1,
                "HZ", "VT", "TL", "TR", "BL");
    }

    @Test
    void skipPipeConsumesFrontAndIncrementsSteps() {
        Pipe second = game.getPipeQueue().getPipeQueue().get(1);
        game.skipPipe();

        assertEquals(1, game.getNumOfSteps());
        assertEquals(5, game.getPipeQueue().getPipeQueue().size());
        assertSame(second, game.getPipeQueue().peek());
        assertEquals(0, game.getCellStack().getStack().size());
    }

    @Test
    void undoStepOnEmptyHistoryReturnsFalseWithoutChangingState() {
        game.skipPipe();
        Pipe currentFront = game.getPipeQueue().peek();
        int stepsBefore = game.getNumOfSteps();

        assertFalse(game.undoStep());

        assertEquals(stepsBefore, game.getNumOfSteps());
        assertSame(currentFront, game.getPipeQueue().peek());
        assertEquals(0, game.getCellStack().getStack().size());
    }
}
