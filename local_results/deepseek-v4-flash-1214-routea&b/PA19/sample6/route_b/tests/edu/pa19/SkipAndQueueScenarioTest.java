package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SkipAndQueueScenarioTest
{
  private Pa19Helper helper;

  @BeforeEach
  void setUp()
  {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
  }

  private EList<Pipe> pipeList(final String... reps)
  {
    EList<Pipe> pipes = new BasicEList<Pipe>();
    for (String rep : reps)
    {
      pipes.add(helper.pipeFromString(rep));
    }
    return pipes;
  }

  private Game newGame(final int delay, final String... reps)
  {
    return helper.gameFromString(3, 5, delay, "#####\n#>..<\n#####", pipeList(reps));
  }

  @Test
  public void skipPipeConsumesFrontRefillsAndCountsStep()
  {
    Game game = newGame(5, "HZ", "VT", "TL", "TR", "BL");
    PipeQueue queue = game.getPipeQueue();
    Pipe first = queue.peek();
    assertEquals(PipeShape.HORIZONTAL, first.getShape());

    game.skipPipe();

    assertEquals(1, game.getNumOfSteps());
    assertEquals(5, queue.getPipeQueue().size());
    Pipe front = queue.peek();
    assertNotSame(first, front);
    assertEquals(PipeShape.VERTICAL, front.getShape());
    assertFalse(queue.getPipeQueue().stream().anyMatch(p -> p == first));
    assertNull(((FillableCell) game.getMap().getCell()[1][2]).getPipe());
    assertEquals(0, game.getCellStack().getStack().size());
  }

  @Test
  public void pipeQueuePeekConsumeUndoAndGenerate()
  {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
    assertEquals(5, queue.getMaxGenLength());

    assertNull(queue.peek());
    queue.consume();
    assertEquals(0, queue.getPipeQueue().size());

    Pipe p1 = helper.pipeFromString("HZ");
    Pipe p2 = helper.pipeFromString("VT");
    queue.getPipeQueue().add(p1);
    queue.getPipeQueue().add(p2);
    assertSame(p1, queue.peek());

    queue.consume();

    assertEquals(5, queue.getPipeQueue().size());
    assertSame(p2, queue.peek());
    assertFalse(queue.getPipeQueue().contains(p1));

    Pipe generated = queue.generateNewPipe();
    assertNotNull(generated);
    assertFalse(generated.isFilled());
    assertTrue(PipeShape.VALUES.contains(generated.getShape()));
    Pipe generated2 = queue.generateNewPipe();
    assertNotNull(generated2);
    assertNotSame(generated, generated2);
    assertFalse(generated2.isFilled());
    assertTrue(PipeShape.VALUES.contains(generated2.getShape()));

    queue.undo(p1);

    assertEquals(6, queue.getPipeQueue().size());
    assertSame(p1, queue.peek());

    queue.consume();

    assertEquals(5, queue.getPipeQueue().size());
    assertSame(p2, queue.peek());
  }

  @Test
  public void skipAndPlaceShareQueueOrderAcrossSteps()
  {
    Game game = newGame(5, "HZ", "VT", "TL", "TR", "BL");
    PipeQueue queue = game.getPipeQueue();
    Pipe p0 = queue.peek();

    game.skipPipe();
    Pipe p1 = queue.peek();
    assertNotSame(p0, p1);
    assertEquals(PipeShape.VERTICAL, p1.getShape());

    assertTrue(game.placePipe(1, 'B'));
    FillableCell cell = (FillableCell) game.getMap().getCell()[1][2];
    assertSame(p1, cell.getPipe());
    assertEquals(2, game.getNumOfSteps());

    assertTrue(game.undoStep());
    assertNull(cell.getPipe());
    assertSame(p1, queue.peek());
    assertEquals(3, game.getNumOfSteps());
  }
}
