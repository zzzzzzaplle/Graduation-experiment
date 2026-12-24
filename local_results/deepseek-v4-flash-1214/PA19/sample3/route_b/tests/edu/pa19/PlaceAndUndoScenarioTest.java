package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PlaceAndUndoScenarioTest {

    private Game game;
    private Pipe first;
    private Pipe second;

    @BeforeEach
    void setUp() {
        game = ScenarioFixtures.game(ScenarioFixtures.SIMPLE_MAP, 1,
                "HZ", "VT", "TL", "TR", "BL");
        first = game.getPipeQueue().peek();
        second = game.getPipeQueue().getPipeQueue().get(1);
    }

    @Test
    void placePipeSuccessUpdatesBoardQueueHistoryAndSteps() {
        assertTrue(game.placePipe(1, 'A'));

        FillableCell cell = ScenarioFixtures.fillable(game, 1, 1);
        assertSame(first, cell.getPipe());
        assertEquals(PipeShape.HORIZONTAL, cell.getPipe().getShape());

        assertEquals(5, game.getPipeQueue().getPipeQueue().size());
        assertSame(second, game.getPipeQueue().peek());

        assertEquals(1, game.getCellStack().getStack().size());
        assertSame(cell, game.getCellStack().getStack().get(0));
        assertEquals(1, game.getNumOfSteps());
    }

    @Test
    void undoStepRevertsPlacementAndRestoresPipeToQueueFront() {
        assertTrue(game.placePipe(1, 'A'));
        FillableCell cell = ScenarioFixtures.fillable(game, 1, 1);
        assertSame(first, cell.getPipe());

        assertTrue(game.undoStep());

        assertNull(cell.getPipe());
        assertSame(first, game.getPipeQueue().peek());
        assertEquals(6, game.getPipeQueue().getPipeQueue().size());
        assertEquals(0, game.getCellStack().getStack().size());
        assertEquals(2, game.getNumOfSteps());

        assertFalse(game.undoStep());
        assertEquals(2, game.getNumOfSteps());
        assertSame(first, game.getPipeQueue().peek());
    }
}
