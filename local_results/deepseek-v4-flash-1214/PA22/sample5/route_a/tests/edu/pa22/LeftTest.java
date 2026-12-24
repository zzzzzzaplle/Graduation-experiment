package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import org.junit.jupiter.api.Test;

class LeftTest {
  @Test
  void returnsPositionToTheLeftAndDoesNotModifyInput() {
    Position p = TestFixtures.pos(3, 4);
    Position next = Pa22Factory.eINSTANCE.createLeft().nextPosition(p);
    assertNotSame(p, next);
    assertEquals(2, next.getX());
    assertEquals(4, next.getY());
    assertEquals(3, p.getX());
    assertEquals(4, p.getY());
  }

  @Test
  void returnsNegativeCoordinateFromLeftColumn() {
    Position p = TestFixtures.pos(0, 2);
    Position next = Pa22Factory.eINSTANCE.createLeft().nextPosition(p);
    assertEquals(-1, next.getX());
    assertEquals(2, next.getY());
  }
}
