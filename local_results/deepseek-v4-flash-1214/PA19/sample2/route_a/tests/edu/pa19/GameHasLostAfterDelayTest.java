package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class GameHasLostAfterDelayTest
{
    private static final String MAP =
        "WWWWW\n" +
        "W...W\n" +
        "W>..<\n" +
        "W...W\n" +
        "WWWWW";

    private Game newGame(int delay)
    {
        Pa19Helper helper = Pa19Factory.eINSTANCE.createPa19Helper();
        Map map = helper.mapFromString(5, 5, MAP);
        EList<Pipe> pipes = null;
        Game game = helper.createGame(5, 5, delay, map.getCell(), pipes);
        game.setMap(map);
        return game;
    }

    @Test
    public void test_13_game_has_lost_after_delay_01()
    {
        Game game = newGame(0);
        int currentBefore = game.getDelayBar().getCurrentValue();

        game.updateState();

        assertEquals(currentBefore - 1, game.getDelayBar().getCurrentValue());
        assertTrue(game.getDelayBar().distance() > 0);
        assertTrue(game.hasLost());
        assertEquals(currentBefore - 1, game.getDelayBar().getCurrentValue());
    }

    @Test
    public void test_13_game_has_lost_after_delay_02()
    {
        Game game = newGame(0);
        int currentBefore = game.getDelayBar().getCurrentValue();
        int stepsBefore = game.getNumOfSteps();

        assertFalse(game.hasLost());

        assertEquals(currentBefore, game.getDelayBar().getCurrentValue());
        assertEquals(stepsBefore, game.getNumOfSteps());
    }
}
