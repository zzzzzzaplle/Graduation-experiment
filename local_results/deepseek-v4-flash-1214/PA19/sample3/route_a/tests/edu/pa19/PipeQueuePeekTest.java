package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PipeQueuePeekTest {

  @Test
  void test01_emptyQueue() {
    // 09_pipe_queue_peek-01
    PipeQueue pipeQueue = Pa19Factory.eINSTANCE.createPipeQueue();
    assertTrue(pipeQueue.getPipeQueue().isEmpty());
    assertNull(pipeQueue.peek());
    assertTrue(pipeQueue.getPipeQueue().isEmpty());
  }

  @Test
  void test02_nonEmptyQueue() {
    // 09_pipe_queue_peek-02
    Game game = game(4, 4, 0, MAP_4_STD, defaultPipes());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());

    PipeQueue pipeQueue = game.getPipeQueue();
    assertEquals(5, pipeQueue.getPipeQueue().size());
    assertEquals(PipeShape.HORIZONTAL, pipeQueue.getPipeQueue().get(0).getShape());

    Pipe front = pipeQueue.getPipeQueue().get(0);
    Pipe peeked = pipeQueue.peek();
    assertSame(front, peeked);
    assertEquals(PipeShape.HORIZONTAL, peeked.getShape());
    assertEquals(5, pipeQueue.getPipeQueue().size());
    assertEquals(PipeShape.HORIZONTAL, pipeQueue.getPipeQueue().get(0).getShape());
    assertEquals(PipeShape.VERTICAL, pipeQueue.getPipeQueue().get(1).getShape());
  }
}
