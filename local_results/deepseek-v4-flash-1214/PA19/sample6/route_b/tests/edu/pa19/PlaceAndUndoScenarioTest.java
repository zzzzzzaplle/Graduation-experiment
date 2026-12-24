package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PlaceAndUndoScenarioTest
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
  public void placePipeSuccessUpdatesBoardQueueHistoryAndSteps()
  {
    Game game = newGame(5, "HZ", "VT", "TL", "TR", "BL");
    PipeQueue queue = game.getPipeQueue();
    CellStack stack = game.getCellStack();

    assertEquals(5, queue.getPipeQueue().size());
    Pipe first = queue.peek();
    assertEquals(PipeShape.HORIZONTAL, first.getShape());

    boolean placed = game.placePipe(1, 'B');

    assertTrue(placed);
    FillableCell cell = (FillableCell) game.getMap().getCell()[1][2];
    assertSame(first, cell.getPipe());
    assertEquals(1, game.getNumOfSteps());
    assertEquals(1, stack.getStack().size());
    assertSame(cell, stack.getStack().get(0));
    assertEquals(0, stack.getUndoCount());

    assertEquals(5, queue.getPipeQueue().size());
    Pipe second = queue.peek();
    assertNotSame(first, second);
    assertEquals(PipeShape.VERTICAL, second.getShape());
  }

  @Test
  public void failedPlacementsLeaveGameStateUnchanged()
  {
    Game game = newGame(5, "HZ", "VT", "TL", "TR", "BL");
    PipeQueue queue = game.getPipeQueue();
    Pipe front = queue.peek();
    int queueSize = queue.getPipeQueue().size();

    assertFalse(game.placePipe(0, 'B'));
    assertFalse(game.placePipe(2, 'B'));
    assertFalse(game.placePipe(1, 'A'));
    assertFalse(game.placePipe(1, 'D'));
    assertFalse(game.placePipe(1, 'E'));
    assertFalse(game.placePipe(1, 'Z'));

    assertEquals(0, game.getNumOfSteps());
    assertEquals(0, game.getCellStack().getStack().size());
    assertEquals(0, game.getCellStack().getUndoCount());
    assertEquals(queueSize, queue.getPipeQueue().size());
    assertSame(front, queue.peek());
    assertNull(((FillableCell) game.getMap().getCell()[1][2]).getPipe());

    assertTrue(game.placePipe(1, 'B'));
    int stepsAfterSuccess = game.getNumOfSteps();
    int stackSizeAfterSuccess = game.getCellStack().getStack().size();
    Pipe occupiedCellPipe = ((FillableCell) game.getMap().getCell()[1][2]).getPipe();

    assertFalse(game.placePipe(1, 'B'));

    assertEquals(stepsAfterSuccess, game.getNumOfSteps());
    assertEquals(stackSizeAfterSuccess, game.getCellStack().getStack().size());
    assertSame(occupiedCellPipe, ((FillableCell) game.getMap().getCell()[1][2]).getPipe());
  }

  @Test
  public void undoRevertsMostRecentPlacementsAndRestoresQueueFront()
  {
    Game game = newGame(5, "HZ", "VT", "TL", "TR", "BL");
    PipeQueue queue = game.getPipeQueue();
    CellStack stack = game.getCellStack();

    Pipe p0 = queue.peek();
    assertTrue(game.placePipe(1, 'B'));
    Pipe p1 = queue.peek();
    assertNotSame(p0, p1);
    assertTrue(game.placePipe(1, 'C'));

    FillableCell cellB = (FillableCell) game.getMap().getCell()[1][2];
    FillableCell cellC = (FillableCell) game.getMap().getCell()[1][3];
    assertSame(p0, cellB.getPipe());
    assertSame(p1, cellC.getPipe());
    assertEquals(2, stack.getStack().size());
    assertEquals(2, game.getNumOfSteps());

    assertTrue(game.undoStep());

    assertNull(cellC.getPipe());
    assertSame(p0, cellB.getPipe());
    assertSame(p1, queue.peek());
    assertEquals(6, queue.getPipeQueue().size());
    assertEquals(1, stack.getStack().size());
    assertEquals(1, stack.getUndoCount());
    assertEquals(3, game.getNumOfSteps());

    assertTrue(game.undoStep());

    assertNull(cellB.getPipe());
    assertSame(p0, queue.peek());
    assertEquals(7, queue.getPipeQueue().size());
    assertEquals(0, stack.getStack().size());
    assertEquals(2, stack.getUndoCount());
    assertEquals(4, game.getNumOfSteps());

    assertFalse(game.undoStep());

    assertNull(cellB.getPipe());
    assertSame(p0, queue.peek());
    assertEquals(7, queue.getPipeQueue().size());
    assertEquals(0, stack.getStack().size());
    assertEquals(2, stack.getUndoCount());
    assertEquals(4, game.getNumOfSteps());
  }

  @Test
  public void undoOnEmptyHistoryFailsWithoutChangingState()
  {
    Game game = newGame(3, "HZ", "VT", "TL", "TR", "BL");

    assertFalse(game.undoStep());

    assertEquals(0, game.getNumOfSteps());
    assertEquals(0, game.getCellStack().getUndoCount());
    assertEquals(0, game.getCellStack().getStack().size());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertNull(((FillableCell) game.getMap().getCell()[1][2]).getPipe());
  }
}
