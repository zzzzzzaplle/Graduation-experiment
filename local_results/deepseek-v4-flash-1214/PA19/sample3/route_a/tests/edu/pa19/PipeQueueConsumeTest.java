package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class PipeQueueConsumeTest {

  @Test
  void test01_consumeEmptyQueue() {
    // 10_pipe_queue_consume-01
    PipeQueue pipeQueue = Pa19Factory.eINSTANCE.createPipeQueue();
    assertTrue(pipeQueue.getPipeQueue().isEmpty());
    assertEquals(5, pipeQueue.getMaxGenLength());

    pipeQueue.consume();
    EList<Pipe> queue = pipeQueue.getPipeQueue();
    assertEquals(5, queue.size());
    for (Pipe p : queue) {
      assertFalse(p.isFilled());
      assertTrue(validShape(p));
    }
  }

  @Test
  void test02_consumeNonEmptyQueue() {
    // 10_pipe_queue_consume-02
    Game game = game(4, 4, 0, MAP_4_STD, defaultPipes());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertEquals(PipeShape.HORIZONTAL, game.getPipeQueue().peek().getShape());

    PipeQueue pipeQueue = game.getPipeQueue();
    assertEquals(5, pipeQueue.getPipeQueue().size());
    Pipe originalFront = pipeQueue.peek();

    pipeQueue.consume();
    EList<Pipe> queue = pipeQueue.getPipeQueue();
    assertEquals(5, queue.size());
    assertEquals(PipeShape.VERTICAL, pipeQueue.peek().getShape());
    assertFalse(queue.contains(originalFront));
    Pipe last = queue.get(queue.size() - 1);
    assertFalse(last.isFilled());
    assertTrue(validShape(last));
  }
}
