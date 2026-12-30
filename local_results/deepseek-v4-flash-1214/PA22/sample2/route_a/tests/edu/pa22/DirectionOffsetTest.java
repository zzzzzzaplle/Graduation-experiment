package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DirectionOffsetTest {

    private static Position position(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static Position start() {
        Position p = position(2, 2);
        return p;
    }

    @Test
    void test_02_direction_offset_01() {
        Position start = start();
        Position next = Pa22Factory.eINSTANCE.createUp().nextPosition(start);
        assertEquals(2, next.getX());
        assertEquals(1, next.getY());
        assertEquals(2, start.getX());
        assertEquals(2, start.getY());
    }

    @Test
    void test_02_direction_offset_02() {
        Position start = start();
        start.setX(0);
        start.setY(0);
        Position next = Pa22Factory.eINSTANCE.createUp().nextPosition(start);
        assertEquals(0, next.getX());
        assertEquals(-1, next.getY());
    }

    @Test
    void test_02_direction_offset_03() {
        Position start = start();
        Position next = Pa22Factory.eINSTANCE.createLeft().nextPosition(start);
        assertEquals(1, next.getX());
        assertEquals(2, next.getY());
        assertEquals(2, start.getX());
        assertEquals(2, start.getY());
    }

    @Test
    void test_02_direction_offset_04() {
        Position start = start();
        Position next = Pa22Factory.eINSTANCE.createRight().nextPosition(start);
        assertEquals(3, next.getX());
        assertEquals(2, next.getY());
        assertEquals(2, start.getX());
        assertEquals(2, start.getY());
    }

    @Test
    void test_02_direction_offset_05() {
        Position start = start();
        Position next = Pa22Factory.eINSTANCE.createDown().nextPosition(start);
        assertEquals(2, next.getX());
        assertEquals(3, next.getY());
        assertEquals(2, start.getX());
        assertEquals(2, start.getY());
    }
}
