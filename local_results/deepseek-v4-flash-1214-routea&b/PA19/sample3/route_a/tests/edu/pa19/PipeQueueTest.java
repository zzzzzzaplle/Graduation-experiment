package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class PipeQueueTest
{
  private final Pa19Factory factory = Pa19Factory.eINSTANCE;

  private Pipe newPipe(PipeShape shape)
  {
    Pipe pipe = factory.createPipe();
    pipe.setShape(shape);
    pipe.setFilled(false);
    return pipe;
  }

  @Test
  void peekReturnsFrontWithoutModifyingQueue()
  {
    PipeQueue queue = factory.createPipeQueue();
    Pipe first = newPipe(PipeShape.HORIZONTAL);
    Pipe second = newPipe(PipeShape.VERTICAL);
    EList<Pipe> list = queue.getPipeQueue();
    list.add(first);
    list.add(second);

    assertSame(first, queue.peek());
    assertEquals(2, list.size());
    assertSame(first, list.get(0));
  }

  @Test
  void peekReturnsNullWhenEmpty()
  {
    PipeQueue queue = factory.createPipeQueue();
    assertNull(queue.peek());
    assertTrue(queue.getPipeQueue().isEmpty());
  }

  @Test
  void consumeRemovesFrontAndRefillsToMaxLength()
  {
    PipeQueue queue = factory.createPipeQueue();
    int max = queue.getMaxGenLength();
    Pipe first = newPipe(PipeShape.HORIZONTAL);
    Pipe second = newPipe(PipeShape.VERTICAL);
    queue.getPipeQueue().add(first);
    queue.getPipeQueue().add(second);

    queue.consume();

    assertEquals(max, queue.getPipeQueue().size());
    assertSame(second, queue.peek());
    assertFalse(queue.getPipeQueue().contains(first));
  }

  @Test
  void consumeOnEmptyQueueRefillsGracefully()
  {
    PipeQueue queue = factory.createPipeQueue();

    queue.consume();

    assertEquals(queue.getMaxGenLength(), queue.getPipeQueue().size());
    for (Pipe pipe : queue.getPipeQueue())
    {
      assertNotNull(pipe);
      assertFalse(pipe.isFilled());
      assertNotNull(pipe.getShape());
    }
  }

  @Test
  void undoInsertsRestoredPipeAtFront()
  {
    PipeQueue queue = factory.createPipeQueue();
    Pipe restored = newPipe(PipeShape.CROSS);
    Pipe first = newPipe(PipeShape.HORIZONTAL);
    Pipe second = newPipe(PipeShape.VERTICAL);
    queue.getPipeQueue().add(first);
    queue.getPipeQueue().add(second);

    queue.undo(restored);

    EList<Pipe> list = queue.getPipeQueue();
    assertEquals(3, list.size());
    assertSame(restored, list.get(0));
    assertSame(first, list.get(1));
    assertSame(second, list.get(2));
  }

  @Test
  void generateNewPipeReturnsUnfilledRandomPipeWithoutChangingQueue()
  {
    PipeQueue queue = factory.createPipeQueue();
    int sizeBefore = queue.getPipeQueue().size();

    for (int i = 0; i < 30; i++)
    {
      Pipe pipe = queue.generateNewPipe();
      assertNotNull(pipe);
      assertFalse(pipe.isFilled());
      assertNotNull(pipe.getShape());
      assertTrue(PipeShape.VALUES.contains(pipe.getShape()));
    }

    assertEquals(sizeBefore, queue.getPipeQueue().size());
  }
}
