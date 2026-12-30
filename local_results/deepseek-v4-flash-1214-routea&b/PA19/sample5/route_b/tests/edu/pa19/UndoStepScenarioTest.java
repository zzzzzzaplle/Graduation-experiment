package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UndoStepScenarioTest {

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
    void undoWithoutPlacementFailsAndLeavesStateUnchanged() {
        Pipe front = game.getPipeQueue().peek();

        assertFalse(game.undoStep());

        assertEquals(0, game.getNumOfSteps());
        assertEquals(0, game.getCellStack().getUndoCount());
        assertTrue(game.getCellStack().getStack().isEmpty());
        assertSame(front, game.getPipeQueue().peek());
        assertEquals(5, game.getPipeQueue().getPipeQueue().size());
        assertNull(((FillableCell) game.getMap().getCell()[1][2]).getPipe());
    }

    @Test
    void undoRestoresPipeToQueueFrontAndClearsBoardCell() {
        Pipe placedPipe = game.getPipeQueue().peek();
        assertTrue(game.placePipe(1, 'B'));
        FillableCell target = (FillableCell) game.getMap().getCell()[1][2];
        assertSame(placedPipe, target.getPipe());

        assertTrue(game.undoStep());

        assertNull(target.getPipe());
        assertSame(placedPipe, game.getPipeQueue().peek());
        assertEquals(6, game.getPipeQueue().getPipeQueue().size());
        assertEquals(1, game.getCellStack().getUndoCount());
        assertEquals(2, game.getNumOfSteps());
        assertTrue(game.getCellStack().getStack().isEmpty());

        assertFalse(game.undoStep());
        assertEquals(2, game.getNumOfSteps());
        assertEquals(1, game.getCellStack().getUndoCount());
    }

    @Test
    void undoRevertsOnlyMostRecentPlacement() {
        assertTrue(game.placePipe(1, 'B'));
        FillableCell cellB = (FillableCell) game.getMap().getCell()[1][2];
        Pipe pipeB = cellB.getPipe();
        assertTrue(game.placePipe(1, 'C'));
        FillableCell cellC = (FillableCell) game.getMap().getCell()[1][3];
        Pipe pipeC = cellC.getPipe();
        assertNotSame(pipeB, pipeC);

        assertTrue(game.undoStep());

        assertSame(pipeB, cellB.getPipe());
        assertNull(cellC.getPipe());
        assertSame(pipeC, game.getPipeQueue().peek());
        assertEquals(1, game.getCellStack().getStack().size());
        assertSame(cellB, game.getCellStack().getStack().get(0));
        assertEquals(1, game.getCellStack().getUndoCount());
        assertEquals(3, game.getNumOfSteps());
    }
}
