package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PipeQueueHistoryScenarioTest
{
  private Pa19Helper helper;
  private PipeQueue queue;
  private Pipe p0;
  private Pipe p1;
  private Pipe p2;
  private Pipe p3;
  private Pipe p4;

  @BeforeEach
  void setUp()
  {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
    queue = Pa19Factory.eINSTANCE.createPipeQueue();
    p0 = helper.pipeFromString("HZ");
    p1 = helper.pipeFromString("VT");
    p2 = helper.pipeFromString("TL");
    p3 = helper.pipeFromString("TR");
    p4 = helper.pipeFromString("BL");
    queue.getPipeQueue().add(p0);
    queue.getPipeQueue().add(p1);
    queue.getPipeQueue().add(p2);
    queue.getPipeQueue().add(p3);
    queue.getPipeQueue().add(p4);
  }

  @Test
  void peekReturnsFrontWithoutChangingQueue()
  {
    assertSame(p0, queue.peek());
    assertEquals(5, queue.getPipeQueue().size());
    assertSame(p0, queue.getPipeQueue().get(0));
  }

  @Test
  void consumeRemovesFrontAndRefillsToMaxLength()
  {
    queue.consume();

    EList<Pipe> pipes = queue.getPipeQueue();
    assertEquals(queue.getMaxGenLength(), pipes.size());
    assertSame(p1, pipes.get(0));
    assertFalse(pipes.contains(p0));

    Pipe generated = pipes.get(pipes.size() - 1);
    assertNotNull(generated);
    assertFalse(generated.isFilled());
    assertNotNull(generated.getShape());
  }

  @Test
  void undoRestoresPipeAtFrontAndIncreasesSize()
  {
    queue.consume();
    queue.undo(p0);

    assertEquals(6, queue.getPipeQueue().size());
    assertSame(p0, queue.peek());
    assertSame(p0, queue.getPipeQueue().get(0));
  }

  @Test
  void generateNewPipeReturnsUnfilledPipeWithoutChangingQueue()
  {
    int sizeBefore = queue.getPipeQueue().size();
    Pipe generated = queue.generateNewPipe();

    assertNotNull(generated);
    assertFalse(generated.isFilled());
    assertNotNull(generated.getShape());
    assertEquals(sizeBefore, queue.getPipeQueue().size());
  }

  @Test
  void cellStackPushPopAndUndoCount()
  {
    CellStack stack = Pa19Factory.eINSTANCE.createCellStack();
    assertEquals(0, stack.getUndoCount());
    assertEquals(0, stack.getCount());

    FillableCell cell = helper.createFillableCell(Pa19Factory.eINSTANCE.createCoordinate(), null);
    stack.push(cell);

    assertEquals(1, stack.getStack().size());
    assertEquals(1, stack.getCount());
    assertEquals(stack.getCount(), stack.getUndoCount());

    FillableCell popped = stack.pop();
    assertSame(cell, popped);
    assertEquals(0, stack.getStack().size());
    assertEquals(stack.getCount(), stack.getUndoCount());

    assertNull(stack.pop());
    assertEquals(0, stack.getStack().size());
  }
}
