package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class PipeQueueTest
{
  private Pipe newPipe(PipeShape shape)
  {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(shape);
    return pipe;
  }

  @Test
  public void peekReturnsNullForEmptyQueue()
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();

    assertNull(queue.peek());
    assertTrue(queue.getPipeQueue().isEmpty());
  }

  @Test
  public void peekReturnsFrontWithoutConsumingOrReordering()
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
    Pipe p1 = newPipe(PipeShape.HORIZONTAL);
    Pipe p2 = newPipe(PipeShape.VERTICAL);
    Pipe p3 = newPipe(PipeShape.CROSS);
    queue.getPipeQueue().add(p1);
    queue.getPipeQueue().add(p2);
    queue.getPipeQueue().add(p3);

    assertSame(p1, queue.peek());
    assertEquals(3, queue.getPipeQueue().size());
    assertSame(p1, queue.getPipeQueue().get(0));
    assertSame(p2, queue.getPipeQueue().get(1));
    assertSame(p3, queue.getPipeQueue().get(2));
  }

  @Test
  public void consumeRemovesFrontAndRefillsToMaxLength()
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
    int max = queue.getMaxGenLength();
    Pipe p1 = newPipe(PipeShape.HORIZONTAL);
    Pipe p2 = newPipe(PipeShape.VERTICAL);
    queue.getPipeQueue().add(p1);
    queue.getPipeQueue().add(p2);

    queue.consume();

    EList<Pipe> contents = queue.getPipeQueue();
    assertEquals(max, contents.size());
    assertSame(p2, contents.get(0));
    assertFalse(contents.contains(p1));
    for (int i = 1; i < contents.size(); i++)
    {
      Pipe generated = contents.get(i);
      assertNotNull(generated);
      assertFalse(generated.isFilled());
      assertNotNull(generated.getShape());
      assertTrue(PipeShape.VALUES.contains(generated.getShape()));
    }
  }

  @Test
  public void consumeDoesNotTrimQueueWithMoreThanMaxLength()
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
    Pipe removed = newPipe(PipeShape.HORIZONTAL);
    queue.getPipeQueue().add(removed);
    for (int i = 0; i < 6; i++)
    {
      queue.getPipeQueue().add(newPipe(PipeShape.VERTICAL));
    }
    assertEquals(7, queue.getPipeQueue().size());

    Pipe expectedFront = queue.getPipeQueue().get(1);
    queue.consume();

    assertEquals(6, queue.getPipeQueue().size());
    assertSame(expectedFront, queue.getPipeQueue().get(0));
    assertFalse(queue.getPipeQueue().contains(removed));
  }

  @Test
  public void consumeRefillsQueueOfExactlyMaxLengthAfterRemoval()
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
    for (int i = 0; i < queue.getMaxGenLength(); i++)
    {
      queue.getPipeQueue().add(newPipe(PipeShape.BOTTOM_RIGHT));
    }
    Pipe second = queue.getPipeQueue().get(1);

    queue.consume();

    assertEquals(queue.getMaxGenLength(), queue.getPipeQueue().size());
    assertSame(second, queue.getPipeQueue().get(0));
  }

  @Test
  public void undoInsertsPipeAtFrontAndPreservesOrder()
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
    Pipe p1 = newPipe(PipeShape.HORIZONTAL);
    Pipe p2 = newPipe(PipeShape.VERTICAL);
    Pipe restored = newPipe(PipeShape.TOP_LEFT);
    queue.getPipeQueue().add(p1);
    queue.getPipeQueue().add(p2);

    queue.undo(restored);

    assertEquals(3, queue.getPipeQueue().size());
    assertSame(restored, queue.getPipeQueue().get(0));
    assertSame(p1, queue.getPipeQueue().get(1));
    assertSame(p2, queue.getPipeQueue().get(2));
  }

  @Test
  public void undoDoesNotTrimQueueBeyondMaxLength()
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
    for (int i = 0; i < queue.getMaxGenLength(); i++)
    {
      queue.getPipeQueue().add(newPipe(PipeShape.CROSS));
    }
    Pipe restored = newPipe(PipeShape.BOTTOM_LEFT);

    queue.undo(restored);

    assertEquals(queue.getMaxGenLength() + 1, queue.getPipeQueue().size());
    assertSame(restored, queue.getPipeQueue().get(0));
  }

  @Test
  public void generateNewPipeReturnsNewUnfilledPipeWithSupportedShape()
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
    Pipe existing = newPipe(PipeShape.HORIZONTAL);
    queue.getPipeQueue().add(existing);

    Pipe generated = queue.generateNewPipe();

    assertNotNull(generated);
    assertNotSame(existing, generated);
    assertFalse(generated.isFilled());
    assertNotNull(generated.getShape());
    assertTrue(PipeShape.VALUES.contains(generated.getShape()));
    assertEquals(1, queue.getPipeQueue().size());
    assertSame(existing, queue.getPipeQueue().get(0));
  }

  @Test
  public void generateNewPipeRepeatedlyProducesValidUnfilledPipes()
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();

    for (int i = 0; i < 20; i++)
    {
      Pipe generated = queue.generateNewPipe();
      assertNotNull(generated);
      assertFalse(generated.isFilled());
      assertNotNull(generated.getShape());
      assertTrue(PipeShape.VALUES.contains(generated.getShape()));
    }
    assertTrue(queue.getPipeQueue().isEmpty());
  }
}
