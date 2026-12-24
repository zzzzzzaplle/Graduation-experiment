package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import org.junit.jupiter.api.Test;

class RightTest {
  @Test
  void returnsPositionToTheRightAndDoesNotModifyInput() {
    Position p = TestFixtures.pos(3, 4);
    Position next = Pa22Factory.eINSTANCE.createRight().nextPosition(p);
    assertNotSame(p, next);
    assertEquals(4, next.getX());
    assertEquals(4, next.getY());
    assertEquals(3, p.getX());
    assertEquals(4, p.getY());
  }

  @Test
  void incrementsXFromOrigin() {
    Position p = TestFixtures.pos(0, 0);
    Position next = Pa22Factory.eINSTANCE.createRight().nextPosition(p);
    assertEquals(1, next.getX());
    assertEquals(0, next.getY());
  }
}
