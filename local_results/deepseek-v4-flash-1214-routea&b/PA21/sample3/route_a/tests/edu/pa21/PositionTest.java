package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PositionTest {

    private Position position;

    @BeforeEach
    void setUp() {
        position = Pa21Factory.eINSTANCE.createPosition();
        position.setRow(3);
        position.setCol(4);
    }

    @Test
    void offsetBy1WithPositiveDeltas() {
        Position shifted = position.offsetBy1(2, 5);
        assertEquals(5, shifted.getRow());
        assertEquals(9, shifted.getCol());
    }

    @Test
    void offsetBy1WithNegativeAndZeroDeltas() {
        Position shifted = position.offsetBy1(-3, 0);
        assertEquals(0, shifted.getRow());
        assertEquals(4, shifted.getCol());
    }

    @Test
    void offsetBy1DoesNotModifyOriginal() {
        Position shifted = position.offsetBy1(1, 1);
        assertEquals(3, position.getRow());
        assertEquals(4, position.getCol());
        assertEquals(4, shifted.getRow());
        assertEquals(5, shifted.getCol());
    }

    @Test
    void offsetBy2UsesPositionOffset() {
        PositionOffset offset = Pa21Factory.eINSTANCE.createPositionOffset();
        offset.setDRow(-1);
        offset.setDCol(2);
        Position shifted = position.offsetBy2(offset);
        assertEquals(2, shifted.getRow());
        assertEquals(6, shifted.getCol());
        assertEquals(3, position.getRow());
        assertEquals(4, position.getCol());
    }

    @Test
    void offsetByOrNull1ReturnsShiftedPositionInsideBounds() {
        Position shifted = position.offsetByOrNull1(1, 1, 5, 6);
        assertNotNull(shifted);
        assertEquals(4, shifted.getRow());
        assertEquals(5, shifted.getCol());
    }

    @Test
    void offsetByOrNull1AcceptsBoundaryCoordinates() {
        Position shifted = position.offsetByOrNull1(1, 1, 4, 5);
        assertNotNull(shifted);
        assertEquals(4, shifted.getRow());
        assertEquals(5, shifted.getCol());
    }

    @Test
    void offsetByOrNull1ReturnsNullWhenRowOutOfBounds() {
        assertNull(position.offsetByOrNull1(2, 0, 5, 6));
        assertNull(position.offsetByOrNull1(-4, 0, 5, 6));
    }

    @Test
    void offsetByOrNull1ReturnsNullWhenColOutOfBounds() {
        assertNull(position.offsetByOrNull1(0, 2, 5, 6));
        assertNull(position.offsetByOrNull1(0, -5, 5, 6));
    }

    @Test
    void offsetByOrNull1DoesNotModifyOriginal() {
        position.offsetByOrNull1(1, 1, 5, 6);
        assertEquals(3, position.getRow());
        assertEquals(4, position.getCol());
    }

    @Test
    void offsetByOrNull2ReturnsShiftedPositionInsideBounds() {
        PositionOffset offset = Pa21Factory.eINSTANCE.createPositionOffset();
        offset.setDRow(-2);
        offset.setDCol(-3);
        Position shifted = position.offsetByOrNull2(offset, 5, 6);
        assertNotNull(shifted);
        assertEquals(1, shifted.getRow());
        assertEquals(1, shifted.getCol());
    }

    @Test
    void offsetByOrNull2ReturnsNullOutsideBounds() {
        PositionOffset offset = Pa21Factory.eINSTANCE.createPositionOffset();
        offset.setDRow(10);
        offset.setDCol(0);
        assertNull(position.offsetByOrNull2(offset, 5, 6));

        offset.setDRow(0);
        offset.setDCol(-9);
        assertNull(position.offsetByOrNull2(offset, 5, 6));
    }
}
