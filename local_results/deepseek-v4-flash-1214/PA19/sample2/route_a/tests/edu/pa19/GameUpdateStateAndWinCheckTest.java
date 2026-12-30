package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class GameUpdateStateAndWinCheckTest
{
    private static final String WIN_MAP =
        "WWWWW\n" +
        "W...W\n" +
        "W>..<\n" +
        "W...W\n" +
        "WWWWW";

    private static final String OPEN_MAP =
        "WWWWW\n" +
        "W...W\n" +
        "W>..<\n" +
        "W...W\n" +
        "WWWWW";

    private Game newGame(String mapRep, int delay, boolean withWinningPath)
    {
        Pa19Helper helper = Pa19Factory.eINSTANCE.createPa19Helper();
        Map map = helper.mapFromString(5, 5, mapRep);
        if (withWinningPath)
        {
            Pipe pipe22 = helper.pipeFromString("HZ");
            Pipe pipe23 = helper.pipeFromString("HZ");
            ((FillableCell) map.getCell()[2][2]).setPipe(pipe22);
            ((FillableCell) map.getCell()[2][3]).setPipe(pipe23);
        }
        EList<Pipe> pipes = null;
        Game game = helper.createGame(5, 5, delay, map.getCell(), pipes);
        game.setMap(map);
        return game;
    }

    @Test
    public void test_12_game_update_state_and_win_check_01()
    {
        Game game = newGame(WIN_MAP, 1, true);
        int initialBefore = game.getDelayBar().getInitialValue();

        int distance = game.getDelayBar().distance();

        assertEquals(0, distance);
        assertTrue(distance >= 0);
        assertEquals(initialBefore, game.getDelayBar().getInitialValue());

        int stepsBefore = game.getNumOfSteps();
        assertTrue(game.hasWon());
        assertEquals(stepsBefore, game.getNumOfSteps());
    }

    @Test
    public void test_12_game_update_state_and_win_check_02()
    {
        Game game = newGame(OPEN_MAP, 1, false);
        int initialBefore = game.getDelayBar().getInitialValue();

        int distance = game.getDelayBar().distance();

        assertEquals(0, distance);
        assertTrue(distance >= 0);
        assertEquals(initialBefore, game.getDelayBar().getInitialValue());

        int stepsBefore = game.getNumOfSteps();
        assertFalse(game.hasWon());
        assertEquals(stepsBefore, game.getNumOfSteps());
    }

    @Test
    public void test_12_game_update_state_and_win_check_03()
    {
        Game game = newGame(WIN_MAP, 0, true);
        int initialBefore = game.getDelayBar().getInitialValue();
        int currentBefore = game.getDelayBar().getCurrentValue();

        game.updateState();

        assertEquals(currentBefore - 1, game.getDelayBar().getCurrentValue());
        int distance = game.getDelayBar().distance();
        assertTrue(distance > 0);
        assertEquals(initialBefore, game.getDelayBar().getInitialValue());
        assertTrue(((FillableCell) game.getMap().getCell()[2][2]).getPipe().isFilled());

        int stepsBefore = game.getNumOfSteps();
        assertTrue(game.hasWon());
        assertEquals(stepsBefore, game.getNumOfSteps());
    }
}
