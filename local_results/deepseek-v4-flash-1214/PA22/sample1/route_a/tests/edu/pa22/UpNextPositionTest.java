package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class UpNextPositionTest {

  @Test
  void test01_up_next_position_01_topRow() {
    Up up = Pa22Factory.eINSTANCE.createUp();
    Position current = TestFixtures.pos(2, 0);
    Position next = up.nextPosition(current);
    assertEquals(2, next.getX());
    assertEquals(-1, next.getY());
    assertEquals(2, current.getX());
    assertEquals(0, current.getY());
  }

  @Test
  void test01_up_next_position_02_interiorRow() {
    Up up = Pa22Factory.eINSTANCE.createUp();
    Position current = TestFixtures.pos(2, 2);
    Position next = up.nextPosition(current);
    assertEquals(2, next.getX());
    assertEquals(1, next.getY());
    assertEquals(2, current.getX());
    assertEquals(2, current.getY());
  }
}
