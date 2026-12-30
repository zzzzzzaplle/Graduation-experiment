package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WinPathScenarioTest {

    private static final String PATH_MAP =
            "#####\n" +
            "#>..<\n" +
            "#...#\n" +
            "#...#\n" +
            "#####";

    private Pa19Helper helper;

    @BeforeEach
    void setUp() {
        helper = Pa19Factory.eINSTANCE.createPa19Helper();
    }

    private Coordinate coord(int row, int col) {
        Coordinate c = Pa19Factory.eINSTANCE.createCoordinate();
        c.setRow(row);
        c.setCol(col);
        return c;
    }

    @Test
    void mapCheckPathIgnoresFilledStateAndReflectsPlacementAndUndo() {
        Map map = helper.mapFromString(5, 5, PATH_MAP);
        assertFalse(map.checkPath());

        Pipe h1 = helper.pipeFromString("HZ");
        Pipe h2 = helper.pipeFromString("HZ");
        assertFalse(map.tryPlacePipe(1, 2, null));
        assertTrue(map.tryPlacePipe(1, 2, h1));
        assertFalse(map.checkPath());
        assertTrue(map.tryPlacePipe(1, 3, h2));
        assertTrue(map.checkPath());
        assertFalse(h1.isFilled());
        assertFalse(h2.isFilled());

        map.undo(coord(1, 2));
        assertNull(((FillableCell) map.getCell()[1][2]).getPipe());
        assertFalse(h1.isFilled());
        assertEquals(PipeShape.HORIZONTAL, h1.getShape());
        assertFalse(map.checkPath());

        assertTrue(map.tryPlacePipe(1, 2, h1));
        assertTrue(map.checkPath());
    }

    @Test
    void tryPlacePipeRejectsOutOfBoundsWallsAndTerminationCells() {
        Map map = helper.mapFromString(5, 5, PATH_MAP);
        Pipe p = helper.pipeFromString("HZ");

        assertFalse(map.tryPlacePipe(0, 2, p));
        assertFalse(map.tryPlacePipe(4, 2, p));
        assertFalse(map.tryPlacePipe(2, 0, p));
        assertFalse(map.tryPlacePipe(2, 4, p));
        assertFalse(map.tryPlacePipe(1, 1, p));
        assertFalse(map.tryPlacePipe(1, 4, p));
        assertFalse(map.tryPlacePipe(-1, 2, p));
        assertNull(((FillableCell) map.getCell()[1][2]).getPipe());
    }

    @Test
    void gameHasWonAfterPlacingCompletePathAndUndoBreaksIt() {
        EList<Pipe> pipes = new BasicEList<Pipe>();
        for (int i = 0; i < 5; i++) {
            pipes.add(helper.pipeFromString("HZ"));
        }
        Game game = helper.gameFromString(5, 5, 1, PATH_MAP, pipes);
        assertFalse(game.hasWon());

        assertTrue(game.placePipe(1, 'B'));
        assertFalse(game.hasWon());

        assertTrue(game.placePipe(1, 'C'));
        assertTrue(game.hasWon());

        assertTrue(game.undoStep());
        assertFalse(game.hasWon());
    }
}
