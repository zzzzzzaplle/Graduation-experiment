package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PipeQueueTest
{
  private Pa19Helper helper;

  @BeforeEach
  void setUp()
  {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
  }

  private PipeQueue queueWith(String... shapes)
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
    EList<Pipe> list = queue.getPipeQueue();
    for (String s : shapes)
    {
      list.add(helper.pipeFromString(s));
    }
    return queue;
  }

  @Test
  void peek_emptyQueue_returnsNull()
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();

    assertNull(queue.peek());
    assertTrue(queue.getPipeQueue().isEmpty());
  }

  @Test
  void peek_nonEmptyQueue_returnsFrontWithoutRemoving()
  {
    PipeQueue queue = queueWith("HZ", "VT", "TL", "TR", "BL");
    Pipe expected = queue.getPipeQueue().get(0);

    Pipe actual = queue.peek();

    assertSame(expected, actual);
    assertEquals(5, queue.getPipeQueue().size());
    assertSame(expected, queue.getPipeQueue().get(0));
  }

  @Test
  void consume_removesFrontAndReplenishesToMaxLength()
  {
    PipeQueue queue = queueWith("HZ", "VT", "TL", "TR", "BL");
    EList<Pipe> list = queue.getPipeQueue();
    Pipe first = list.get(0);
    Pipe second = list.get(1);
    Pipe third = list.get(2);
    Pipe fourth = list.get(3);
    Pipe fifth = list.get(4);

    queue.consume();

    assertEquals(queue.getMaxGenLength(), list.size());
    assertSame(second, list.get(0));
    assertSame(third, list.get(1));
    assertSame(fourth, list.get(2));
    assertSame(fifth, list.get(3));
    assertFalse(list.contains(first));
    Pipe generated = list.get(4);
    assertNotNull(generated);
    assertFalse(generated.isFilled());
    assertTrue(PipeShape.VALUES.contains(generated.getShape()));
    assertNotSame(first, generated);
  }

  @Test
  void consume_belowMaxLength_preservesOrderAndFillsGap()
  {
    PipeQueue queue = queueWith("HZ", "VT");
    EList<Pipe> list = queue.getPipeQueue();
    Pipe second = list.get(1);

    queue.consume();

    assertEquals(queue.getMaxGenLength(), list.size());
    assertSame(second, list.get(0));
    for (int i = 1; i < list.size(); i++)
    {
      assertNotNull(list.get(i));
      assertFalse(list.get(i).isFilled());
      assertTrue(PipeShape.VALUES.contains(list.get(i).getShape()));
    }
  }

  @Test
  void consume_emptyQueue_isUnchanged()
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();

    queue.consume();

    assertTrue(queue.getPipeQueue().isEmpty());
    assertNull(queue.peek());
  }

  @Test
  void undo_restoresPipeAtFrontAndPreservesExistingOrder()
  {
    PipeQueue queue = queueWith("HZ", "VT", "TL", "TR", "BL");
    EList<Pipe> list = queue.getPipeQueue();
    Pipe p0 = list.get(0);
    Pipe p1 = list.get(1);
    Pipe p2 = list.get(2);
    Pipe restored = helper.pipeFromString("CR");

    queue.undo(restored);

    assertEquals(6, list.size());
    assertSame(restored, list.get(0));
    assertSame(p0, list.get(1));
    assertSame(p1, list.get(2));
    assertSame(p2, list.get(3));
  }

  @Test
  void undo_intoEmptyQueue_addsPipeAsFront()
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
    Pipe restored = helper.pipeFromString("BR");

    queue.undo(restored);

    assertEquals(1, queue.getPipeQueue().size());
    assertSame(restored, queue.peek());
  }

  @Test
  void generateNewPipe_returnsFreshUnfilledPipeWithSupportedShape()
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
    Pipe existing = helper.pipeFromString("HZ");
    queue.getPipeQueue().add(existing);

    Pipe generated = queue.generateNewPipe();

    assertNotNull(generated);
    assertNotSame(existing, generated);
    assertFalse(generated.isFilled());
    assertNotNull(generated.getShape());
    assertTrue(PipeShape.VALUES.contains(generated.getShape()));
    assertEquals(1, queue.getPipeQueue().size());
    assertSame(existing, queue.getPipeQueue().get(0));
    assertSame(PipeShape.HORIZONTAL, existing.getShape());
  }

  @Test
  void generateNewPipe_returnsIndependentInstances()
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();

    Pipe first = queue.generateNewPipe();
    Pipe second = queue.generateNewPipe();

    assertNotNull(first);
    assertNotNull(second);
    assertNotSame(first, second);
    assertFalse(first.isFilled());
    assertFalse(second.isFilled());
    assertTrue(PipeShape.VALUES.contains(first.getShape()));
    assertTrue(PipeShape.VALUES.contains(second.getShape()));
  }
}
