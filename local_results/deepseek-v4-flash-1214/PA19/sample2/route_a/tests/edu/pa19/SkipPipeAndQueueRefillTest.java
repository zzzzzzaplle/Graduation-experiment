package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class SkipPipeAndQueueRefillTest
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

    private void skipAndCheck(Game game)
    {
        Pipe frontBefore = game.getPipeQueue().peek();
        int stepsBefore = game.getNumOfSteps();

        game.skipPipe();

        assertFalse(game.getPipeQueue().getPipeQueue().contains(frontBefore));
        assertTrue(game.getPipeQueue().getPipeQueue().size() >= game.getPipeQueue().getMaxGenLength());
        assertEquals(stepsBefore + 1, game.getNumOfSteps());
    }

    @Test
    public void test_03_skip_pipe_and_queue_refill_01()
    {
        Game game = newGame();
        skipAndCheck(game);
    }

    @Test
    public void test_03_skip_pipe_and_queue_refill_02()
    {
        Game game = newGame();
        skipAndCheck(game);
        skipAndCheck(game);
    }
}
