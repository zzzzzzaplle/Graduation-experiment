package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PositionOffsetsTest {

    @Test
    @DisplayName("01_position_offsets-01")
    void tc01_position_offsets_01() {
        final Position position = TestFixtures.position(0, 0);
        position.setRow(2);
        assertEquals(2, position.getRow());
        position.setCol(3);
        assertEquals(3, position.getCol());

        final Position offsetBy1 = position.offsetBy1(1, -2);
        assertNotNull(offsetBy1);
        assertEquals(3, offsetBy1.getRow());
        assertEquals(1, offsetBy1.getCol());
        assertEquals(2, position.getRow());
        assertEquals(3, position.getCol());
        assertNotSame(position, offsetBy1);

        final Position offsetBy2 = position.offsetBy2(TestFixtures.offset(-1, 2));
        assertNotNull(offsetBy2);
        assertEquals(1, offsetBy2.getRow());
        assertEquals(5, offsetBy2.getCol());
        assertEquals(2, position.getRow());
        assertEquals(3, position.getCol());

        final Position inBounds = position.offsetByOrNull1(1, 1, 4, 5);
        assertNotNull(inBounds);
        assertEquals(3, inBounds.getRow());
        assertEquals(4, inBounds.getCol());
        assertEquals(2, position.getRow());
        assertEquals(3, position.getCol());

        assertNull(position.offsetByOrNull2(TestFixtures.offset(3, 1), 4, 5));
        assertEquals(2, position.getRow());
        assertEquals(3, position.getCol());
    }

    @Test
    @DisplayName("01_position_offsets-02")
    void tc01_position_offsets_02() {
        final Position position = TestFixtures.position(0, 0);
        position.setRow(2);
        assertEquals(2, position.getRow());
        position.setCol(3);
        assertEquals(3, position.getCol());

        final Position offsetBy1 = position.offsetBy1(1, -2);
        assertNotNull(offsetBy1);
        assertEquals(3, offsetBy1.getRow());
        assertEquals(1, offsetBy1.getCol());
        assertEquals(2, position.getRow());
        assertEquals(3, position.getCol());
        assertNotSame(position, offsetBy1);

        final Position offsetBy2 = position.offsetBy2(TestFixtures.offset(-1, 2));
        assertNotNull(offsetBy2);
        assertEquals(1, offsetBy2.getRow());
        assertEquals(5, offsetBy2.getCol());
        assertEquals(2, position.getRow());
        assertEquals(3, position.getCol());

        final Position inBounds1 = position.offsetByOrNull1(1, 1, 4, 5);
        assertNotNull(inBounds1);
        assertEquals(3, inBounds1.getRow());
        assertEquals(4, inBounds1.getCol());
        assertEquals(2, position.getRow());
        assertEquals(3, position.getCol());

        final Position inBounds2 = position.offsetByOrNull2(TestFixtures.offset(1, 1), 4, 5);
        assertNotNull(inBounds2);
        assertEquals(3, inBounds2.getRow());
        assertEquals(4, inBounds2.getCol());
        assertEquals(2, position.getRow());
        assertEquals(3, position.getCol());
    }

    @Test
    @DisplayName("01_position_offsets-03")
    void tc01_position_offsets_03() {
        final Position position = TestFixtures.position(0, 0);
        position.setRow(2);
        assertEquals(2, position.getRow());
        position.setCol(3);
        assertEquals(3, position.getCol());

        final Position offsetBy1 = position.offsetBy1(1, -2);
        assertNotNull(offsetBy1);
        assertEquals(3, offsetBy1.getRow());
        assertEquals(1, offsetBy1.getCol());
        assertEquals(2, position.getRow());
        assertEquals(3, position.getCol());
        assertNotSame(position, offsetBy1);

        final Position offsetBy2 = position.offsetBy2(TestFixtures.offset(-1, 2));
        assertNotNull(offsetBy2);
        assertEquals(1, offsetBy2.getRow());
        assertEquals(5, offsetBy2.getCol());
        assertEquals(2, position.getRow());
        assertEquals(3, position.getCol());

        assertNull(position.offsetByOrNull1(-3, 0, 4, 5));
        assertEquals(2, position.getRow());
        assertEquals(3, position.getCol());

        final Position inBounds2 = position.offsetByOrNull2(TestFixtures.offset(1, 1), 4, 5);
        assertNotNull(inBounds2);
        assertEquals(3, inBounds2.getRow());
        assertEquals(4, inBounds2.getCol());
        assertEquals(2, position.getRow());
        assertEquals(3, position.getCol());
    }
}
