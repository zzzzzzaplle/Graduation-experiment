package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DelayedWaterFlowWinScenarioTest {

    private Pa19Helper helper;

    @BeforeEach
    void setUp() {
        helper = Pa19Factory.eINSTANCE.createPa19Helper();
    }

    private Game createGame(int delay) {
        BasicEList<Pipe> pipes = new BasicEList<Pipe>();
        pipes.add(helper.pipeFromString("HZ"));
        pipes.add(helper.pipeFromString("HZ"));
        Game game = helper.gameFromString(3, 5, delay, "#####\n#>..<\n#####", pipes);
        game.setMap(helper.createMap(3, 5, game.getMap().getCell()));
        return game;
    }

    @Test
    void winIsDetectedIndependentlyOfWaterFillAndFlowIsDelayed() {
        Game game = createGame(2);
        assertFalse(game.hasWon());

        assertTrue(game.placePipe(1, 'B'));
        assertFalse(game.hasWon());
        assertTrue(game.placePipe(1, 'C'));
        assertTrue(game.hasWon());

        FillableCell pipe1 = (FillableCell) game.getMap().getCell()[1][2];
        FillableCell pipe2 = (FillableCell) game.getMap().getCell()[1][3];
        TerminationCell source = game.getMap().getSourceCell();
        TerminationCell sink = game.getMap().getSinkCell();

        assertEquals(2, game.getDelayBar().getCurrentValue());
        assertEquals(0, game.getDelayBar().distance());
        assertFalse(source.isFilled());
        assertFalse(pipe1.getPipe().isFilled());
        assertFalse(pipe2.getPipe().isFilled());

        game.updateState();
        assertEquals(1, game.getDelayBar().getCurrentValue());
        assertEquals(0, game.getDelayBar().distance());
        assertFalse(source.isFilled());
        assertFalse(pipe1.getPipe().isFilled());
        assertFalse(pipe2.getPipe().isFilled());

        game.updateState();
        assertEquals(0, game.getDelayBar().getCurrentValue());
        assertEquals(0, game.getDelayBar().distance());
        assertFalse(source.isFilled());
        assertFalse(pipe1.getPipe().isFilled());
        assertFalse(pipe2.getPipe().isFilled());

        game.updateState();
        assertEquals(-1, game.getDelayBar().getCurrentValue());
        assertEquals(1, game.getDelayBar().distance());
        assertTrue(source.isFilled());
        assertEquals(PipePatterns.Filled.RIGHT_ARROW, source.toSingleChar());
        assertTrue(pipe1.getPipe().isFilled());
        assertEquals(PipePatterns.Filled.HORIZONTAL, pipe1.toSingleChar());
        assertFalse(pipe2.getPipe().isFilled());
        assertFalse(sink.isFilled());

        game.updateState();
        assertEquals(2, game.getDelayBar().distance());
        assertTrue(pipe2.getPipe().isFilled());
        assertTrue(sink.isFilled());
        assertEquals(PipePatterns.Filled.LEFT_ARROW, sink.toSingleChar());
        assertFalse(game.hasLost());
        assertTrue(game.hasWon());
    }
}
