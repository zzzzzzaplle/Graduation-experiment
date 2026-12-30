package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class SkipPipeQueueRefillTest {

  @Test
  void test01_skipWhenQueueExceedsMaximum() {
    // 02_skip_pipe_queue_refill-01
    Game game = game(4, 4, 0, MAP_4_STD, defaultPipes());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertEquals(0, game.getNumOfSteps());

    assertTrue(game.placePipe(1, 'A'));
    assertEquals(PipeShape.HORIZONTAL, fillable(game.getMap(), 1, 1).getPipe().getShape());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());

    assertTrue(game.undoStep());
    assertEquals(6, game.getPipeQueue().getPipeQueue().size());
    assertEquals(PipeShape.HORIZONTAL, game.getPipeQueue().peek().getShape());
    assertEquals(2, game.getNumOfSteps());
    assertNull(fillable(game.getMap(), 1, 1).getPipe());

    game.skipPipe();
    assertEquals(3, game.getNumOfSteps());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertEquals(PipeShape.VERTICAL, game.getPipeQueue().peek().getShape());
    assertNull(fillable(game.getMap(), 1, 1).getPipe());
    assertEquals(1, game.getCellStack().getUndoCount());
  }

  @Test
  void test02_skipWhenQueueAtMaximum() {
    // 02_skip_pipe_queue_refill-02
    Game game = game(4, 4, 0, MAP_4_STD, defaultPipes());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertEquals(0, game.getNumOfSteps());

    Pipe originalFront = game.getPipeQueue().peek();
    game.skipPipe();
    assertEquals(1, game.getNumOfSteps());
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    assertEquals(5, queue.size());
    assertEquals(PipeShape.VERTICAL, game.getPipeQueue().peek().getShape());
    assertFalse(queue.contains(originalFront));
    Pipe last = queue.get(queue.size() - 1);
    assertFalse(last.isFilled());
    assertTrue(validShape(last));
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertNull(fillable(game.getMap(), 1, 1).getPipe());
    assertNull(fillable(game.getMap(), 1, 2).getPipe());
  }
}
