package edu.pa21;

import static edu.pa21.Pa21TestSupport.assertPosition;
import static edu.pa21.Pa21TestSupport.position;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class PositionTest
{
  @Test
  void offsetBy1AddsDeltasAndKeepsOriginalUnchanged()
  {
    Position p = position(2, 3);
    Position offset = p.offsetBy1(1, 2);

    assertNotNull(offset);
    assertNotSame(p, offset);
    assertPosition(3, 5, offset);
    assertPosition(2, 3, p);
  }

  @Test
  void offsetBy1AllowsNegativeAndOutOfBoardCoordinates()
  {
    Position p = position(1, 1);
    Position offset = p.offsetBy1(-5, -3);

    assertPosition(-4, -2, offset);
    assertPosition(1, 1, p);
  }

  @Test
  void offsetBy1WithZeroDeltasProducesEqualNewPosition()
  {
    Position p = position(4, 6);
    Position offset = p.offsetBy1(0, 0);

    assertNotSame(p, offset);
    assertPosition(4, 6, offset);
  }

  @Test
  void offsetBy2AddsPositionOffsetAndKeepsOriginalUnchanged()
  {
    Position p = position(2, 3);
    PositionOffset po = Pa21Factory.eINSTANCE.createPositionOffset();
    po.setDRow(3);
    po.setDCol(-1);

    Position offset = p.offsetBy2(po);

    assertNotNull(offset);
    assertNotSame(p, offset);
    assertPosition(5, 2, offset);
    assertPosition(2, 3, p);
  }

  @Test
  void offsetBy2WithZeroOffsetProducesEqualNewPosition()
  {
    Position p = position(0, 0);
    PositionOffset po = Pa21Factory.eINSTANCE.createPositionOffset();

    Position offset = p.offsetBy2(po);

    assertPosition(0, 0, offset);
    assertPosition(0, 0, p);
  }

  @Test
  void offsetByOrNull1ReturnsPositionInsideBoardIncludingCorners()
  {
    Position p = position(0, 0);

    Position topLeft = p.offsetByOrNull1(0, 0, 5, 6);
    Position bottomRight = p.offsetByOrNull1(4, 5, 5, 6);
    Position middle = p.offsetByOrNull1(2, 3, 5, 6);

    assertPosition(0, 0, topLeft);
    assertPosition(4, 5, bottomRight);
    assertPosition(2, 3, middle);
    assertPosition(0, 0, p);
  }

  @Test
  void offsetByOrNull1ReturnsNullWhenOutsideBoard()
  {
    Position p = position(2, 2);

    assertNull(p.offsetByOrNull1(-3, 0, 5, 5));
    assertNull(p.offsetByOrNull1(3, 0, 5, 5));
    assertNull(p.offsetByOrNull1(0, -3, 5, 5));
    assertNull(p.offsetByOrNull1(0, 3, 5, 5));
    assertPosition(2, 2, p);
  }

  @Test
  void offsetByOrNull2ReturnsPositionInsideBoard()
  {
    Position p = position(1, 1);
    PositionOffset po = Pa21Factory.eINSTANCE.createPositionOffset();
    po.setDRow(3);
    po.setDCol(2);

    Position result = p.offsetByOrNull2(po, 5, 4);

    assertNotNull(result);
    assertPosition(4, 3, result);
    assertPosition(1, 1, p);
  }

  @Test
  void offsetByOrNull2ReturnsNullWhenOutsideBoard()
  {
    Position p = position(0, 0);
    PositionOffset upLeft = Pa21Factory.eINSTANCE.createPositionOffset();
    upLeft.setDRow(-1);
    upLeft.setDCol(0);
    PositionOffset down = Pa21Factory.eINSTANCE.createPositionOffset();
    down.setDRow(4);
    down.setDCol(0);
    PositionOffset right = Pa21Factory.eINSTANCE.createPositionOffset();
    right.setDRow(0);
    right.setDCol(3);

    assertNull(p.offsetByOrNull2(upLeft, 4, 3));
    assertNull(p.offsetByOrNull2(down, 4, 3));
    assertNull(p.offsetByOrNull2(right, 4, 3));
    assertPosition(0, 0, p);
  }
}
