package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import org.junit.jupiter.api.Test;

class DownTest {
  @Test
  void returnsPositionBelowAndDoesNotModifyInput() {
    Position p = TestFixtures.pos(2, 5);
    Position next = Pa22Factory.eINSTANCE.createDown().nextPosition(p);
    assertNotSame(p, next);
    assertEquals(2, next.getX());
    assertEquals(6, next.getY());
    assertEquals(2, p.getX());
    assertEquals(5, p.getY());
  }

  @Test
  void incrementsYFromOrigin() {
    Position p = TestFixtures.pos(0, 0);
    Position next = Pa22Factory.eINSTANCE.createDown().nextPosition(p);
    assertEquals(0, next.getX());
    assertEquals(1, next.getY());
  }
}
