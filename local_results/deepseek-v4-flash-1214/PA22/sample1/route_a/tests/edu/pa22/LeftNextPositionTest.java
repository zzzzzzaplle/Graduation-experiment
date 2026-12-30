package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LeftNextPositionTest {

  @Test
  void test03_left_next_position_01_firstColumn() {
    Left left = Pa22Factory.eINSTANCE.createLeft();
    Position current = TestFixtures.pos(0, 2);
    Position next = left.nextPosition(current);
    assertEquals(-1, next.getX());
    assertEquals(2, next.getY());
    assertEquals(0, current.getX());
    assertEquals(2, current.getY());
  }

  @Test
  void test03_left_next_position_02_interiorColumn() {
    Left left = Pa22Factory.eINSTANCE.createLeft();
    Position current = TestFixtures.pos(2, 2);
    Position next = left.nextPosition(current);
    assertEquals(1, next.getX());
    assertEquals(2, next.getY());
    assertEquals(2, current.getX());
    assertEquals(2, current.getY());
  }
}
