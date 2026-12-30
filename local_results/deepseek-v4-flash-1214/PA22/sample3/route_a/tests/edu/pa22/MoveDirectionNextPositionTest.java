package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import org.junit.jupiter.api.Test;

class MoveDirectionNextPositionTest {

  private void assertBaseDirections(Position current) {
    Up up = Pa22Factory.eINSTANCE.createUp();
    Down down = Pa22Factory.eINSTANCE.createDown();
    Left left = Pa22Factory.eINSTANCE.createLeft();
    Right right = Pa22Factory.eINSTANCE.createRight();

    Position upResult = up.nextPosition(current);
    assertNotSame(current, upResult);
    assertEquals(current.getX(), upResult.getX());
    assertEquals(current.getY() - 1, upResult.getY());
    assertEquals(2, current.getX());
    assertEquals(2, current.getY());

    Position downResult = down.nextPosition(current);
    assertNotSame(current, downResult);
    assertEquals(current.getX(), downResult.getX());
    assertEquals(current.getY() + 1, downResult.getY());
    assertEquals(2, current.getX());
    assertEquals(2, current.getY());

    Position leftResult = left.nextPosition(current);
    assertNotSame(current, leftResult);
    assertEquals(current.getX() - 1, leftResult.getX());
    assertEquals(current.getY(), leftResult.getY());
    assertEquals(2, current.getX());
    assertEquals(2, current.getY());

    Position rightResult = right.nextPosition(current);
    assertNotSame(current, rightResult);
    assertEquals(current.getX() + 1, rightResult.getX());
    assertEquals(current.getY(), rightResult.getY());
    assertEquals(2, current.getX());
    assertEquals(2, current.getY());
  }

  // 01_move_direction_next_position-01
  @Test
  void testTopEdgeUpBoundary() {
    assertBaseDirections(TestFixtures.pos(2, 2));

    Position topEdge = TestFixtures.pos(2, 0);
    Position result = Pa22Factory.eINSTANCE.createUp().nextPosition(topEdge);
    assertEquals(2, result.getX());
    assertEquals(-1, result.getY());
    assertEquals(0, topEdge.getY());
  }

  // 01_move_direction_next_position-02
  @Test
  void testLeftEdgeLeftBoundary() {
    assertBaseDirections(TestFixtures.pos(2, 2));

    Position leftEdge = TestFixtures.pos(0, 2);
    Position result = Pa22Factory.eINSTANCE.createLeft().nextPosition(leftEdge);
    assertEquals(-1, result.getX());
    assertEquals(2, result.getY());
    assertEquals(0, leftEdge.getX());
  }

  // 01_move_direction_next_position-03
  @Test
  void testRightEdgeRightBoundary() {
    assertBaseDirections(TestFixtures.pos(2, 2));

    Position rightEdge = TestFixtures.pos(4, 2);
    Position result = Pa22Factory.eINSTANCE.createRight().nextPosition(rightEdge);
    assertEquals(5, result.getX());
    assertEquals(2, result.getY());
    assertEquals(4, rightEdge.getX());
    assertEquals(2, rightEdge.getY());
  }

  // 01_move_direction_next_position-04
  @Test
  void testBottomEdgeDownBoundary() {
    assertBaseDirections(TestFixtures.pos(2, 2));

    Position bottomEdge = TestFixtures.pos(2, 4);
    Position result = Pa22Factory.eINSTANCE.createDown().nextPosition(bottomEdge);
    assertEquals(2, result.getX());
    assertEquals(5, result.getY());
    assertEquals(2, bottomEdge.getX());
    assertEquals(4, bottomEdge.getY());
  }
}
