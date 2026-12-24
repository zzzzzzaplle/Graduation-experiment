package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PlacePipeSuccessScenarioTest {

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
    void placePipeStoresFrontPipeAndAdvancesGameState() {
        Pipe front = game.getPipeQueue().peek();
        assertNotNull(front);
        FillableCell target = (FillableCell) game.getMap().getCell()[1][2];
        assertNull(target.getPipe());

        boolean placed = game.placePipe(1, 'B');

        assertTrue(placed);
        assertSame(front, target.getPipe());
        assertEquals(1, game.getNumOfSteps());
        assertEquals(1, game.getCellStack().getStack().size());
        assertSame(target, game.getCellStack().getStack().get(0));
        assertEquals(0, game.getCellStack().getUndoCount());
        assertEquals(5, game.getPipeQueue().getPipeQueue().size());
        assertNotSame(front, game.getPipeQueue().peek());
        assertEquals(PipePatterns.Unfilled.HORIZONTAL, target.toSingleChar());
    }

    @Test
    void placePipeUsesColumnLetterMappingAndLeftToRightBoardPlacement() {
        assertTrue(game.placePipe(1, 'B'));
        assertTrue(game.placePipe(1, 'C'));

        assertEquals(2, game.getNumOfSteps());
        assertEquals(2, game.getCellStack().getStack().size());
        assertNotNull(((FillableCell) game.getMap().getCell()[1][2]).getPipe());
        assertNotNull(((FillableCell) game.getMap().getCell()[1][3]).getPipe());
        assertNull(((FillableCell) game.getMap().getCell()[2][1]).getPipe());
        assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    }
}
