package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class PositionTest
{
  @Test
  void offsetBy1ReturnsSumAndLeavesOriginalUnchanged()
  {
    final Position p = TestFixtures.position(2, 3);
    final Position q = p.offsetBy1(-1, 4);

    assertNotNull(q);
    assertNotSame(p, q);
    assertEquals(1, q.getRow());
    assertEquals(7, q.getCol());
    assertEquals(2, p.getRow());
    assertEquals(3, p.getCol());
  }

  @Test
  void offsetBy1WithZeroDeltaReturnsEqualCoordinates()
  {
    final Position p = TestFixtures.position(5, -2);
    final Position q = p.offsetBy1(0, 0);

    assertNotSame(p, q);
    assertEquals(5, q.getRow());
    assertEquals(-2, q.getCol());
  }

  @Test
  void offsetBy2ReturnsSumAndLeavesInputsUnchanged()
  {
    final Position p = TestFixtures.position(1, 1);
    final PositionOffset offset = TestFixtures.offset(2, -3);
    final Position q = p.offsetBy2(offset);

    assertNotNull(q);
    assertNotSame(p, q);
    assertEquals(3, q.getRow());
    assertEquals(-2, q.getCol());
    assertEquals(1, p.getRow());
    assertEquals(1, p.getCol());
    assertEquals(2, offset.getDRow());
    assertEquals(-3, offset.getDCol());
  }

  @Test
  void offsetByOrNull1ReturnsInBoundsPositions()
  {
    final Position p = TestFixtures.position(1, 1);

    TestFixtures.assertPosition(2, 2, p.offsetByOrNull1(1, 1, 3, 3));
    TestFixtures.assertPosition(1, 0, p.offsetByOrNull1(0, -1, 3, 3));
    TestFixtures.assertPosition(0, 1, p.offsetByOrNull1(-1, 0, 3, 3));
    TestFixtures.assertPosition(2, 1, p.offsetByOrNull1(1, 0, 3, 3));

    assertEquals(1, p.getRow());
    assertEquals(1, p.getCol());
  }

  @Test
  void offsetByOrNull1ReturnsNullOutsideBoard()
  {
    final Position p = TestFixtures.position(1, 1);

    assertNull(p.offsetByOrNull1(2, 0, 3, 3));
    assertNull(p.offsetByOrNull1(-2, 0, 3, 3));
    assertNull(p.offsetByOrNull1(0, 2, 3, 3));
    assertNull(p.offsetByOrNull1(0, -2, 3, 3));
    assertNull(p.offsetByOrNull1(1, 1, 2, 2));
  }

  @Test
  void offsetByOrNull2ReturnsInBoundsPosition()
  {
    final Position p = TestFixtures.position(0, 0);
    final Position q = p.offsetByOrNull2(TestFixtures.offset(2, 1), 3, 2);

    TestFixtures.assertPosition(2, 1, q);
    assertEquals(0, p.getRow());
    assertEquals(0, p.getCol());
  }

  @Test
  void offsetByOrNull2ReturnsNullOutsideBoard()
  {
    final Position p = TestFixtures.position(1, 1);

    assertNull(p.offsetByOrNull2(TestFixtures.offset(2, 0), 3, 3));
    assertNull(p.offsetByOrNull2(TestFixtures.offset(-2, 0), 3, 3));
    assertNull(p.offsetByOrNull2(TestFixtures.offset(0, 2), 3, 3));
    assertNull(p.offsetByOrNull2(TestFixtures.offset(0, -2), 3, 3));
  }
}
