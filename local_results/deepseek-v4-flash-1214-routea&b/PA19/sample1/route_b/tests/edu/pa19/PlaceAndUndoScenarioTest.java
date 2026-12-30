package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PlaceAndUndoScenarioTest {

    private static final String MAP =
            "#####\n" +
            "#...#\n" +
            "#>..#\n" +
            "#...#\n" +
            "#####";

    private Pa19Helper helper;
    private Pipe p1;
    private Pipe p2;
    private Pipe p3;
    private Game game;

    @BeforeEach
    void setUp() {
        helper = Pa19Factory.eINSTANCE.createPa19Helper();
        p1 = helper.pipeFromString("HZ");
        p2 = helper.pipeFromString("VT");
        p3 = helper.pipeFromString("CR");
        EList<Pipe> pipes = new BasicEList<Pipe>();
        pipes.add(p1);
        pipes.add(p2);
        pipes.add(p3);
        game = helper.gameFromString(5, 5, 3, MAP, pipes);
        Map map = game.getMap();
        map.setSourceCell((TerminationCell) map.getCell()[2][1]);
        map.setSinkCell((TerminationCell) map.getCell()[2][4]);
    }

    @Test
    void placePipeConsumesFrontPipeAndRecordsPlacement() {
        assertSame(p1, game.getPipeQueue().peek());

        boolean placed = game.placePipe(2, 'B');

        assertTrue(placed);
        FillableCell cell = (FillableCell) game.getMap().getCell()[2][2];
        assertSame(p1, cell.getPipe());
        assertSame(p2, game.getPipeQueue().peek());
        assertEquals(1, game.getNumOfSteps());
        assertEquals(1, game.getCellStack().getStack().size());
        assertSame(cell, game.getCellStack().getStack().get(0));
        assertEquals(PipePatterns.Unfilled.HORIZONTAL, cell.toSingleChar());
        assertEquals(0, game.getCellStack().getUndoCount());
    }

    @Test
    void filledPipeRendersFilledCharacter() {
        game.placePipe(2, 'B');
        FillableCell cell = (FillableCell) game.getMap().getCell()[2][2];
        cell.getPipe().setFilled(true);
        assertEquals(PipePatterns.Filled.HORIZONTAL, cell.toSingleChar());
    }

    @Test
    void failedPlacementLeavesGameStateUnchanged() {
        int stepsBefore = game.getNumOfSteps();
        int queueSizeBefore = game.getPipeQueue().getPipeQueue().size();

        assertFalse(game.placePipe(0, 'A'));
        assertFalse(game.placePipe(2, 'A'));
        assertFalse(game.placePipe(2, 'D'));
        assertFalse(game.placePipe(99, 'B'));

        assertEquals(stepsBefore, game.getNumOfSteps());
        assertEquals(queueSizeBefore, game.getPipeQueue().getPipeQueue().size());
        assertSame(p1, game.getPipeQueue().peek());
        assertTrue(game.getCellStack().getStack().isEmpty());
        assertNull(((FillableCell) game.getMap().getCell()[2][2]).getPipe());
    }

    @Test
    void placingOnOccupiedCellFailsWithoutFurtherChanges() {
        assertTrue(game.placePipe(2, 'B'));
        assertFalse(game.placePipe(2, 'B'));

        assertEquals(1, game.getNumOfSteps());
        assertSame(p2, game.getPipeQueue().peek());
        assertEquals(1, game.getCellStack().getStack().size());
        assertSame(p1, ((FillableCell) game.getMap().getCell()[2][2]).getPipe());
    }

    @Test
    void undoRestoresPipeToQueueFrontAndClearsBoard() {
        assertTrue(game.placePipe(2, 'B'));
        assertEquals(1, game.getNumOfSteps());

        boolean undone = game.undoStep();

        assertTrue(undone);
        FillableCell cell = (FillableCell) game.getMap().getCell()[2][2];
        assertNull(cell.getPipe());
        assertEquals('.', cell.toSingleChar());
        assertSame(p1, game.getPipeQueue().peek());
        assertEquals(2, game.getNumOfSteps());
        assertEquals(1, game.getCellStack().getUndoCount());
        assertTrue(game.getCellStack().getStack().isEmpty());
    }

    @Test
    void undoWithEmptyHistoryFailsAndLeavesStateUnchanged() {
        assertFalse(game.undoStep());

        assertEquals(0, game.getNumOfSteps());
        assertEquals(0, game.getCellStack().getUndoCount());
        assertSame(p1, game.getPipeQueue().peek());
        assertTrue(game.getCellStack().getStack().isEmpty());
    }
}
