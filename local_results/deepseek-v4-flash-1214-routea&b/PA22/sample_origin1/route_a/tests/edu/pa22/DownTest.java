package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DownTest {

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    @Test
    void nextPositionMovesDown() {
        Down down = Pa22Factory.eINSTANCE.createDown();
        Position current = pos(2, 3);
        Position next = down.nextPosition(current);
        assertEquals(2, next.getX());
        assertEquals(4, next.getY());
        assertNotSame(current, next);
        assertEquals(3, current.getY());
    }

    @Test
    void nextPositionMayBeOutsideBoard() {
        Down down = Pa22Factory.eINSTANCE.createDown();
        Position next = down.nextPosition(pos(0, 0));
        assertEquals(0, next.getX());
        assertEquals(1, next.getY());
    }
}
