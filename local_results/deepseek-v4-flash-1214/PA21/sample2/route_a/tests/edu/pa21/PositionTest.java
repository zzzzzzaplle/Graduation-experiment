package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PositionTest {

  private Pa21Factory factory;

  @BeforeEach
  void setUp() {
    factory = Pa21Factory.eINSTANCE;
  }

  private Position pos(int row, int col) {
    Position p = factory.createPosition();
    p.setRow(row);
    p.setCol(col);
    return p;
  }

  @Test
  void offsetBy1_returnsDisplacedPositionAndLeavesOriginalUnchanged() {
    Position original = pos(2, 3);

    Position result = original.offsetBy1(4, -5);

    assertNotNull(result);
    assertNotSame(original, result);
    assertEquals(6, result.getRow());
    assertEquals(-2, result.getCol());
    assertEquals(2, original.getRow());
    assertEquals(3, original.getCol());
  }

  @Test
  void offsetBy1_zeroDeltaReturnsSameCoordinates() {
    Position original = pos(7, 8);

    Position result = original.offsetBy1(0, 0);

    assertEquals(7, result.getRow());
    assertEquals(8, result.getCol());
  }

  @Test
  void offsetBy2_usesOffsetDeltasAndLeavesInputsUnchanged() {
    Position original = pos(1, 1);
    PositionOffset offset = factory.createPositionOffset();
    offset.setDRow(3);
    offset.setDCol(-1);

    Position result = original.offsetBy2(offset);

    assertNotNull(result);
    assertNotSame(original, result);
    assertEquals(4, result.getRow());
    assertEquals(0, result.getCol());
    assertEquals(1, original.getRow());
    assertEquals(1, original.getCol());
    assertEquals(3, offset.getDRow());
    assertEquals(-1, offset.getDCol());
  }

  @Test
  void offsetByOrNull1_returnsPositionWhenInsideBounds() {
    Position original = pos(1, 1);

    Position result = original.offsetByOrNull1(1, 2, 3, 4);

    assertNotNull(result);
    assertEquals(2, result.getRow());
    assertEquals(3, result.getCol());
    assertEquals(1, original.getRow());
    assertEquals(1, original.getCol());
  }

  @Test
  void offsetByOrNull1_returnsNullWhenOutOfBounds() {
    Position original = pos(0, 0);

    assertNull(original.offsetByOrNull1(-1, 0, 3, 3));
    assertNull(original.offsetByOrNull1(0, -1, 3, 3));
    assertNull(original.offsetByOrNull1(3, 0, 3, 3));
    assertNull(original.offsetByOrNull1(0, 3, 3, 3));
  }

  @Test
  void offsetByOrNull1_zeroSizedBoardAlwaysReturnsNull() {
    Position original = pos(0, 0);

    assertNull(original.offsetByOrNull1(0, 0, 0, 0));
  }

  @Test
  void offsetByOrNull2_returnsPositionWhenInsideAndNullWhenOutside() {
    Position original = pos(2, 2);
    PositionOffset offset = factory.createPositionOffset();
    offset.setDRow(-1);
    offset.setDCol(-2);

    Position inside = original.offsetByOrNull2(offset, 3, 3);
    assertNotNull(inside);
    assertEquals(1, inside.getRow());
    assertEquals(0, inside.getCol());

    assertNull(original.offsetByOrNull2(offset, 2, 3));
    assertEquals(2, original.getRow());
    assertEquals(2, original.getCol());
  }
}
