package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import org.junit.jupiter.api.Test;

class UpTest
{
  @Test
  void nextPositionMovesOneCellUp()
  {
    final Position current = TestFixtures.pos(3, 4);
    final Position next = Pa22Factory.eINSTANCE.createUp().nextPosition(current);

    assertNotSame(current, next);
    assertEquals(3, next.getX());
    assertEquals(3, next.getY());
    assertEquals(3, current.getX());
    assertEquals(4, current.getY());
  }

  @Test
  void nextPositionMayLieOutsideBoard()
  {
    final Position next = Pa22Factory.eINSTANCE.createUp().nextPosition(TestFixtures.pos(0, 0));

    assertEquals(0, next.getX());
    assertEquals(-1, next.getY());
  }
}
