package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class QueueStackMapBoundaryScenarioTest {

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
    void awayFromPlayableAreaOrNonFillableTargetsRejectPlacement() {
        Map map = helper.mapFromString(3, 5, "#####\n#>..<\n#####");
        Pipe pipe = helper.pipeFromString("HZ");
        Pipe other = helper.pipeFromString("VT");

        assertFalse(map.tryPlacePipe(0, 1, pipe));
        assertFalse(map.tryPlacePipe(1, 0, pipe));
        assertFalse(map.tryPlacePipe(1, 4, pipe));
        assertFalse(map.tryPlacePipe(3, 1, pipe));
        assertFalse(map.tryPlacePipe(1, 1, pipe));
        assertFalse(map.tryPlacePipe(1, 2, null));

        assertTrue(map.tryPlacePipe(1, 2, pipe));
        FillableCell cell = (FillableCell) map.getCell()[1][2];
        assertSame(pipe, cell.getPipe());
        assertEquals(PipePatterns.Unfilled.HORIZONTAL, cell.toSingleChar());
        assertFalse(map.tryPlacePipe(1, 2, other));
        assertSame(pipe, cell.getPipe());

        map.undo(coord(1, 2));
        assertNull(cell.getPipe());
        assertEquals('.', cell.toSingleChar());

        map.undo(null);
        map.undo(coord(1, 1));
        map.undo(coord(99, 99));
        assertInstanceOf(TerminationCell.class, map.getCell()[1][1]);
        assertEquals('.', cell.toSingleChar());
    }

    @Test
    void pipeConnectionsMatchShapeOpenings() {
        assertConnections("HZ", Direction.LEFT, Direction.RIGHT);
        assertConnections("VT", Direction.UP, Direction.DOWN);
        assertConnections("TL", Direction.UP, Direction.LEFT);
        assertConnections("TR", Direction.UP, Direction.RIGHT);
        assertConnections("BL", Direction.DOWN, Direction.LEFT);
        assertConnections("BR", Direction.DOWN, Direction.RIGHT);
        assertConnections("CR", Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT);
    }

    private void assertConnections(String rep, Direction... dirs) {
        Pipe pipe = helper.pipeFromString(rep);
        Set<Direction> actual = new HashSet<Direction>(pipe.getConnections());
        Set<Direction> expected = new HashSet<Direction>();
        for (Direction d : dirs) {
            expected.add(d);
        }
        assertEquals(expected, actual);
    }

    @Test
    void pipeQueuePeekConsumeUndoAndGeneration() {
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
        assertEquals(5, queue.getMaxGenLength());
        assertTrue(queue.getPipeQueue().isEmpty());

        Pipe generated = queue.generateNewPipe();
        assertNotNull(generated);
        assertFalse(generated.isFilled());
        assertTrue(PipeShape.VALUES.contains(generated.getShape()));
        assertNotSame(generated, queue.generateNewPipe());

        Pipe a = helper.pipeFromString("HZ");
        Pipe b = helper.pipeFromString("VT");
        queue.undo(a);
        assertEquals(1, queue.getPipeQueue().size());
        assertSame(a, queue.peek());
        queue.undo(b);
        assertEquals(2, queue.getPipeQueue().size());
        assertSame(b, queue.peek());
        assertSame(a, queue.getPipeQueue().get(1));

        queue.consume();
        assertEquals(5, queue.getPipeQueue().size());
        assertSame(a, queue.peek());
        assertNotSame(b, queue.peek());

        queue.undo(b);
        assertEquals(6, queue.getPipeQueue().size());
        assertSame(b, queue.peek());
    }

    @Test
    void cellStackTracksUndoCountOnlyForSuccessfulPops() {
        CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
        FillableCell c1 = helper.createFillableCell(coord(1, 1), null);
        FillableCell c2 = helper.createFillableCell(coord(1, 2), null);

        stack.push(c1);
        stack.push(c2);
        assertEquals(2, stack.getStack().size());
        assertEquals(0, stack.getUndoCount());

        assertSame(c2, stack.pop());
        assertEquals(1, stack.getStack().size());
        assertEquals(1, stack.getUndoCount());
        assertSame(c1, stack.pop());
        assertEquals(2, stack.getUndoCount());
        assertNull(stack.pop());
        assertEquals(2, stack.getUndoCount());
        assertTrue(stack.getStack().isEmpty());
    }
}
