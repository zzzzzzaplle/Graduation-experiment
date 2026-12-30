package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class DirectionVectorsTest {

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static void assertPosition(Position expected, Position actual) {
        assertNotNull(actual);
        assertEquals(expected.getX(), actual.getX());
        assertEquals(expected.getY(), actual.getY());
    }

    @Test
    public void nextPositionComputesEachDirectionWithoutChangingCurrentPosition() {
        Position current = pos(2, 3);

        Up up = Pa22Factory.eINSTANCE.createUp();
        Down down = Pa22Factory.eINSTANCE.createDown();
        Left left = Pa22Factory.eINSTANCE.createLeft();
        Right right = Pa22Factory.eINSTANCE.createRight();

        assertPosition(pos(2, 2), up.nextPosition(current));
        assertPosition(pos(2, 4), down.nextPosition(current));
        assertPosition(pos(1, 3), left.nextPosition(current));
        assertPosition(pos(3, 3), right.nextPosition(current));

        assertEquals(2, current.getX());
        assertEquals(3, current.getY());
    }

    @Test
    public void nextPositionAtOriginMayProduceNegativeCoordinates() {
        Position origin = pos(0, 0);

        assertPosition(pos(0, -1), Pa22Factory.eINSTANCE.createUp().nextPosition(origin));
        assertPosition(pos(-1, 0), Pa22Factory.eINSTANCE.createLeft().nextPosition(origin));
        assertPosition(pos(1, 0), Pa22Factory.eINSTANCE.createRight().nextPosition(origin));
        assertPosition(pos(0, 1), Pa22Factory.eINSTANCE.createDown().nextPosition(origin));
    }
}
