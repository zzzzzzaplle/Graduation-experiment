package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import org.junit.jupiter.api.Test;

class UpTest {

    @Test
    void nextPositionMovesOneCellUp() {
        Up up = Pa22Factory.eINSTANCE.createUp();
        Position current = TestFixtures.pos(3, 4);

        Position next = up.nextPosition(current);

        assertEquals(3, next.getX());
        assertEquals(3, next.getY());
        assertNotSame(current, next);
        assertEquals(3, current.getX());
        assertEquals(4, current.getY());
    }

    @Test
    void nextPositionDoesNotCheckTopBoundary() {
        Up up = Pa22Factory.eINSTANCE.createUp();
        Position next = up.nextPosition(TestFixtures.pos(0, 0));

        assertEquals(0, next.getX());
        assertEquals(-1, next.getY());
    }
}
