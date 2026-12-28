package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import edu.pa22.Pa22Factory;

public class UpTest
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
  public void nextPosition_decreasesYAndKeepsX()
  {
    Up up = factory.createUp();
    Position current = position(3, 5);

    Position next = up.nextPosition(current);

    assertNotNull(next);
    assertEquals(3, next.getX());
    assertEquals(4, next.getY());
  }

  @Test
  public void nextPosition_doesNotModifyInputPosition()
  {
    Up up = factory.createUp();
    Position current = position(2, 2);

    Position next = up.nextPosition(current);

    assertFalse(next == current);
    assertEquals(2, current.getX());
    assertEquals(2, current.getY());
  }

  @Test
  public void nextPosition_allowsCoordinatesOutsideBoard()
  {
    Up up = factory.createUp();

    Position next = up.nextPosition(position(0, 0));

    assertEquals(0, next.getX());
    assertEquals(-1, next.getY());
  }
}
