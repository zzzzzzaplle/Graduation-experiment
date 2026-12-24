package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PositionTest
{
  private Pa21Factory factory;
  private Position position;

  @BeforeEach
  public void setUp()
  {
    factory = Pa21Factory.eINSTANCE;
    position = factory.createPosition();
    position.setRow(2);
    position.setCol(3);
  }

  @Test
  public void offsetBy1ReturnsDisplacedPositionAndLeavesOriginalUnchanged()
  {
    Position result = position.offsetBy1(4, -5);

    assertNotNull(result);
    assertNotSame(position, result);
    assertEquals(6, result.getRow());
    assertEquals(-2, result.getCol());
    assertEquals(2, position.getRow());
    assertEquals(3, position.getCol());
  }

  @Test
  public void offsetBy1AllowsOutOfBoundsCoordinates()
  {
    Position origin = factory.createPosition();
    origin.setRow(0);
    origin.setCol(0);

    Position result = origin.offsetBy1(-1, -1);

    assertEquals(-1, result.getRow());
    assertEquals(-1, result.getCol());
  }

  @Test
  public void offsetBy2ReturnsDisplacedPositionAndLeavesInputsUnchanged()
  {
    PositionOffset offset = factory.createPositionOffset();
    offset.setDRow(-2);
    offset.setDCol(7);

    Position result = position.offsetBy2(offset);

    assertNotNull(result);
    assertNotSame(position, result);
    assertEquals(0, result.getRow());
    assertEquals(10, result.getCol());
    assertEquals(2, position.getRow());
    assertEquals(3, position.getCol());
    assertEquals(-2, offset.getDRow());
    assertEquals(7, offset.getDCol());
  }

  @Test
  public void offsetByOrNull1ReturnsPositionWhenDisplacementIsInBounds()
  {
    Position result = position.offsetByOrNull1(1, 0, 3, 4);

    assertNotNull(result);
    assertEquals(3, result.getRow());
    assertEquals(3, result.getCol());
    assertEquals(2, position.getRow());
    assertEquals(3, position.getCol());
  }

  @Test
  public void offsetByOrNull1ReturnsNullWhenDisplacementLeavesBoard()
  {
    assertNull(position.offsetByOrNull1(-3, 0, 3, 4));
    assertNull(position.offsetByOrNull1(1, 0, 3, 4));
    assertNull(position.offsetByOrNull1(0, 1, 3, 4));
    assertNull(position.offsetByOrNull1(0, -4, 3, 4));
    assertEquals(2, position.getRow());
    assertEquals(3, position.getCol());
  }

  @Test
  public void offsetByOrNull2ReturnsPositionWhenDisplacementIsInBounds()
  {
    PositionOffset offset = factory.createPositionOffset();
    offset.setDRow(0);
    offset.setDCol(-3);

    Position result = position.offsetByOrNull2(offset, 3, 4);

    assertNotNull(result);
    assertEquals(2, result.getRow());
    assertEquals(0, result.getCol());
    assertEquals(0, offset.getDRow());
    assertEquals(-3, offset.getDCol());
  }

  @Test
  public void offsetByOrNull2ReturnsNullWhenDisplacementLeavesBoard()
  {
    PositionOffset up = factory.createPositionOffset();
    up.setDRow(-3);
    up.setDCol(0);
    PositionOffset right = factory.createPositionOffset();
    right.setDRow(0);
    right.setDCol(1);

    assertNull(position.offsetByOrNull2(up, 3, 4));
    assertNull(position.offsetByOrNull2(right, 3, 4));
    assertEquals(2, position.getRow());
    assertEquals(3, position.getCol());
  }
}
