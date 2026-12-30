package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class PipeQueueGenerateNewPipeTest {

  @Test
  void test01_generateForEmptyQueue() {
    // 12_pipe_queue_generate_new_pipe-01
    PipeQueue pipeQueue = Pa19Factory.eINSTANCE.createPipeQueue();
    assertTrue(pipeQueue.getPipeQueue().isEmpty());

    Pipe created = pipeQueue.generateNewPipe();
    assertNotNull(created);
    assertFalse(created.isFilled());
    assertTrue(validShape(created));
    assertTrue(pipeQueue.getPipeQueue().isEmpty());
  }

  @Test
  void test02_generateForNonEmptyQueue() {
    // 12_pipe_queue_generate_new_pipe-02
    Game game = game(4, 4, 0, MAP_4_STD, defaultPipes());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());

    PipeQueue pipeQueue = game.getPipeQueue();
    EList<Pipe> before = new BasicEList<Pipe>();
    before.addAll(pipeQueue.getPipeQueue());

    Pipe created = pipeQueue.generateNewPipe();
    assertNotNull(created);
    assertFalse(created.isFilled());
    assertTrue(validShape(created));
    assertEquals(5, pipeQueue.getPipeQueue().size());
    for (int i = 0; i < before.size(); i++) {
      assertSame(before.get(i), pipeQueue.getPipeQueue().get(i));
    }
    assertTrue(pipeQueue.getPipeQueue().stream().noneMatch(p -> p == created));
  }
}
