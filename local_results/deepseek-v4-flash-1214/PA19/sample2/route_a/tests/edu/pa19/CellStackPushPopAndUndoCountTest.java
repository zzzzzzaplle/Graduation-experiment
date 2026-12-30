package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class CellStackPushPopAndUndoCountTest
{
    private FillableCell newCell()
    {
        return Pa19Factory.eINSTANCE.createFillableCell();
    }

    @Test
    public void test_07_cell_stack_push_pop_and_undo_count_01()
    {
        CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
        FillableCell cell = newCell();
        int countBefore = stack.getCount();

        stack.push(cell);

        assertEquals(1, stack.getStack().size());
        assertSame(cell, stack.getStack().get(0));
        assertEquals(countBefore, stack.getCount());

        FillableCell popped = stack.pop();

        assertSame(cell, popped);
        assertTrue(stack.getStack().isEmpty());
        assertEquals(countBefore + 1, stack.getCount());

        int undoCount = stack.getUndoCount();
        assertEquals(stack.getCount(), undoCount);
        assertTrue(undoCount >= 0);
        assertEquals(0, stack.getStack().size());

        assertNull(stack.pop());
        assertTrue(stack.getStack().isEmpty());
        assertEquals(undoCount, stack.getCount());
    }

    @Test
    public void test_07_cell_stack_push_pop_and_undo_count_02()
    {
        CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
        FillableCell cell1 = newCell();

        stack.push(cell1);
        assertEquals(1, stack.getStack().size());
        assertSame(cell1, stack.getStack().get(0));
        assertEquals(0, stack.getCount());

        FillableCell popped1 = stack.pop();
        assertSame(cell1, popped1);
        assertTrue(stack.getStack().isEmpty());
        assertEquals(1, stack.getCount());

        int undoCount = stack.getUndoCount();
        assertEquals(stack.getCount(), undoCount);
        assertTrue(undoCount >= 0);
        assertEquals(0, stack.getStack().size());

        FillableCell cell2 = newCell();
        stack.push(cell2);
        FillableCell popped2 = stack.pop();
        assertSame(cell2, popped2);
        assertTrue(stack.getStack().isEmpty());
        assertEquals(2, stack.getCount());

        FillableCell cell3 = newCell();
        stack.push(cell3);
        FillableCell popped3 = stack.pop();
        assertSame(cell3, popped3);
        assertEquals(0, stack.getStack().size());
        assertEquals(3, stack.getCount());
    }
}
