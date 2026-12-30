package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BoardRenderingScenarioTest {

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
    void fillableCellRendersEmptyOrPipeCharacterByFilledState() {
        FillableCell empty = Pa19Factory.eINSTANCE.createFillableCell();
        assertEquals('.', empty.toSingleChar());

        Pipe pipe = helper.pipeFromString("HZ");
        FillableCell cell = helper.createFillableCell(coord(1, 1), pipe);
        assertEquals(PipePatterns.Unfilled.HORIZONTAL, cell.toSingleChar());

        pipe.setFilled(true);
        assertEquals(PipePatterns.Filled.HORIZONTAL, cell.toSingleChar());
        assertSame(pipe, cell.getPipe());
    }

    @Test
    void pipeGetConnectionsReturnsOpenSidesForEveryShape() {
        assertConnections("HZ", Direction.LEFT, Direction.RIGHT);
        assertConnections("VT", Direction.UP, Direction.DOWN);
        assertConnections("TL", Direction.UP, Direction.LEFT);
        assertConnections("TR", Direction.UP, Direction.RIGHT);
        assertConnections("BL", Direction.DOWN, Direction.LEFT);
        assertConnections("BR", Direction.DOWN, Direction.RIGHT);
        assertConnections("CR", Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT);
    }

    private void assertConnections(String code, Direction... expected) {
        Pipe pipe = helper.pipeFromString(code);
        EList<Direction> connections = pipe.getConnections();
        assertEquals(expected.length, connections.size());
        for (Direction d : expected) {
            assertTrue(connections.contains(d), "missing " + d + " for " + code);
        }
        assertFalse(pipe.isFilled());
    }
}
