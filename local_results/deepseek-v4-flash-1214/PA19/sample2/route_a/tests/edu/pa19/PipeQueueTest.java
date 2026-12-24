package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PipeQueueTest
{
  private Pa19Factory factory;
  private Pa19Helper helper;

  @BeforeEach
  public void setUp()
  {
    factory = Pa19Factory.eINSTANCE;
    helper = factory.createPa19Helper();
  }

  private List<Pipe> createPipes(int count)
  {
    List<Pipe> pipes = new ArrayList<Pipe>();
    for (int i = 0; i < count; i++)
    {
      Pipe pipe = helper.pipeFromString("HZ");
      pipes.add(pipe);
    }
    return pipes;
  }

  @Test
  public void peekReturnsNullWhenQueueIsEmpty()
  {
    PipeQueue queue = factory.createPipeQueue();
    assertNull(queue.peek());
    assertTrue(queue.getPipeQueue().isEmpty());
  }

  @Test
  public void peekReturnsFrontWithoutModifyingQueue()
  {
    PipeQueue queue = factory.createPipeQueue();
    List<Pipe> pipes = createPipes(3);
    queue.getPipeQueue().addAll(pipes);

    assertSame(pipes.get(0), queue.peek());
    assertEquals(3, queue.getPipeQueue().size());
    assertSame(pipes.get(0), queue.getPipeQueue().get(0));
  }

  @Test
  public void consumeRemovesFrontAndRefillsToMaxLength()
  {
    PipeQueue queue = factory.createPipeQueue();
    List<Pipe> pipes = createPipes(5);
    queue.getPipeQueue().addAll(pipes);

    queue.consume();

    assertEquals(queue.getMaxGenLength(), queue.getPipeQueue().size());
    assertSame(pipes.get(1), queue.peek());
    for (Pipe p : queue.getPipeQueue())
    {
      assertNotSame(pipes.get(0), p);
    }
  }

  @Test
  public void consumeRefillsFromShorterQueue()
  {
    PipeQueue queue = factory.createPipeQueue();
    List<Pipe> pipes = createPipes(2);
    queue.getPipeQueue().addAll(pipes);

    queue.consume();

    assertEquals(queue.getMaxGenLength(), queue.getPipeQueue().size());
    assertSame(pipes.get(1), queue.peek());
  }

  @Test
  public void consumeOnEmptyQueueIsNoOp()
  {
    PipeQueue queue = factory.createPipeQueue();
    assertDoesNotThrow(queue::consume);
    assertTrue(queue.getPipeQueue().isEmpty());
  }

  @Test
  public void undoInsertsPipeAtFrontAndIncreasesLength()
  {
    PipeQueue queue = factory.createPipeQueue();
    List<Pipe> pipes = createPipes(2);
    queue.getPipeQueue().addAll(pipes);

    Pipe restored = helper.pipeFromString("VT");
    queue.undo(restored);

    assertEquals(3, queue.getPipeQueue().size());
    assertSame(restored, queue.peek());
    assertSame(pipes.get(0), queue.getPipeQueue().get(1));
    assertSame(pipes.get(1), queue.getPipeQueue().get(2));
  }

  @Test
  public void generateNewPipeCreatesUnfilledPipeWithValidShapeAndLeavesQueueUnchanged()
  {
    PipeQueue queue = factory.createPipeQueue();

    Pipe generated = queue.generateNewPipe();

    assertNotNull(generated);
    assertFalse(generated.isFilled());
    assertNotNull(generated.getShape());
    assertTrue(PipeShape.VALUES.contains(generated.getShape()));
    assertTrue(queue.getPipeQueue().isEmpty());
  }
}
