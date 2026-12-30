package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import org.junit.jupiter.api.Test;

class LeftTest {

    @Test
    void nextPositionMovesOneCellLeft() {
        Left left = Pa22Factory.eINSTANCE.createLeft();
        Position current = TestFixtures.pos(5, 2);

        Position next = left.nextPosition(current);

        assertEquals(4, next.getX());
        assertEquals(2, next.getY());
        assertNotSame(current, next);
        assertEquals(5, current.getX());
    }

    @Test
    void nextPositionDoesNotCheckLeftBoundary() {
        Left left = Pa22Factory.eINSTANCE.createLeft();
        Position next = left.nextPosition(TestFixtures.pos(0, 3));

        assertEquals(-1, next.getX());
        assertEquals(3, next.getY());
    }
}
