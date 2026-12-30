package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class PlaceAndUndoStepTest
{
    private static final String MAP =
        "WWWWW\n" +
        "W...W\n" +
        "W>..<\n" +
        "W...W\n" +
        "WWWWW";

    private EList<Pipe> fixedPipes()
    {
        Pa19Helper helper = Pa19Factory.eINSTANCE.createPa19Helper();
        EList<Pipe> pipes = new BasicEList<Pipe>();
        pipes.add(helper.pipeFromString("HZ"));
        pipes.add(helper.pipeFromString("VT"));
        pipes.add(helper.pipeFromString("TL"));
        pipes.add(helper.pipeFromString("TR"));
        pipes.add(helper.pipeFromString("BL"));
        return pipes;
    }

    private Game newGame()
    {
        Pa19Helper helper = Pa19Factory.eINSTANCE.createPa19Helper();
        Map map = helper.mapFromString(5, 5, MAP);
        Game game = helper.createGame(5, 5, 0, map.getCell(), fixedPipes());
        game.setMap(map);
        return game;
    }

    @Test
    public void test_02_place_and_undo_step_01()
    {
        Game game = newGame();
        FillableCell target = (FillableCell) game.getMap().getCell()[1][1];
        Pipe placed = game.getPipeQueue().peek();

        assertTrue(game.placePipe(1, 'A'));
        assertNotNull(target.getPipe());
        assertEquals(1, game.getNumOfSteps());

        assertTrue(game.undoStep());

        assertNull(target.getPipe());
        assertSame(placed, game.getPipeQueue().getPipeQueue().get(0));
        assertEquals(2, game.getNumOfSteps());
        assertEquals(1, game.getCellStack().getUndoCount());
        assertTrue(game.getCellStack().getStack().isEmpty());

        int stepsBefore = game.getNumOfSteps();
        int queueSizeBefore = game.getPipeQueue().getPipeQueue().size();
        int undoCountBefore = game.getCellStack().getUndoCount();

        assertFalse(game.undoStep());

        assertNull(target.getPipe());
        assertEquals(queueSizeBefore, game.getPipeQueue().getPipeQueue().size());
        assertEquals(undoCountBefore, game.getCellStack().getUndoCount());
        assertEquals(stepsBefore, game.getNumOfSteps());
    }

    @Test
    public void test_02_place_and_undo_step_02()
    {
        Game game = newGame();
        FillableCell target = (FillableCell) game.getMap().getCell()[1][1];
        int stepsBefore = game.getNumOfSteps();
        int queueSizeBefore = game.getPipeQueue().getPipeQueue().size();
        int undoCountBefore = game.getCellStack().getUndoCount();

        assertFalse(game.undoStep());

        assertNull(target.getPipe());
        assertEquals(queueSizeBefore, game.getPipeQueue().getPipeQueue().size());
        assertEquals(undoCountBefore, game.getCellStack().getUndoCount());
        assertEquals(stepsBefore, game.getNumOfSteps());
    }
}
