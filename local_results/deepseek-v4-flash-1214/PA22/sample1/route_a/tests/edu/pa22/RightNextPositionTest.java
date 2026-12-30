package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RightNextPositionTest {

  @Test
  void test04_right_next_position_01_lastColumn() {
    Right right = Pa22Factory.eINSTANCE.createRight();
    Position current = TestFixtures.pos(3, 2);
    Position next = right.nextPosition(current);
    assertEquals(4, next.getX());
    assertEquals(2, next.getY());
    assertEquals(3, current.getX());
    assertEquals(2, current.getY());
  }

  @Test
  void test04_right_next_position_02_interiorColumn() {
    Right right = Pa22Factory.eINSTANCE.createRight();
    Position current = TestFixtures.pos(2, 2);
    Position next = right.nextPosition(current);
    assertEquals(3, next.getX());
    assertEquals(2, next.getY());
    assertEquals(2, current.getX());
    assertEquals(2, current.getY());
  }
}
