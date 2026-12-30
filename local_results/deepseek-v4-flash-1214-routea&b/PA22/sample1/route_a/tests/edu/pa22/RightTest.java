package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

public class RightTest
{
  private final Pa22Factory factory = Pa22Factory.eINSTANCE;

  private Position position(int x, int y)
  {
    Position p = factory.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  @Test
  public void nextPosition_increasesXAndKeepsY()
  {
    Right right = factory.createRight();
    Position current = position(3, 5);

    Position next = right.nextPosition(current);

    assertNotNull(next);
    assertEquals(4, next.getX());
    assertEquals(5, next.getY());
  }

  @Test
  public void nextPosition_doesNotModifyInputPosition()
  {
    Right right = factory.createRight();
    Position current = position(2, 2);

    Position next = right.nextPosition(current);

    assertFalse(next == current);
    assertEquals(2, current.getX());
    assertEquals(2, current.getY());
  }

  @Test
  public void nextPosition_allowsCoordinatesOutsideBoard()
  {
    Right right = factory.createRight();

    Position next = right.nextPosition(position(2, 0));

    assertEquals(3, next.getX());
    assertEquals(0, next.getY());
  }
}
