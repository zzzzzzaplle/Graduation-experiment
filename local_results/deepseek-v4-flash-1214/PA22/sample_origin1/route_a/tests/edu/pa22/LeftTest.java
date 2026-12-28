package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LeftTest {

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    @Test
    void nextPositionMovesLeft() {
        Left left = Pa22Factory.eINSTANCE.createLeft();
        Position current = pos(2, 3);
        Position next = left.nextPosition(current);
        assertEquals(1, next.getX());
        assertEquals(3, next.getY());
        assertNotSame(current, next);
        assertEquals(2, current.getX());
    }

    @Test
    void nextPositionMayBeOutsideBoard() {
        Left left = Pa22Factory.eINSTANCE.createLeft();
        Position next = left.nextPosition(pos(0, 0));
        assertEquals(-1, next.getX());
        assertEquals(0, next.getY());
    }
}
