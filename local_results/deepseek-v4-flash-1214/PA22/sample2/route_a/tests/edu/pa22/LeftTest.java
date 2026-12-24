package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LeftTest
{
  @Test
  void nextPositionMovesOneCellLeft()
  {
    Left left = Pa22Factory.eINSTANCE.createLeft();
    Position current = Pa22Factory.eINSTANCE.createPosition();
    current.setX(5);
    current.setY(2);

    Position next = left.nextPosition(current);

    assertEquals(4, next.getX());
    assertEquals(2, next.getY());
  }

  @Test
  void nextPositionDoesNotModifyInputAndAllowsNegativeCoordinates()
  {
    Left left = Pa22Factory.eINSTANCE.createLeft();
    Position current = Pa22Factory.eINSTANCE.createPosition();
    current.setX(0);
    current.setY(3);

    Position next = left.nextPosition(current);

    assertEquals(0, current.getX());
    assertEquals(3, current.getY());
    assertEquals(-1, next.getX());
    assertEquals(3, next.getY());
    assertNotSame(current, next);
  }
}
