package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DownNextPositionTest {

  @Test
  void test02_down_next_position_01_bottomRow() {
    Down down = Pa22Factory.eINSTANCE.createDown();
    Position current = TestFixtures.pos(2, 3);
    Position next = down.nextPosition(current);
    assertEquals(2, next.getX());
    assertEquals(4, next.getY());
    assertEquals(2, current.getX());
    assertEquals(3, current.getY());
  }

  @Test
  void test02_down_next_position_02_interiorRow() {
    Down down = Pa22Factory.eINSTANCE.createDown();
    Position current = TestFixtures.pos(2, 1);
    Position next = down.nextPosition(current);
    assertEquals(2, next.getX());
    assertEquals(2, next.getY());
    assertEquals(2, current.getX());
    assertEquals(1, current.getY());
  }
}
