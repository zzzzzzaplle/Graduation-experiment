package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class PlacePipeSuccessAndFailureTest
{
    private static final String MAP =
        "WWWWW\n" +
        "W...W\n" +
        "W>..<\n" +
        "W...W\n" +
        "WWWWW";

    private Game newGame(EList<Pipe> pipes)
    {
        Pa19Helper helper = Pa19Factory.eINSTANCE.createPa19Helper();
        Map map = helper.mapFromString(5, 5, MAP);
        Game game = helper.createGame(5, 5, 0, map.getCell(), pipes);
        game.setMap(map);
        return game;
    }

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

    @Test
    public void test_01_place_pipe_success_and_failure_01()
    {
        EList<Pipe> pipes = fixedPipes();
        Game game = newGame(pipes);
        Pipe frontBefore = game.getPipeQueue().peek();
        FillableCell target = (FillableCell) game.getMap().getCell()[1][1];
        assertNull(target.getPipe());
        int stepsBefore = game.getNumOfSteps();

        assertTrue(game.placePipe(1, 'A'));

        assertSame(frontBefore, target.getPipe());
        assertFalse(game.getPipeQueue().getPipeQueue().contains(frontBefore));
        assertTrue(game.getPipeQueue().getPipeQueue().size() >= game.getPipeQueue().getMaxGenLength());
        assertEquals(1, game.getCellStack().getStack().size());
        assertSame(target, game.getCellStack().getStack().get(0));
        assertEquals(stepsBefore + 1, game.getNumOfSteps());
    }

    @Test
    public void test_01_place_pipe_success_and_failure_02()
    {
        Game game = newGame(fixedPipes());
        FillableCell target = (FillableCell) game.getMap().getCell()[1][1];
        Pipe occupying = Pa19Factory.eINSTANCE.createPipe();
        occupying.setShape(PipeShape.CROSS);
        target.setPipe(occupying);

        int queueSizeBefore = game.getPipeQueue().getPipeQueue().size();
        Pipe queueFrontBefore = game.getPipeQueue().peek();
        int stackSizeBefore = game.getCellStack().getStack().size();
        int stepsBefore = game.getNumOfSteps();

        assertFalse(game.placePipe(1, 'A'));

        assertSame(occupying, target.getPipe());
        assertEquals(queueSizeBefore, game.getPipeQueue().getPipeQueue().size());
        assertSame(queueFrontBefore, game.getPipeQueue().peek());
        assertEquals(stackSizeBefore, game.getCellStack().getStack().size());
        assertEquals(stepsBefore, game.getNumOfSteps());
    }
}
