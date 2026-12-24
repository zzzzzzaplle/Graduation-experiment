package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CellStackHistoryScenarioTest {

    @Test
    void pushPopIsLifoAndUndoCountOnlyIncrementsOnSuccessfulPop() {
        CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
        FillableCell cellA = Pa19Factory.eINSTANCE.createFillableCell();
        FillableCell cellB = Pa19Factory.eINSTANCE.createFillableCell();

        assertEquals(0, stack.getUndoCount());
        stack.push(cellA);
        stack.push(cellB);

        assertEquals(2, stack.getStack().size());
        assertEquals(0, stack.getUndoCount());

        assertSame(cellB, stack.pop());
        assertEquals(1, stack.getUndoCount());
        assertEquals(1, stack.getStack().size());

        assertSame(cellA, stack.pop());
        assertEquals(2, stack.getUndoCount());
        assertTrue(stack.getStack().isEmpty());

        assertNull(stack.pop());
        assertEquals(2, stack.getUndoCount());
        assertTrue(stack.getStack().isEmpty());
    }
}
