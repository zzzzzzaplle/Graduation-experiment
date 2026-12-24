package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MoveStackTest {

    private MoveStack stack;
    private Alive first;
    private Alive second;
    private Alive third;

    private Alive alive(int row, int col) {
        Alive a = Pa21Factory.eINSTANCE.createAlive();
        Position p = Pa21Factory.eINSTANCE.createPosition();
        p.setRow(row);
        p.setCol(col);
        a.setNewPosition(p);
        return a;
    }

    @BeforeEach
    void setUp() {
        stack = Pa21Factory.eINSTANCE.createMoveStack();
        first = alive(1, 1);
        second = alive(2, 2);
        third = alive(3, 3);
    }

    @Test
    void isEmptyTrueInitially() {
        assertTrue(stack.isEmpty());
    }

    @Test
    void pushMakesStackNonEmptyAndKeepsPopCount() {
        stack.push(first);
        assertFalse(stack.isEmpty());
        assertEquals(0, stack.getPopCount());
    }

    @Test
    void pushPlacesMoveOnTopInOrder() {
        stack.push(first);
        stack.push(second);
        assertEquals(2, stack.getMoves().size());
        assertSame(first, stack.getMoves().get(0));
        assertSame(second, stack.getMoves().get(1));
        assertSame(second, stack.peek());
    }

    @Test
    void peekReturnsLatestWithoutRemovingOrChangingPopCount() {
        stack.push(first);
        stack.push(second);

        MoveResult top = stack.peek();

        assertSame(second, top);
        assertEquals(2, stack.getMoves().size());
        assertEquals(0, stack.getPopCount());
        assertFalse(stack.isEmpty());
    }

    @Test
    void popReturnsLatestAndIncrementsPopCount() {
        stack.push(first);
        stack.push(second);

        MoveResult popped = stack.pop();

        assertSame(second, popped);
        assertEquals(1, stack.getPopCount());
        assertEquals(1, stack.getMoves().size());
        assertSame(first, stack.peek());
    }

    @Test
    void popPreservesRemainingOrderAndCountsEachPop() {
        stack.push(first);
        stack.push(second);
        stack.push(third);

        assertSame(third, stack.pop());
        assertSame(second, stack.pop());
        assertSame(first, stack.pop());

        assertEquals(3, stack.getPopCount());
        assertTrue(stack.isEmpty());
    }
}
