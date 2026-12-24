package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RightTest {

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    @Test
    void nextPositionMovesRight() {
        Right right = Pa22Factory.eINSTANCE.createRight();
        Position current = pos(2, 3);
        Position next = right.nextPosition(current);
        assertEquals(3, next.getX());
        assertEquals(3, next.getY());
        assertNotSame(current, next);
        assertEquals(2, current.getX());
    }

    @Test
    void nextPositionMayBeOutsideBoard() {
        Right right = Pa22Factory.eINSTANCE.createRight();
        Position next = right.nextPosition(pos(0, 0));
        assertEquals(1, next.getX());
        assertEquals(0, next.getY());
    }
}
