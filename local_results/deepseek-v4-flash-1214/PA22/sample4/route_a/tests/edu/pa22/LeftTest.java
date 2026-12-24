package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import org.junit.jupiter.api.Test;

class LeftTest
{
  @Test
  void nextPositionMovesOneCellLeft()
  {
    final Position current = TestFixtures.pos(2, 5);
    final Position next = Pa22Factory.eINSTANCE.createLeft().nextPosition(current);

    assertNotSame(current, next);
    assertEquals(1, next.getX());
    assertEquals(5, next.getY());
    assertEquals(2, current.getX());
    assertEquals(5, current.getY());
  }

  @Test
  void nextPositionMayLieOutsideBoard()
  {
    final Position next = Pa22Factory.eINSTANCE.createLeft().nextPosition(TestFixtures.pos(0, 0));

    assertEquals(-1, next.getX());
    assertEquals(0, next.getY());
  }
}
