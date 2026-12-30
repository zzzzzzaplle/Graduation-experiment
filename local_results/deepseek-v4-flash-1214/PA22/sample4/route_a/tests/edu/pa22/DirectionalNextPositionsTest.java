package edu.pa22;

import static edu.pa22.Pa22TestSupport.pos;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DirectionalNextPositionsTest {

    // 18_directional_next_positions-01
    @Test
    void upAndLeftMoveFromInteriorPosition() {
        Position input = pos(1, 1);
        Up up = Pa22Factory.eINSTANCE.createUp();
        Left left = Pa22Factory.eINSTANCE.createLeft();

        Position upResult = up.nextPosition(input);
        assertEquals(1, upResult.getX());
        assertEquals(0, upResult.getY());
        assertEquals(1, input.getX());
        assertEquals(1, input.getY());

        Position leftResult = left.nextPosition(input);
        assertEquals(0, leftResult.getX());
        assertEquals(1, leftResult.getY());
        assertEquals(1, input.getX());
        assertEquals(1, input.getY());
    }

    // 18_directional_next_positions-02
    @Test
    void downAndRightMoveFromInteriorPosition() {
        Position input = pos(1, 1);
        Down down = Pa22Factory.eINSTANCE.createDown();
        Right right = Pa22Factory.eINSTANCE.createRight();

        Position downResult = down.nextPosition(input);
        assertEquals(1, downResult.getX());
        assertEquals(2, downResult.getY());
        assertEquals(1, input.getX());
        assertEquals(1, input.getY());

        Position rightResult = right.nextPosition(input);
        assertEquals(2, rightResult.getX());
        assertEquals(1, rightResult.getY());
        assertEquals(1, input.getX());
        assertEquals(1, input.getY());
    }

    // 18_directional_next_positions-03
    @Test
    void upAndLeftFromOriginProduceNegativeCoordinates() {
        Position input = pos(0, 0);
        Up up = Pa22Factory.eINSTANCE.createUp();
        Left left = Pa22Factory.eINSTANCE.createLeft();

        Position upResult = up.nextPosition(input);
        assertEquals(0, upResult.getX());
        assertEquals(-1, upResult.getY());
        assertEquals(0, input.getX());
        assertEquals(0, input.getY());

        Position leftResult = left.nextPosition(input);
        assertEquals(-1, leftResult.getX());
        assertEquals(0, leftResult.getY());
        assertEquals(0, input.getX());
        assertEquals(0, input.getY());
    }
}
