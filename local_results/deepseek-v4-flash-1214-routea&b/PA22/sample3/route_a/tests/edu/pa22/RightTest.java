package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import org.junit.jupiter.api.Test;

class RightTest {

    @Test
    void nextPositionMovesOneCellRight() {
        Right right = Pa22Factory.eINSTANCE.createRight();
        Position current = TestFixtures.pos(1, 7);

        Position next = right.nextPosition(current);

        assertEquals(2, next.getX());
        assertEquals(7, next.getY());
        assertNotSame(current, next);
        assertEquals(1, current.getX());
    }

    @Test
    void nextPositionDoesNotCheckRightBoundary() {
        Right right = Pa22Factory.eINSTANCE.createRight();
        Position next = right.nextPosition(TestFixtures.pos(8, 1));

        assertEquals(9, next.getX());
        assertEquals(1, next.getY());
    }
}
