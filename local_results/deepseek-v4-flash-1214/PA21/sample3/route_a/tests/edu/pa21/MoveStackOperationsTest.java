package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MoveStackOperationsTest {

    private MoveStack newStack() {
        final MoveStack stack = Pa21Factory.eINSTANCE.createMoveStack();
        final Alive aliveMove1 = Pa21Factory.eINSTANCE.createAlive();
        aliveMove1.setNewPosition(TestFixtures.position(0, 1));
        final Alive aliveMove2 = Pa21Factory.eINSTANCE.createAlive();
        aliveMove2.setNewPosition(TestFixtures.position(0, 2));

        assertTrue(stack.isEmpty());
        assertTrue(stack.getMoves().isEmpty());
        assertEquals(0, stack.getPopCount());

        stack.push(aliveMove1);
        assertFalse(stack.isEmpty());
        assertEquals(1, stack.getMoves().size());
        assertSame(aliveMove1, stack.getMoves().get(0));
        assertEquals(0, stack.getPopCount());

        stack.push(aliveMove2);
        assertEquals(2, stack.getMoves().size());
        assertSame(aliveMove2, stack.getMoves().get(1));
        assertEquals(0, stack.getPopCount());

        assertSame(aliveMove2, stack.peek());
        assertEquals(2, stack.getMoves().size());
        assertEquals(0, stack.getPopCount());

        assertSame(aliveMove2, stack.pop());
        assertEquals(1, stack.getMoves().size());
        assertEquals(1, stack.getPopCount());
        assertSame(aliveMove1, stack.getMoves().get(0));
        return stack;
    }

    @Test
    @DisplayName("08_move_stack_operations-01")
    void tc08_move_stack_operations_01() {
        final MoveStack stack = newStack();
        assertFalse(stack.isEmpty());
        assertEquals(1, stack.getMoves().size());
        assertEquals(1, stack.getPopCount());
    }

    @Test
    @DisplayName("08_move_stack_operations-02")
    void tc08_move_stack_operations_02() {
        final MoveStack stack = newStack();
        final MoveResult remaining = stack.pop();
        assertTrue(remaining instanceof Alive);
        assertTrue(TestFixtures.sameCoords(remaining.getNewPosition(), 0, 1));
        assertEquals(0, stack.getMoves().size());
        assertEquals(2, stack.getPopCount());
        assertTrue(stack.isEmpty());
    }
}
