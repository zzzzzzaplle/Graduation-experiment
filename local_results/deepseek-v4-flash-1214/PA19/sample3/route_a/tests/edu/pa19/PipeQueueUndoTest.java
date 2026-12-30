package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class PipeQueueUndoTest {

  @Test
  void test01_undoNonNulIntoEmptyQueue() {
    // 11_pipe_queue_undo-01
    PipeQueue pipeQueue = Pa19Factory.eINSTANCE.createPipeQueue();
    assertTrue(pipeQueue.getPipeQueue().isEmpty());

    Pipe restored = pipe("HZ");
    assertEquals(PipeShape.HORIZONTAL, restored.getShape());

    pipeQueue.undo(restored);
    assertEquals(1, pipeQueue.getPipeQueue().size());
    assertSame(restored, pipeQueue.peek());
    assertSame(restored, pipeQueue.getPipeQueue().get(0));
  }

  @Test
  void test02_undoNullLeavesQueueUnchanged() {
    // 11_pipe_queue_undo-02
    PipeQueue pipeQueue = Pa19Factory.eINSTANCE.createPipeQueue();
    assertTrue(pipeQueue.getPipeQueue().isEmpty());

    pipeQueue.undo(null);
    assertTrue(pipeQueue.getPipeQueue().isEmpty());
    assertNull(pipeQueue.peek());
  }

  @Test
  void test03_undoNonNulIntoNonEmptyQueue() {
    // 11_pipe_queue_undo-03
    Game game = game(4, 4, 0, MAP_4_STD, defaultPipes());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());

    PipeQueue pipeQueue = game.getPipeQueue();
    assertEquals(5, pipeQueue.getPipeQueue().size());
    EList<Pipe> original = new org.eclipse.emf.common.util.BasicEList<Pipe>();
    original.addAll(pipeQueue.getPipeQueue());

    Pipe restored = pipe("CR");
    assertEquals(PipeShape.CROSS, restored.getShape());

    pipeQueue.undo(restored);
    EList<Pipe> queue = pipeQueue.getPipeQueue();
    assertEquals(6, queue.size());
    assertSame(restored, pipeQueue.peek());
    assertSame(original.get(0), queue.get(1));
    for (int i = 0; i < original.size(); i++) {
      assertSame(original.get(i), queue.get(i + 1));
    }
  }
}
