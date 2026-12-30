package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class WinLossScenarioTest {

    private static final String MAP =
            "#####\n" +
            "#...#\n" +
            "#>..#\n" +
            "#...#\n" +
            "#####";

    private Pa19Helper helper;

    @BeforeEach
    void setUp() {
        helper = Pa19Factory.eINSTANCE.createPa19Helper();
    }

    private Game gameWith(Cell[][] cells, int delay) {
        EList<Pipe> pipes = new BasicEList<Pipe>();
        pipes.add(helper.pipeFromString("HZ"));
        Game game = helper.createGame(5, 5, delay, cells, pipes);
        Map map = game.getMap();
        map.setSourceCell((TerminationCell) cells[2][1]);
        map.setSinkCell((TerminationCell) cells[2][4]);
        return game;
    }

    @Test
    void hasWonWhenConnectedPathExistsEvenBeforeWaterArrives() {
        Cell[][] cells = Deserializer.parseString(5, 5, MAP);
        ((FillableCell) cells[2][2]).setPipe(helper.pipeFromString("HZ"));
        ((FillableCell) cells[2][3]).setPipe(helper.pipeFromString("HZ"));
        Game game = gameWith(cells, 5);

        assertFalse(((FillableCell) cells[2][2]).getPipe().isFilled());
        assertTrue(game.getMap().checkPath());
        assertTrue(game.hasWon());
    }

    @Test
    void hasWonFalseWhenPathHasGap() {
        Cell[][] cells = Deserializer.parseString(5, 5, MAP);
        ((FillableCell) cells[2][2]).setPipe(helper.pipeFromString("HZ"));
        Game game = gameWith(cells, 5);

        assertFalse(game.getMap().checkPath());
        assertFalse(game.hasWon());
    }

    @Test
    void hasWonFalseWhenOrientationDisconnectsPipes() {
        Cell[][] cells = Deserializer.parseString(5, 5, MAP);
        ((FillableCell) cells[2][2]).setPipe(helper.pipeFromString("VT"));
        ((FillableCell) cells[2][3]).setPipe(helper.pipeFromString("HZ"));
        Game game = gameWith(cells, 5);

        assertFalse(game.hasWon());
    }

    @Test
    void hasLostAfterDelayEndsAndWaterFillsNoNewPipes() {
        Cell[][] cells = Deserializer.parseString(5, 5, MAP);
        Game game = gameWith(cells, 1);

        game.updateState();
        assertEquals(0, game.getDelayBar().getCurrentValue());
        assertFalse(game.hasLost());

        for (int i = 0; i < 4 && !game.hasLost(); i++) {
            game.updateState();
        }

        assertTrue(game.getDelayBar().distance() > 0);
        assertFalse(game.hasWon());
        assertTrue(game.hasLost());
    }
}
