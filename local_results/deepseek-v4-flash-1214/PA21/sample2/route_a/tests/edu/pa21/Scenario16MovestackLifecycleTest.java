package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class Scenario16MovestackLifecycleTest {

  @Test
  void test16_movestack_lifecycle_01() {
    // 16_movestack_lifecycle-01
    MoveStack stack = TestSupport.F.createMoveStack();
    Alive move1 = TestSupport.alive(TestSupport.pos(0, 0), TestSupport.pos(0, 2));

    assertTrue(stack.isEmpty());
    assertEquals(0, stack.getPopCount());

    stack.push(move1);
    assertEquals(1, stack.getMoves().size());
    assertEquals(0, stack.getPopCount());

    assertSame(move1, stack.peek());
    assertEquals(1, stack.getMoves().size());
    assertEquals(0, stack.getPopCount());

    assertSame(move1, stack.pop());
    assertEquals(0, stack.getMoves().size());
    assertEquals(1, stack.getPopCount());

    assertTrue(stack.isEmpty());
  }

  @Test
  void test16_movestack_lifecycle_02() {
    // 16_movestack_lifecycle-02
    MoveStack stack = TestSupport.F.createMoveStack();
    Alive move1 = TestSupport.alive(TestSupport.pos(0, 0), TestSupport.pos(0, 2));
    Alive move2 = TestSupport.alive(TestSupport.pos(0, 2), TestSupport.pos(0, 4));
    stack.push(move1);
    int popCountBefore = stack.getPopCount();

    stack.push(move2);
    assertEquals(2, stack.getMoves().size());
    assertSame(move2, stack.getMoves().get(1));
    assertEquals(popCountBefore, stack.getPopCount());

    assertSame(move2, stack.peek());
    assertEquals(2, stack.getMoves().size());

    assertSame(move2, stack.pop());
    assertEquals(1, stack.getMoves().size());
    assertSame(move1, stack.getMoves().get(0));
    assertEquals(popCountBefore + 1, stack.getPopCount());

    assertFalse(stack.isEmpty());
  }
}
