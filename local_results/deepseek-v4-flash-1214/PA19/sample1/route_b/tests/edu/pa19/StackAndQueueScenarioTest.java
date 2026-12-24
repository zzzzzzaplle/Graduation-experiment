package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class StackAndQueueScenarioTest {

    private Pa19Helper helper;

    @BeforeEach
    void setUp() {
        helper = Pa19Factory.eINSTANCE.createPa19Helper();
    }

    private FillableCell cell(int row, int col) {
        Coordinate coord = Pa19Factory.eINSTANCE.createCoordinate();
        coord.setRow(row);
        coord.setCol(col);
        return helper.createFillableCell(coord, null);
    }

    @Test
    void stackPopOnEmptyReturnsNullWithoutThrowing() {
        CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
        assertNull(stack.pop());
        assertNull(stack.pop());
        assertTrue(stack.getStack().isEmpty());
    }

    @Test
    void stackPushAndPopFollowLifoOrder() {
        CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
        FillableCell c1 = cell(1, 1);
        FillableCell c2 = cell(1, 2);

        stack.push(c1);
        stack.push(c2);
        assertEquals(2, stack.getStack().size());
        assertEquals(0, stack.getUndoCount());

        assertSame(c2, stack.pop());
        assertSame(c1, stack.pop());
        assertNull(stack.pop());
        assertTrue(stack.getStack().isEmpty());
        assertEquals(0, stack.getUndoCount());
    }

    @Test
    void undoCounterReportsStoredCount() {
        CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
        assertEquals(0, stack.getUndoCount());
        stack.setCount(3);
        assertEquals(3, stack.getUndoCount());
        stack.push(cell(2, 2));
        assertEquals(3, stack.getUndoCount());
    }

    @Test
    void queuePeekReturnsNullWhenEmptyAndDoesNotRemoveFront() {
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
        assertNull(queue.peek());

        Pipe p = helper.pipeFromString("HZ");
        queue.getPipeQueue().add(p);
        assertSame(p, queue.peek());
        assertSame(p, queue.peek());
        assertEquals(1, queue.getPipeQueue().size());
    }

    @Test
    void queueConsumeRemovesFrontAndRefillsToMaxLength() {
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
        int max = queue.getMaxGenLength();
        Pipe p = helper.pipeFromString("HZ");
        queue.getPipeQueue().add(p);

        queue.consume();

        assertEquals(max, queue.getPipeQueue().size());
        assertFalse(queue.getPipeQueue().contains(p));
        assertNotNull(queue.peek());
    }

    @Test
    void queueUndoRestoresPipeToFront() {
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
        Pipe p = helper.pipeFromString("BR");
        queue.getPipeQueue().add(helper.pipeFromString("HZ"));
        int sizeBefore = queue.getPipeQueue().size();

        queue.undo(p);

        assertSame(p, queue.peek());
        assertEquals(sizeBefore + 1, queue.getPipeQueue().size());
    }

    @Test
    void fillableCellRendersEmptyAndPipeStates() {
        FillableCell empty = cell(3, 3);
        assertEquals('.', empty.toSingleChar());

        Pipe pipe = helper.pipeFromString("CROSS");
        empty.setPipe(pipe);
        assertEquals(PipePatterns.Unfilled.CROSS, empty.toSingleChar());

        pipe.setFilled(true);
        assertEquals(PipePatterns.Filled.CROSS, empty.toSingleChar());
    }
}
