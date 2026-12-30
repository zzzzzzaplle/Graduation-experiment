package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class PipeQueueTest
{
  private static PipeQueue queueWith(final Pipe... pipes)
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
    for (Pipe pipe : pipes)
    {
      queue.getPipeQueue().add(pipe);
    }
    return queue;
  }

  @Test
  void peek_returnsFrontPipeWithoutChangingQueue()
  {
    Pipe p0 = Pa19TestSupport.pipe("HZ");
    Pipe p1 = Pa19TestSupport.pipe("VT");
    PipeQueue queue = queueWith(p0, p1);

    Pipe front = queue.peek();

    assertSame(p0, front);
    EList<Pipe> items = queue.getPipeQueue();
    assertEquals(2, items.size());
    assertSame(p0, items.get(0));
    assertSame(p1, items.get(1));
  }

  @Test
  void consume_removesFrontRefillsToMaxLengthAndKeepsOrder()
  {
    Pipe p0 = Pa19TestSupport.pipe("HZ");
    Pipe p1 = Pa19TestSupport.pipe("VT");
    Pipe p2 = Pa19TestSupport.pipe("TL");
    Pipe p3 = Pa19TestSupport.pipe("TR");
    Pipe p4 = Pa19TestSupport.pipe("BL");
    PipeQueue queue = queueWith(p0, p1, p2, p3, p4);

    queue.consume();

    EList<Pipe> items = queue.getPipeQueue();
    assertEquals(queue.getMaxGenLength(), items.size());
    assertSame(p1, items.get(0));
    assertSame(p2, items.get(1));
    assertSame(p3, items.get(2));
    assertSame(p4, items.get(3));
    assertNotNull(items.get(4));
    assertNotSame(p0, items.get(4));
  }

  @Test
  void consume_whenBelowMaxLengthAppendsNewPipesUntilFull()
  {
    Pipe p0 = Pa19TestSupport.pipe("HZ");
    Pipe p1 = Pa19TestSupport.pipe("VT");
    PipeQueue queue = queueWith(p0, p1);

    queue.consume();

    EList<Pipe> items = queue.getPipeQueue();
    assertEquals(5, items.size());
    assertSame(p1, items.get(0));
    for (int i = 1; i < items.size(); i++)
    {
      assertNotNull(items.get(i));
      assertFalse(items.get(i).isFilled());
    }
  }

  @Test
  void consume_doesNotTruncateQueueLongerThanMaxLength()
  {
    Pipe p0 = Pa19TestSupport.pipe("HZ");
    Pipe p1 = Pa19TestSupport.pipe("VT");
    Pipe p2 = Pa19TestSupport.pipe("TL");
    Pipe p3 = Pa19TestSupport.pipe("TR");
    Pipe p4 = Pa19TestSupport.pipe("BL");
    Pipe p5 = Pa19TestSupport.pipe("BR");
    Pipe p6 = Pa19TestSupport.pipe("CR");
    PipeQueue queue = queueWith(p0, p1, p2, p3, p4, p5, p6);

    queue.consume();

    EList<Pipe> items = queue.getPipeQueue();
    assertEquals(6, items.size());
    assertSame(p1, items.get(0));
    assertSame(p2, items.get(1));
    assertSame(p3, items.get(2));
    assertSame(p4, items.get(3));
    assertSame(p5, items.get(4));
    assertSame(p6, items.get(5));
  }

  @Test
  void undo_insertsPipeAtFrontAndIncreasesSize()
  {
    Pipe p0 = Pa19TestSupport.pipe("HZ");
    Pipe p1 = Pa19TestSupport.pipe("VT");
    Pipe restored = Pa19TestSupport.pipe("CR");
    PipeQueue queue = queueWith(p0, p1);

    queue.undo(restored);

    EList<Pipe> items = queue.getPipeQueue();
    assertEquals(3, items.size());
    assertSame(restored, items.get(0));
    assertSame(p0, items.get(1));
    assertSame(p1, items.get(2));
  }

  @Test
  void undo_doesNotTruncateEvenWhenQueueExceedsMaxLength()
  {
    Pipe p0 = Pa19TestSupport.pipe("HZ");
    Pipe p1 = Pa19TestSupport.pipe("VT");
    Pipe p2 = Pa19TestSupport.pipe("TL");
    Pipe p3 = Pa19TestSupport.pipe("TR");
    Pipe p4 = Pa19TestSupport.pipe("BL");
    Pipe restored = Pa19TestSupport.pipe("BR");
    PipeQueue queue = queueWith(p0, p1, p2, p3, p4);
    assertEquals(queue.getMaxGenLength(), queue.getPipeQueue().size());

    queue.undo(restored);

    EList<Pipe> items = queue.getPipeQueue();
    assertEquals(6, items.size());
    assertSame(restored, items.get(0));
    assertSame(p4, items.get(5));
  }

  @Test
  void undo_intoEmptyQueueCreatesSingleFrontElement()
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
    Pipe restored = Pa19TestSupport.pipe("HZ");

    queue.undo(restored);

    assertEquals(1, queue.getPipeQueue().size());
    assertSame(restored, queue.getPipeQueue().get(0));
  }

  @Test
  void generateNewPipe_returnsUnfilledSupportedPipeWithoutChangingQueue()
  {
    Pipe existing = Pa19TestSupport.pipe("HZ");
    PipeQueue queue = queueWith(existing);

    Pipe previous = null;
    for (int i = 0; i < 50; i++)
    {
      Pipe generated = queue.generateNewPipe();

      assertNotNull(generated);
      assertNotNull(generated.getShape());
      assertTrue(PipeShape.VALUES.contains(generated.getShape()));
      assertFalse(generated.isFilled());
      assertNotSame(existing, generated);
      if (previous != null)
      {
        assertNotSame(previous, generated);
      }
      previous = generated;
    }

    assertEquals(1, queue.getPipeQueue().size());
    assertSame(existing, queue.getPipeQueue().get(0));
  }
}
