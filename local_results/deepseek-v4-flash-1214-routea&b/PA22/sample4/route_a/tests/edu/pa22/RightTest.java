package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import org.junit.jupiter.api.Test;

class RightTest
{
  @Test
  void nextPositionMovesOneCellRight()
  {
    final Position current = TestFixtures.pos(1, 2);
    final Position next = Pa22Factory.eINSTANCE.createRight().nextPosition(current);

    assertNotSame(current, next);
    assertEquals(2, next.getX());
    assertEquals(2, next.getY());
    assertEquals(1, current.getX());
    assertEquals(2, current.getY());
  }

  @Test
  void nextPositionMayLieOutsideBoard()
  {
    final Position next = Pa22Factory.eINSTANCE.createRight().nextPosition(TestFixtures.pos(3, 1));

    assertEquals(4, next.getX());
    assertEquals(1, next.getY());
  }
}
