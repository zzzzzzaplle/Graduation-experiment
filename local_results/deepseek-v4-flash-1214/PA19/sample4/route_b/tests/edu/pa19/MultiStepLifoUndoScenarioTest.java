package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MultiStepLifoUndoScenarioTest {

    private Pa19Helper helper;

    @BeforeEach
    void setUp() {
        helper = Pa19Factory.eINSTANCE.createPa19Helper();
    }

    private Game createGame() {
        BasicEList<Pipe> pipes = new BasicEList<Pipe>();
        pipes.add(helper.pipeFromString("HZ"));
        pipes.add(helper.pipeFromString("VT"));
        pipes.add(helper.pipeFromString("CR"));
        Game game = helper.gameFromString(5, 5, 1,
                "#####\n#>..#\n#...#\n#..<#\n#####", pipes);
        game.setMap(helper.createMap(5, 5, game.getMap().getCell()));
        return game;
    }

    @Test
    void undoRestoresPipesAndCellsInLifoOrder() {
        Game game = createGame();
        Pipe first = game.getPipeQueue().getPipeQueue().get(0);
        assertEquals(PipeShape.HORIZONTAL, first.getShape());
        assertTrue(game.placePipe(1, 'B'));
        FillableCell cell1 = (FillableCell) game.getMap().getCell()[1][2];
        assertSame(first, cell1.getPipe());

        Pipe second = game.getPipeQueue().peek();
        assertEquals(PipeShape.VERTICAL, second.getShape());
        assertTrue(game.placePipe(2, 'C'));
        FillableCell cell2 = (FillableCell) game.getMap().getCell()[2][3];
        assertSame(second, cell2.getPipe());

        assertEquals(2, game.getNumOfSteps());
        assertEquals(2, game.getCellStack().getStack().size());
        assertSame(cell2, game.getCellStack().getStack().get(1));

        assertTrue(game.undoStep());
        assertNull(cell2.getPipe());
        assertEquals('.', cell2.toSingleChar());
        assertSame(cell1, game.getCellStack().getStack().get(0));
        assertEquals(1, game.getCellStack().getStack().size());
        assertEquals(1, game.getCellStack().getUndoCount());
        assertEquals(3, game.getNumOfSteps());
        assertSame(second, game.getPipeQueue().peek());

        assertTrue(game.undoStep());
        assertNull(cell1.getPipe());
        assertEquals('.', cell1.toSingleChar());
        assertEquals(0, game.getCellStack().getStack().size());
        assertEquals(2, game.getCellStack().getUndoCount());
        assertEquals(4, game.getNumOfSteps());
        assertSame(first, game.getPipeQueue().peek());

        assertFalse(game.undoStep());
        assertEquals(0, game.getCellStack().getStack().size());
        assertEquals(2, game.getCellStack().getUndoCount());
        assertEquals(4, game.getNumOfSteps());
        assertSame(first, game.getPipeQueue().peek());
        assertEquals(PipeShape.CROSS, game.getPipeQueue().getPipeQueue().get(2).getShape());
    }
}
