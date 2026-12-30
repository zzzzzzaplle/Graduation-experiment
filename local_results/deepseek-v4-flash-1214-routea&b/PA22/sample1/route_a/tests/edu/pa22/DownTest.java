package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class DownTest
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
  public void nextPosition_increasesYAndKeepsX()
  {
    Down down = factory.createDown();
    Position current = position(3, 5);

    Position next = down.nextPosition(current);

    assertNotNull(next);
    assertEquals(3, next.getX());
    assertEquals(6, next.getY());
  }

  @Test
  public void nextPosition_doesNotModifyInputPosition()
  {
    Down down = factory.createDown();
    Position current = position(2, 2);

    Position next = down.nextPosition(current);

    assertFalse(next == current);
    assertEquals(2, current.getX());
    assertEquals(2, current.getY());
  }

  @Test
  public void nextPosition_allowsCoordinatesOutsideBoard()
  {
    Down down = factory.createDown();

    Position next = down.nextPosition(position(0, 0));

    assertEquals(0, next.getX());
    assertEquals(1, next.getY());
  }
}
