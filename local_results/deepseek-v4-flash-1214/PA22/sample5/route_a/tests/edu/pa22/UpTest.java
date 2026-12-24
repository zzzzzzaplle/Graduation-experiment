package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import org.junit.jupiter.api.Test;

class UpTest {
  @Test
  void returnsPositionAboveAndDoesNotModifyInput() {
    Position p = TestFixtures.pos(2, 5);
    Position next = Pa22Factory.eINSTANCE.createUp().nextPosition(p);
    assertNotSame(p, next);
    assertEquals(2, next.getX());
    assertEquals(4, next.getY());
    assertEquals(2, p.getX());
    assertEquals(5, p.getY());
  }

  @Test
  void returnsNegativeCoordinateFromTopRow() {
    Position p = TestFixtures.pos(0, 0);
    Position next = Pa22Factory.eINSTANCE.createUp().nextPosition(p);
    assertEquals(0, next.getX());
    assertEquals(-1, next.getY());
  }
}
