package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import org.eclipse.emf.common.util.EList;

public class PipeQueueTest
{
  private PipeQueue queue()
  {
    return Pa19Factory.eINSTANCE.createPipeQueue();
  }

  private Pipe pipe(PipeShape shape)
  {
    Pipe p = Pa19Factory.eINSTANCE.createPipe();
    p.setShape(shape);
    return p;
  }

  @Test
  public void peekReturnsFrontWithoutRemoving()
  {
    PipeQueue pq = queue();
    Pipe p1 = pipe(PipeShape.HORIZONTAL);
    Pipe p2 = pipe(PipeShape.VERTICAL);
    pq.getPipeQueue().add(p1);
    pq.getPipeQueue().add(p2);
    assertSame(p1, pq.peek());
    assertEquals(2, pq.getPipeQueue().size());
    assertSame(p1, pq.getPipeQueue().get(0));
  }

  @Test
  public void peekEmptyReturnsNull()
  {
    PipeQueue pq = queue();
    assertNull(pq.peek());
  }

  @Test
  public void consumeRemovesFrontAndRefillsToMax()
  {
    PipeQueue pq = queue();
    int max = pq.getMaxGenLength();
    Pipe first = pipe(PipeShape.HORIZONTAL);
    pq.getPipeQueue().add(first);
    for (int i = 1; i < max; i++)
    {
      pq.getPipeQueue().add(pipe(PipeShape.VERTICAL));
    }
    assertEquals(max, pq.getPipeQueue().size());

    pq.consume();

    assertEquals(max, pq.getPipeQueue().size());
    assertFalse(pq.getPipeQueue().contains(first));
    assertNotSame(first, pq.peek());
  }

  @Test
  public void consumeFromShortQueueRefillsToMax()
  {
    PipeQueue pq = queue();
    int max = pq.getMaxGenLength();
    Pipe first = pipe(PipeShape.CROSS);
    pq.getPipeQueue().add(first);
    pq.getPipeQueue().add(pipe(PipeShape.TOP_LEFT));

    pq.consume();

    assertEquals(max, pq.getPipeQueue().size());
    assertFalse(pq.getPipeQueue().contains(first));
  }

  @Test
  public void undoInsertsAtFront()
  {
    PipeQueue pq = queue();
    Pipe existing = pipe(PipeShape.HORIZONTAL);
    Pipe restored = pipe(PipeShape.VERTICAL);
    pq.getPipeQueue().add(existing);
    int before = pq.getPipeQueue().size();

    pq.undo(restored);

    assertEquals(before + 1, pq.getPipeQueue().size());
    assertSame(restored, pq.getPipeQueue().get(0));
    assertSame(restored, pq.peek());
    assertSame(existing, pq.getPipeQueue().get(1));
  }

  @Test
  public void undoOnEmptyQueueMakesPipeFront()
  {
    PipeQueue pq = queue();
    Pipe restored = pipe(PipeShape.CROSS);
    pq.undo(restored);
    assertEquals(1, pq.getPipeQueue().size());
    assertSame(restored, pq.peek());
  }

  @Test
  public void generateNewPipeReturnsUnfilledValidPipe()
  {
    PipeQueue pq = queue();
    Pipe generated = pq.generateNewPipe();
    assertNotNull(generated);
    assertFalse(generated.isFilled());
    assertNotNull(generated.getShape());
    assertTrue(PipeShape.VALUES.contains(generated.getShape()));
  }

  @Test
  public void generateNewPipeDoesNotChangeQueue()
  {
    PipeQueue pq = queue();
    Pipe existing = pipe(PipeShape.HORIZONTAL);
    pq.getPipeQueue().add(existing);
    pq.generateNewPipe();
    assertEquals(1, pq.getPipeQueue().size());
    assertSame(existing, pq.peek());
  }
}
