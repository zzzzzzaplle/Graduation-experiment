package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class CellStackHistoryScenarioTest {

    @Test
    void pushPopAreLifoAndPopOnEmptyReturnsNull() {
        Pa19Helper helper = ScenarioFixtures.helper();
        CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
        FillableCell c1 = helper.createFillableCell(ScenarioFixtures.coord(1, 1), null);
        FillableCell c2 = helper.createFillableCell(ScenarioFixtures.coord(1, 2), null);

        assertEquals(0, stack.getUndoCount());

        stack.push(c1);
        assertEquals(1, stack.getStack().size());
        assertSame(c1, stack.getStack().get(0));
        assertEquals(1, stack.getUndoCount());

        stack.push(c2);
        assertEquals(2, stack.getStack().size());
        assertSame(c2, stack.getStack().get(1));
        assertEquals(2, stack.getUndoCount());

        assertSame(c2, stack.pop());
        assertEquals(1, stack.getStack().size());
        assertEquals(2, stack.getUndoCount());

        assertSame(c1, stack.pop());
        assertEquals(0, stack.getStack().size());
        assertEquals(2, stack.getUndoCount());

        assertNull(stack.pop());
        assertEquals(2, stack.getUndoCount());
    }
}
