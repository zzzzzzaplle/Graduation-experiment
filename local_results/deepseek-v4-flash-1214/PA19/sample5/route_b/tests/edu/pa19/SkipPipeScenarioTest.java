package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SkipPipeScenarioTest {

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
    void skipPipeReplacesFrontAndCountsStepWithoutTouchingBoard() {
        Pipe first = game.getPipeQueue().peek();
        assertNotNull(first);

        game.skipPipe();

        assertEquals(1, game.getNumOfSteps());
        assertEquals(5, game.getPipeQueue().getPipeQueue().size());
        assertNotSame(first, game.getPipeQueue().peek());
        assertFalse(game.getPipeQueue().getPipeQueue().contains(first));
        assertTrue(game.getCellStack().getStack().isEmpty());
        assertNull(((FillableCell) game.getMap().getCell()[1][2]).getPipe());
        assertNull(((FillableCell) game.getMap().getCell()[1][3]).getPipe());

        Pipe second = game.getPipeQueue().peek();
        game.skipPipe();

        assertEquals(2, game.getNumOfSteps());
        assertEquals(5, game.getPipeQueue().getPipeQueue().size());
        assertNotSame(second, game.getPipeQueue().peek());
        assertFalse(game.getPipeQueue().getPipeQueue().contains(second));
        assertNull(((FillableCell) game.getMap().getCell()[1][2]).getPipe());
    }
}
