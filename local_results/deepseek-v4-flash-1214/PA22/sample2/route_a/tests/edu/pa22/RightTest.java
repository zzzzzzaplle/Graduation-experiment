package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RightTest
{
  @Test
  void nextPositionMovesOneCellRight()
  {
    Right right = Pa22Factory.eINSTANCE.createRight();
    Position current = Pa22Factory.eINSTANCE.createPosition();
    current.setX(1);
    current.setY(4);

    Position next = right.nextPosition(current);

    assertEquals(2, next.getX());
    assertEquals(4, next.getY());
  }

  @Test
  void nextPositionDoesNotModifyInput()
  {
    Right right = Pa22Factory.eINSTANCE.createRight();
    Position current = Pa22Factory.eINSTANCE.createPosition();
    current.setX(0);
    current.setY(0);

    Position next = right.nextPosition(current);

    assertEquals(0, current.getX());
    assertEquals(0, current.getY());
    assertEquals(1, next.getX());
    assertEquals(0, next.getY());
    assertNotSame(current, next);
  }
}
