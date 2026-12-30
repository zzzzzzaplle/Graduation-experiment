package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import org.junit.jupiter.api.Test;

class DownTest {

    @Test
    void nextPositionMovesOneCellDown() {
        Down down = Pa22Factory.eINSTANCE.createDown();
        Position current = TestFixtures.pos(2, 5);

        Position next = down.nextPosition(current);

        assertEquals(2, next.getX());
        assertEquals(6, next.getY());
        assertNotSame(current, next);
        assertEquals(5, current.getY());
    }

    @Test
    void nextPositionDoesNotCheckBottomBoundary() {
        Down down = Pa22Factory.eINSTANCE.createDown();
        Position next = down.nextPosition(TestFixtures.pos(4, 9));

        assertEquals(4, next.getX());
        assertEquals(10, next.getY());
    }
}
