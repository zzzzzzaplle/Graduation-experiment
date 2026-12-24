package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import org.junit.jupiter.api.Test;

class DownTest
{
  @Test
  void nextPositionMovesOneCellDown()
  {
    final Position current = TestFixtures.pos(2, 1);
    final Position next = Pa22Factory.eINSTANCE.createDown().nextPosition(current);

    assertNotSame(current, next);
    assertEquals(2, next.getX());
    assertEquals(2, next.getY());
    assertEquals(2, current.getX());
    assertEquals(1, current.getY());
  }

  @Test
  void nextPositionMayLieOutsideBoard()
  {
    final Position next = Pa22Factory.eINSTANCE.createDown().nextPosition(TestFixtures.pos(4, 2));

    assertEquals(4, next.getX());
    assertEquals(3, next.getY());
  }
}
