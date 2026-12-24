package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class GameTest
{
  private static Game gameWithFivePipes(final int delay)
  {
    return Pa19TestSupport.straightGame(delay,
        Pa19TestSupport.pipe("HZ"),
        Pa19TestSupport.pipe("VT"),
        Pa19TestSupport.pipe("TL"),
        Pa19TestSupport.pipe("TR"),
        Pa19TestSupport.pipe("CR"));
  }

  @Test
  void placePipe_validCellPlacesFrontPipeConsumesItAndCountsStep()
  {
    Pipe p0 = Pa19TestSupport.pipe("HZ");
    Pipe p1 = Pa19TestSupport.pipe("VT");
    Pipe p2 = Pa19TestSupport.pipe("TL");
    Pipe p3 = Pa19TestSupport.pipe("TR");
    Pipe p4 = Pa19TestSupport.pipe("CR");
    Game game = Pa19TestSupport.straightGame(0, p0, p1, p2, p3, p4);

    assertTrue(game.placePipe(1, 'B'));

    FillableCell target = Pa19TestSupport.fillable(game.getMap(), 1, 2);
    assertSame(p0, target.getPipe());
    assertEquals(1, game.getNumOfSteps());
    assertEquals(1, game.getCellStack().getStack().size());
    assertSame(target, game.getCellStack().getStack().get(0));
    assertEquals(0, game.getCellStack().getUndoCount());

    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    assertEquals(game.getPipeQueue().getMaxGenLength(), queue.size());
    assertSame(p1, queue.get(0));
    assertSame(p2, queue.get(1));
    assertEquals(5, game.getPipeQueue().getMaxGenLength());
  }

  @Test
  void placePipe_invalidTargetsFailWithoutChangingState()
  {
    Pipe p0 = Pa19TestSupport.pipe("HZ");
    Pipe p1 = Pa19TestSupport.pipe("VT");
    Game game = Pa19TestSupport.straightGame(0, p0, p1);
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    int initialQueueSize = queue.size();
    int initialSteps = game.getNumOfSteps();

    assertFalse(game.placePipe(0, 'B'));
    assertFalse(game.placePipe(2, 'B'));
    assertFalse(game.placePipe(-1, 'B'));
    assertFalse(game.placePipe(1, 'F'));
    assertFalse(game.placePipe(1, 'Z'));
    assertFalse(game.placePipe(1, 'A'));

    assertEquals(initialSteps, game.getNumOfSteps());
    assertEquals(initialQueueSize, queue.size());
    assertSame(p0, queue.get(0));
    assertEquals(0, game.getCellStack().getStack().size());
    assertNull(Pa19TestSupport.fillable(game.getMap(), 1, 2).getPipe());
  }

  @Test
  void placePipe_occupiedCellFailsAndLeavesExistingPlacement()
  {
    Pipe p0 = Pa19TestSupport.pipe("HZ");
    Pipe p1 = Pa19TestSupport.pipe("VT");
    Pipe p2 = Pa19TestSupport.pipe("TL");
    Game game = Pa19TestSupport.straightGame(0, p0, p1, p2);
    assertTrue(game.placePipe(1, 'B'));

    assertFalse(game.placePipe(1, 'B'));

    assertSame(p0, Pa19TestSupport.fillable(game.getMap(), 1, 2).getPipe());
    assertEquals(1, game.getNumOfSteps());
    assertEquals(1, game.getCellStack().getStack().size());
    assertSame(p1, game.getPipeQueue().getPipeQueue().get(0));
  }

  @Test
  void placePipe_withNoPipeAvailableFailsWithoutChangingState()
  {
    Game game = gameWithFivePipes(0);
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    queue.clear();

    assertFalse(game.placePipe(1, 'B'));

    assertTrue(queue.isEmpty());
    assertEquals(0, game.getNumOfSteps());
    assertEquals(0, game.getCellStack().getStack().size());
    assertNull(Pa19TestSupport.fillable(game.getMap(), 1, 2).getPipe());
  }

  @Test
  void skipPipe_removesFrontRefillsQueueAndCountsStepWithoutTouchingBoardOrHistory()
  {
    Pipe p0 = Pa19TestSupport.pipe("HZ");
    Pipe p1 = Pa19TestSupport.pipe("VT");
    Pipe p2 = Pa19TestSupport.pipe("TL");
    Pipe p3 = Pa19TestSupport.pipe("TR");
    Pipe p4 = Pa19TestSupport.pipe("CR");
    Game game = Pa19TestSupport.straightGame(0, p0, p1, p2, p3, p4);

    game.skipPipe();

    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    assertEquals(game.getPipeQueue().getMaxGenLength(), queue.size());
    assertSame(p1, queue.get(0));
    assertSame(p2, queue.get(1));
    assertSame(p3, queue.get(2));
    assertSame(p4, queue.get(3));
    assertNotNull(queue.get(4));
    assertNotSame(p0, queue.get(4));
    assertEquals(1, game.getNumOfSteps());
    assertEquals(0, game.getCellStack().getStack().size());
    assertNull(Pa19TestSupport.fillable(game.getMap(), 1, 2).getPipe());
  }

  @Test
  void skipPipe_withEmptyQueueLeavesStateUnchanged()
  {
    Game game = gameWithFivePipes(0);
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    queue.clear();

    game.skipPipe();

    assertTrue(queue.isEmpty());
    assertEquals(0, game.getNumOfSteps());
    assertEquals(0, game.getCellStack().getStack().size());
  }

  @Test
  void undoStep_withNothingToUndoReturnsFalseAndLeavesStateUnchanged()
  {
    GameObjectHolder holder = new GameObjectHolder();
    Game game = holder.game;
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();

    assertFalse(game.undoStep());

    assertEquals(0, game.getNumOfSteps());
    assertEquals(0, game.getCellStack().getUndoCount());
    assertEquals(0, game.getCellStack().getStack().size());
    assertEquals(5, queue.size());
    assertSame(holder.p0, queue.get(0));
  }

  @Test
  void undoStep_revertsMostRecentPlacementAndCountsStepAndUndo()
  {
    Pipe p0 = Pa19TestSupport.pipe("HZ");
    Pipe p1 = Pa19TestSupport.pipe("VT");
    Pipe p2 = Pa19TestSupport.pipe("TL");
    Game game = Pa19TestSupport.straightGame(0, p0, p1, p2);
    assertTrue(game.placePipe(1, 'B'));

    assertTrue(game.undoStep());

    assertNull(Pa19TestSupport.fillable(game.getMap(), 1, 2).getPipe());
    assertEquals('.', Pa19TestSupport.fillable(game.getMap(), 1, 2).toSingleChar());
    assertSame(p0, game.getPipeQueue().getPipeQueue().get(0));
    assertEquals(0, game.getCellStack().getStack().size());
    assertEquals(1, game.getCellStack().getUndoCount());
    assertEquals(2, game.getNumOfSteps());

    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    int queueSizeAfterUndo = queue.size();
    assertFalse(game.undoStep());
    assertEquals(2, game.getNumOfSteps());
    assertEquals(1, game.getCellStack().getUndoCount());
    assertSame(p0, queue.get(0));
    assertEquals(queueSizeAfterUndo, queue.size());
  }

  @Test
  void undoStep_undoesPlacementsInLifoOrder()
  {
    Pipe p0 = Pa19TestSupport.pipe("HZ");
    Pipe p1 = Pa19TestSupport.pipe("VT");
    Pipe p2 = Pa19TestSupport.pipe("TL");
    Pipe p3 = Pa19TestSupport.pipe("TR");
    Game game = Pa19TestSupport.straightGame(0, p0, p1, p2, p3);
    assertTrue(game.placePipe(1, 'B'));
    assertTrue(game.placePipe(1, 'C'));

    assertTrue(game.undoStep());

    FillableCell cellB = Pa19TestSupport.fillable(game.getMap(), 1, 2);
    FillableCell cellC = Pa19TestSupport.fillable(game.getMap(), 1, 3);
    assertSame(p0, cellB.getPipe());
    assertNull(cellC.getPipe());
    assertSame(p1, game.getPipeQueue().getPipeQueue().get(0));
    assertEquals(1, game.getCellStack().getStack().size());
    assertSame(cellB, game.getCellStack().getStack().get(0));
    assertEquals(1, game.getCellStack().getUndoCount());
    assertEquals(3, game.getNumOfSteps());

    assertTrue(game.undoStep());

    assertNull(cellB.getPipe());
    assertNull(cellC.getPipe());
    assertSame(p0, game.getPipeQueue().getPipeQueue().get(0));
    assertEquals(0, game.getCellStack().getStack().size());
    assertEquals(2, game.getCellStack().getUndoCount());
    assertEquals(4, game.getNumOfSteps());
  }

  @Test
  void updateState_countsDownDelayBeforeAllowingWaterFlow()
  {
    Game game = Pa19TestSupport.straightGame(1);
    Map map = game.getMap();
    Pipe p2 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    Pipe p3 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    assertTrue(map.tryPlacePipe(1, 2, p2));
    assertTrue(map.tryPlacePipe(1, 3, p3));
    game.setNumOfSteps(7);

    game.updateState();

    assertEquals(0, game.getDelayBar().getCurrentValue());
    assertFalse(map.getSourceCell().isFilled());
    assertFalse(p2.isFilled());
    assertFalse(p3.isFilled());
    assertEquals(7, game.getNumOfSteps());

    game.updateState();

    assertEquals(-1, game.getDelayBar().getCurrentValue());
    assertTrue(map.getSourceCell().isFilled());
    assertTrue(p2.isFilled());
    assertFalse(p3.isFilled());
    assertEquals(7, game.getNumOfSteps());

    game.updateState();

    assertEquals(-2, game.getDelayBar().getCurrentValue());
    assertTrue(p2.isFilled());
    assertTrue(p3.isFilled());
    assertEquals(7, game.getNumOfSteps());
  }

  @Test
  void updateState_withZeroDelayStartsFlowOnFirstUpdate()
  {
    Game game = Pa19TestSupport.straightGame(0);
    Map map = game.getMap();
    Pipe p2 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    assertTrue(map.tryPlacePipe(1, 2, p2));

    assertFalse(map.getSourceCell().isFilled());
    game.updateState();

    assertEquals(-1, game.getDelayBar().getCurrentValue());
    assertTrue(map.getSourceCell().isFilled());
    assertTrue(p2.isFilled());
    assertEquals(0, game.getNumOfSteps());
  }

  @Test
  void hasWon_delegatesToMapPathCheckWithoutModifyingState()
  {
    Game game = Pa19TestSupport.straightGame(0);
    Map map = game.getMap();
    assertFalse(game.hasWon());

    Pipe p2 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    Pipe p3 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    Pipe p4 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    Pipe p5 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    assertTrue(map.tryPlacePipe(1, 2, p2));
    assertTrue(map.tryPlacePipe(1, 3, p3));
    assertTrue(map.tryPlacePipe(1, 4, p4));
    assertTrue(map.tryPlacePipe(1, 5, p5));
    p4.setFilled(true);

    assertTrue(game.hasWon());

    assertFalse(map.getSourceCell().isFilled());
    assertFalse(p2.isFilled());
    assertFalse(p3.isFilled());
    assertTrue(p4.isFilled());
    assertFalse(p5.isFilled());
    assertTrue(map.getFilledTiles().isEmpty());

    map.undo(Pa19TestSupport.coord(1, 5));
    assertFalse(game.hasWon());
  }

  @Test
  void hasLost_isFalseInitiallyThenReflectsAdvancingFlowResult()
  {
    Game game = Pa19TestSupport.straightGame(0);
    Map map = game.getMap();
    Pipe beforeGap = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    Pipe afterGap = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    assertTrue(map.tryPlacePipe(1, 2, beforeGap));
    assertTrue(map.tryPlacePipe(1, 4, afterGap));

    assertFalse(game.hasLost());

    game.updateState();
    assertTrue(beforeGap.isFilled());
    assertFalse(afterGap.isFilled());
    assertFalse(game.hasLost());

    game.updateState();
    assertFalse(afterGap.isFilled());
    assertTrue(game.hasLost());
    assertEquals(0, game.getNumOfSteps());
  }

  private static final class GameObjectHolder
  {
    private final Pipe p0 = Pa19TestSupport.pipe("HZ");
    private final Pipe p1 = Pa19TestSupport.pipe("VT");
    private final Pipe p2 = Pa19TestSupport.pipe("TL");
    private final Pipe p3 = Pa19TestSupport.pipe("TR");
    private final Pipe p4 = Pa19TestSupport.pipe("CR");
    private final Game game = Pa19TestSupport.straightGame(0, p0, p1, p2, p3, p4);
  }
}
