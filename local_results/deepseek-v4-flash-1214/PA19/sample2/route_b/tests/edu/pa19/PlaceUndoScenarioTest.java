package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PlaceUndoScenarioTest
{
  private static final String GRID =
      "WWWWW\n" +
      "W...W\n" +
      "W>..<\n" +
      "W...W\n" +
      "WWWWW";

  private Pa19Helper helper;
  private Pipe p0;
  private Pipe p1;
  private Pipe p2;
  private Pipe p3;
  private Pipe p4;
  private Game game;

  private Game createGame(int delay)
  {
    EList<Pipe> pipes = new BasicEList<Pipe>();
    p0 = helper.pipeFromString("HZ");
    p1 = helper.pipeFromString("VT");
    p2 = helper.pipeFromString("TL");
    p3 = helper.pipeFromString("TR");
    p4 = helper.pipeFromString("BL");
    pipes.add(p0);
    pipes.add(p1);
    pipes.add(p2);
    pipes.add(p3);
    pipes.add(p4);
    return helper.gameFromString(5, 5, delay, GRID, pipes);
  }

  @BeforeEach
  void setUp()
  {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
    game = createGame(2);
  }

  @Test
  void placePipeSuccessUpdatesQueueMapHistoryAndSteps()
  {
    assertTrue(game.placePipe(1, 'A'));

    FillableCell placed = (FillableCell) game.getMap().getCell()[1][1];
    assertSame(p0, placed.getPipe());
    assertEquals(1, game.getNumOfSteps());

    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    assertEquals(5, queue.size());
    assertSame(p1, queue.get(0));

    EList<FillableCell> stack = game.getCellStack().getStack();
    assertEquals(1, stack.size());
    assertTrue(stack.contains(placed));
  }

  @Test
  void failedPlacementLeavesStateUnchanged()
  {
    // Wall cell
    assertFalse(game.placePipe(0, 'A'));
    // Source termination cell
    assertFalse(game.placePipe(2, 'A'));
    // Out of bounds column letter
    assertFalse(game.placePipe(1, 'Z'));

    assertEquals(0, game.getNumOfSteps());
    assertSame(p0, game.getPipeQueue().peek());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertEquals(0, game.getCellStack().getStack().size());
    assertNull(((FillableCell) game.getMap().getCell()[1][1]).getPipe());
  }

  @Test
  void placingOnOccupiedCellFailsWithoutChangingState()
  {
    assertTrue(game.placePipe(1, 'A'));
    assertFalse(game.placePipe(1, 'A'));

    assertEquals(1, game.getNumOfSteps());
    assertSame(p0, ((FillableCell) game.getMap().getCell()[1][1]).getPipe());
    assertSame(p1, game.getPipeQueue().peek());
    assertEquals(1, game.getCellStack().getStack().size());
  }

  @Test
  void skipPipeConsumesFrontRefillsQueueAndCountsStep()
  {
    game.skipPipe();

    assertEquals(1, game.getNumOfSteps());
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    assertEquals(5, queue.size());
    assertSame(p1, queue.get(0));
    assertFalse(queue.contains(p0));
  }

  @Test
  void undoRestoresMostRecentPlacementsInLifoOrder()
  {
    assertTrue(game.placePipe(1, 'A'));
    assertTrue(game.placePipe(1, 'B'));
    assertSame(p2, game.getPipeQueue().peek());
    assertEquals(2, game.getNumOfSteps());

    assertTrue(game.undoStep());

    assertNull(((FillableCell) game.getMap().getCell()[1][2]).getPipe());
    assertSame(p0, ((FillableCell) game.getMap().getCell()[1][1]).getPipe());
    assertSame(p1, game.getPipeQueue().peek());
    assertEquals(6, game.getPipeQueue().getPipeQueue().size());
    assertEquals(3, game.getNumOfSteps());

    assertTrue(game.undoStep());

    assertNull(((FillableCell) game.getMap().getCell()[1][1]).getPipe());
    assertSame(p0, game.getPipeQueue().peek());
    assertEquals(7, game.getPipeQueue().getPipeQueue().size());
    assertEquals(4, game.getNumOfSteps());

    assertFalse(game.undoStep());
    assertEquals(4, game.getNumOfSteps());
    assertEquals(7, game.getPipeQueue().getPipeQueue().size());
  }

  @Test
  void undoOnEmptyHistoryFailsAndLeavesStateUnchanged()
  {
    assertFalse(game.undoStep());

    assertEquals(0, game.getNumOfSteps());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertSame(p0, game.getPipeQueue().peek());
    assertEquals(0, game.getCellStack().getStack().size());
  }
}
