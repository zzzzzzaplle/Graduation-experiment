package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DownTest
{
  @Test
  void nextPositionMovesOneCellDown()
  {
    Down down = Pa22Factory.eINSTANCE.createDown();
    Position current = Pa22Factory.eINSTANCE.createPosition();
    current.setX(2);
    current.setY(1);

    Position next = down.nextPosition(current);

    assertEquals(2, next.getX());
    assertEquals(2, next.getY());
  }

  @Test
  void nextPositionDoesNotModifyInput()
  {
    Down down = Pa22Factory.eINSTANCE.createDown();
    Position current = Pa22Factory.eINSTANCE.createPosition();
    current.setX(4);
    current.setY(7);

    Position next = down.nextPosition(current);

    assertEquals(4, current.getX());
    assertEquals(7, current.getY());
    assertEquals(4, next.getX());
    assertEquals(8, next.getY());
    assertNotSame(current, next);
  }
}
