package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class UpTest
{
  @Test
  void nextPositionMovesOneCellUp()
  {
    Up up = Pa22Factory.eINSTANCE.createUp();
    Position current = Pa22Factory.eINSTANCE.createPosition();
    current.setX(3);
    current.setY(5);

    Position next = up.nextPosition(current);

    assertEquals(3, next.getX());
    assertEquals(4, next.getY());
  }

  @Test
  void nextPositionDoesNotModifyInputAndAllowsNegativeCoordinates()
  {
    Up up = Pa22Factory.eINSTANCE.createUp();
    Position current = Pa22Factory.eINSTANCE.createPosition();
    current.setX(0);
    current.setY(0);

    Position next = up.nextPosition(current);

    assertEquals(0, current.getX());
    assertEquals(0, current.getY());
    assertEquals(0, next.getX());
    assertEquals(-1, next.getY());
    assertNotSame(current, next);
  }
}
