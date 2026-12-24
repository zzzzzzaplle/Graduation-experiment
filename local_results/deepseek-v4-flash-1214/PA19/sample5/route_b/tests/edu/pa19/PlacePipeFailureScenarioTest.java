package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PlacePipeFailureScenarioTest {

    private static final String PATH_MAP =
            "#####\n" +
            "#>..<\n" +
            "#...#\n" +
            "#...#\n" +
            "#####";

    private Pa19Helper helper;
    private Game game;

    @BeforeEach
    void setUp() {
        helper = Pa19Factory.eINSTANCE.createPa19Helper();
        EList<Pipe> pipes = new BasicEList<Pipe>();
        for (int i = 0; i < 5; i++) {
            pipes.add(helper.pipeFromString("HZ"));
        }
        game = helper.gameFromString(5, 5, 2, PATH_MAP, pipes);
    }

    @Test
    void invalidTargetsLeaveGameStateUnchanged() {
        Pipe front = game.getPipeQueue().peek();
        assertEquals(5, game.getPipeQueue().getPipeQueue().size());

        assertFalse(game.placePipe(1, 'A'));
        assertFalse(game.placePipe(0, 'B'));
        assertFalse(game.placePipe(4, 'B'));
        assertFalse(game.placePipe(-1, 'B'));
        assertFalse(game.placePipe(1, 'E'));

        assertSame(front, game.getPipeQueue().peek());
        assertEquals(5, game.getPipeQueue().getPipeQueue().size());
        assertEquals(0, game.getNumOfSteps());
        assertTrue(game.getCellStack().getStack().isEmpty());
        assertEquals(0, game.getCellStack().getUndoCount());
        assertNull(((FillableCell) game.getMap().getCell()[1][2]).getPipe());
    }

    @Test
    void occupiedCellRejectsSecondPlacementWithoutChangingState() {
        assertTrue(game.placePipe(1, 'B'));
        FillableCell target = (FillableCell) game.getMap().getCell()[1][2];
        Pipe placedPipe = target.getPipe();
        Pipe currentFront = game.getPipeQueue().peek();
        int queueSize = game.getPipeQueue().getPipeQueue().size();

        assertFalse(game.placePipe(1, 'B'));

        assertSame(placedPipe, target.getPipe());
        assertSame(currentFront, game.getPipeQueue().peek());
        assertEquals(queueSize, game.getPipeQueue().getPipeQueue().size());
        assertEquals(1, game.getNumOfSteps());
        assertEquals(1, game.getCellStack().getStack().size());
        assertEquals(0, game.getCellStack().getUndoCount());
        assertNull(((FillableCell) game.getMap().getCell()[1][3]).getPipe());
    }
}
