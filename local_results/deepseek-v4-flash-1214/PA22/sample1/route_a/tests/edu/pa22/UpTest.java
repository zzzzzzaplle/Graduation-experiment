package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class UpTest {

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    @Test
    void nextPositionMovesUp() {
        Up up = Pa22Factory.eINSTANCE.createUp();
        Position current = pos(2, 3);
        Position next = up.nextPosition(current);
        assertEquals(2, next.getX());
        assertEquals(2, next.getY());
        assertNotSame(current, next);
        assertEquals(2, current.getX());
        assertEquals(3, current.getY());
    }

    @Test
    void nextPositionMayBeOutsideBoard() {
        Up up = Pa22Factory.eINSTANCE.createUp();
        Position next = up.nextPosition(pos(0, 0));
        assertEquals(0, next.getX());
        assertEquals(-1, next.getY());
    }
}
