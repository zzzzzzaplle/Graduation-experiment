package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PlaceSkipUndoScenarioTest {

    private Pa19Helper helper;

    @BeforeEach
    void setUp() {
        helper = Pa19Factory.eINSTANCE.createPa19Helper();
    }

    private Game createGame(int rows, int cols, int delay, String rep, Pipe... pipes) {
        BasicEList<Pipe> queuePipes = new BasicEList<Pipe>();
        for (Pipe p : pipes) {
            queuePipes.add(p);
        }
        Game game = helper.gameFromString(rows, cols, delay, rep, queuePipes);
        game.setMap(helper.createMap(rows, cols, game.getMap().getCell()));
        return game;
    }

    @Test
    void placeSkipUndoRoundTrip() {
        Pipe front = helper.pipeFromString("HZ");
        Pipe second = helper.pipeFromString("VT");
        Game game = createGame(3, 5, 2, "#####\n#>..<\n#####", front, second);

        assertSame(front, game.getPipeQueue().peek());
        assertEquals(0, game.getNumOfSteps());

        assertFalse(game.placePipe(1, 'A'));
        assertFalse(game.placePipe(0, 'B'));
        assertFalse(game.placePipe(1, 'D'));
        assertFalse(game.placePipe(1, 'E'));
        assertEquals(0, game.getNumOfSteps());
        assertEquals(0, game.getCellStack().getStack().size());
        assertSame(front, game.getPipeQueue().peek());

        assertTrue(game.placePipe(1, 'B'));
        FillableCell cell = (FillableCell) game.getMap().getCell()[1][2];
        assertSame(front, cell.getPipe());
        assertEquals(PipePatterns.Unfilled.HORIZONTAL, cell.toSingleChar());
        assertEquals(1, game.getNumOfSteps());
        assertEquals(1, game.getCellStack().getStack().size());
        assertSame(cell, game.getCellStack().getStack().get(0));
        assertSame(second, game.getPipeQueue().peek());

        assertFalse(game.placePipe(1, 'B'));
        assertEquals(1, game.getNumOfSteps());
        assertEquals(1, game.getCellStack().getStack().size());
        assertSame(front, cell.getPipe());
        assertSame(second, game.getPipeQueue().peek());

        game.skipPipe();
        assertEquals(2, game.getNumOfSteps());
        assertEquals(1, game.getCellStack().getStack().size());
        assertSame(front, cell.getPipe());
        assertEquals(5, game.getPipeQueue().getPipeQueue().size());
        assertNotSame(second, game.getPipeQueue().peek());
        assertNotNull(game.getPipeQueue().peek());

        assertTrue(game.undoStep());
        assertEquals(3, game.getNumOfSteps());
        assertNull(cell.getPipe());
        assertEquals('.', cell.toSingleChar());
        assertSame(front, game.getPipeQueue().peek());
        assertEquals(1, game.getCellStack().getUndoCount());
        assertTrue(game.getCellStack().getStack().isEmpty());
        assertEquals(6, game.getPipeQueue().getPipeQueue().size());

        assertFalse(game.undoStep());
        assertEquals(3, game.getNumOfSteps());
        assertEquals(1, game.getCellStack().getUndoCount());
        assertSame(front, game.getPipeQueue().peek());
    }
}
