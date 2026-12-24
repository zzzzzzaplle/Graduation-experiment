package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameTest
{
  private Pa19Helper helper;

  private static final String PLACEMENT_MAP =
      "WWWvW\n" +
      "W...W\n" +
      "W...W\n" +
      "W>..W\n" +
      "WWWWW";

  private static final String PATH_MAP =
      "WWvWW\n" +
      "W>..W\n" +
      "W...W\n" +
      "W...W\n" +
      "WWWWW";

  private static final String LONG_MAP =
      "WWWWvWW\n" +
      "W>....W\n" +
      "W.....W\n" +
      "W.....W\n" +
      "WWWWWWW";

  @BeforeEach
  void setUp()
  {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
  }

  private Game newGame(int rows, int cols, int delay, String cellsRep)
  {
    EList<Pipe> pipes = new BasicEList<Pipe>();
    pipes.add(helper.pipeFromString("HZ"));
    pipes.add(helper.pipeFromString("VT"));
    pipes.add(helper.pipeFromString("TL"));
    pipes.add(helper.pipeFromString("TR"));
    pipes.add(helper.pipeFromString("BL"));

    Game game = helper.gameFromString(rows, cols, delay, cellsRep, pipes);
    wireTerminationCells(game.getMap());
    return game;
  }

  private void wireTerminationCells(Map map)
  {
    for (int r = 0; r < map.getRows(); r++)
    {
      for (int c = 0; c < map.getCols(); c++)
      {
        Cell cell = map.getCell()[r][c];
        if (cell instanceof TerminationCell)
        {
          TerminationCell tc = (TerminationCell) cell;
          if (tc.getType() == TerminationType.SOURCE)
          {
            map.setSourceCell(tc);
          }
          else if (tc.getType() == TerminationType.SINK)
          {
            map.setSinkCell(tc);
          }
        }
      }
    }
  }

  private Pipe pipe(PipeShape shape)
  {
    Pipe p = Pa19Factory.eINSTANCE.createPipe();
    p.setShape(shape);
    return p;
  }

  private void placeLongPath(Map map)
  {
    assertTrue(map.tryPlacePipe(1, 2, pipe(PipeShape.HORIZONTAL)));
    assertTrue(map.tryPlacePipe(1, 3, pipe(PipeShape.HORIZONTAL)));
    assertTrue(map.tryPlacePipe(1, 4, pipe(PipeShape.TOP_LEFT)));
  }

  private Pipe pipeAt(Map map, int row, int col)
  {
    return ((FillableCell) map.getCell()[row][col]).getPipe();
  }

  @Test
  void placePipe_validCell_placesFrontPipeConsumesQueueRecordsHistoryAndIncrementsSteps()
  {
    Game game = newGame(5, 5, 2, PLACEMENT_MAP);
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe first = queue.get(0);
    Pipe second = queue.get(1);

    boolean result = game.placePipe(1, 'A');

    assertTrue(result);
    Cell target = game.getMap().getCell()[1][1];
    assertTrue(target instanceof FillableCell);
    assertSame(first, ((FillableCell) target).getPipe());
    assertSame(second, game.getPipeQueue().peek());
    assertEquals(game.getPipeQueue().getMaxGenLength(), queue.size());
    assertFalse(queue.contains(first));
    assertEquals(1, game.getNumOfSteps());
    assertEquals(1, game.getCellStack().getStack().size());
    assertSame(target, game.getCellStack().getStack().get(0));
    assertEquals(0, game.getCellStack().getUndoCount());
  }

  @Test
  void placePipe_multipleSuccesses_advanceQueueAndHistory()
  {
    Game game = newGame(5, 5, 2, PLACEMENT_MAP);
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe p0 = queue.get(0);
    Pipe p1 = queue.get(1);
    Pipe p2 = queue.get(2);

    assertTrue(game.placePipe(1, 'A'));
    assertTrue(game.placePipe(1, 'B'));

    assertSame(p0, pipeAt(game.getMap(), 1, 1));
    assertSame(p1, pipeAt(game.getMap(), 1, 2));
    assertSame(p2, game.getPipeQueue().peek());
    assertEquals(2, game.getNumOfSteps());
    assertEquals(2, game.getCellStack().getStack().size());
    assertEquals(0, game.getCellStack().getUndoCount());
  }

  @Test
  void placePipe_invalidCoordinatesOrNonFillableCells_failWithoutChangingState()
  {
    Game game = newGame(5, 5, 2, PLACEMENT_MAP);
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe front = queue.get(0);
    List<Pipe> snapshot = new ArrayList<Pipe>(queue);

    assertFalse(game.placePipe(0, 'A'));
    assertFalse(game.placePipe(4, 'A'));
    assertFalse(game.placePipe(1, 'D'));
    assertFalse(game.placePipe(-1, 'A'));
    assertFalse(game.placePipe(5, 'A'));
    assertFalse(game.placePipe(3, 'A'));
    assertFalse(game.placePipe(0, 'C'));

    assertEquals(0, game.getNumOfSteps());
    assertEquals(0, game.getCellStack().getStack().size());
    assertEquals(0, game.getCellStack().getUndoCount());
    assertSame(front, game.getPipeQueue().peek());
    assertEquals(snapshot, new ArrayList<Pipe>(queue));
    assertNull(pipeAt(game.getMap(), 1, 1));
  }

  @Test
  void placePipe_occupiedCell_failsWithoutChangingState()
  {
    Game game = newGame(5, 5, 2, PLACEMENT_MAP);
    assertTrue(game.placePipe(1, 'A'));
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe front = game.getPipeQueue().peek();
    Pipe placed = pipeAt(game.getMap(), 1, 1);
    List<Pipe> snapshot = new ArrayList<Pipe>(queue);
    int steps = game.getNumOfSteps();
    int stackSize = game.getCellStack().getStack().size();

    assertFalse(game.placePipe(1, 'A'));

    assertSame(placed, pipeAt(game.getMap(), 1, 1));
    assertSame(front, game.getPipeQueue().peek());
    assertEquals(snapshot, new ArrayList<Pipe>(queue));
    assertEquals(steps, game.getNumOfSteps());
    assertEquals(stackSize, game.getCellStack().getStack().size());
    assertEquals(0, game.getCellStack().getUndoCount());
  }

  @Test
  void skipPipe_removesFrontRefillsQueueAndIncrementsSteps()
  {
    Game game = newGame(5, 5, 2, PLACEMENT_MAP);
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe first = queue.get(0);
    Pipe second = queue.get(1);
    Pipe third = queue.get(2);

    game.skipPipe();

    assertEquals(1, game.getNumOfSteps());
    assertEquals(game.getPipeQueue().getMaxGenLength(), queue.size());
    assertSame(second, game.getPipeQueue().peek());
    assertFalse(queue.contains(first));
    assertNull(pipeAt(game.getMap(), 1, 1));
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertEquals(0, game.getCellStack().getUndoCount());

    game.skipPipe();

    assertEquals(2, game.getNumOfSteps());
    assertSame(third, game.getPipeQueue().peek());
  }

  @Test
  void undoStep_withEmptyHistory_returnsFalseAndLeavesStateUnchanged()
  {
    Game game = newGame(5, 5, 2, PLACEMENT_MAP);
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe front = game.getPipeQueue().peek();
    List<Pipe> snapshot = new ArrayList<Pipe>(queue);

    assertFalse(game.undoStep());

    assertEquals(0, game.getNumOfSteps());
    assertEquals(0, game.getCellStack().getUndoCount());
    assertSame(front, game.getPipeQueue().peek());
    assertEquals(snapshot, new ArrayList<Pipe>(queue));
    assertNull(pipeAt(game.getMap(), 1, 1));
  }

  @Test
  void undoStep_afterPlacement_restoresPipeToBoardQueueAndIncrementsCounters()
  {
    Game game = newGame(5, 5, 2, PLACEMENT_MAP);
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe placed = queue.get(0);
    assertTrue(game.placePipe(1, 'A'));
    Cell target = game.getMap().getCell()[1][1];

    assertTrue(game.undoStep());

    assertNull(((FillableCell) target).getPipe());
    assertSame(placed, game.getPipeQueue().peek());
    assertEquals(6, game.getPipeQueue().getPipeQueue().size());
    assertEquals(2, game.getNumOfSteps());
    assertEquals(1, game.getCellStack().getUndoCount());
    assertTrue(game.getCellStack().getStack().isEmpty());
  }

  @Test
  void undoStep_multiplePlacements_revertsInLifoOrder()
  {
    Game game = newGame(5, 5, 2, PLACEMENT_MAP);
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe p0 = queue.get(0);
    Pipe p1 = queue.get(1);

    assertTrue(game.placePipe(1, 'A'));
    assertTrue(game.placePipe(1, 'B'));
    assertEquals(2, game.getNumOfSteps());

    assertTrue(game.undoStep());
    assertNull(pipeAt(game.getMap(), 1, 2));
    assertSame(p1, pipeAt(game.getMap(), 1, 1));
    assertSame(p1, game.getPipeQueue().peek());
    assertEquals(1, game.getCellStack().getUndoCount());
    assertEquals(1, game.getCellStack().getStack().size());
    assertEquals(3, game.getNumOfSteps());

    assertTrue(game.undoStep());
    assertNull(pipeAt(game.getMap(), 1, 1));
    assertSame(p0, game.getPipeQueue().peek());
    assertEquals(2, game.getCellStack().getUndoCount());
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertEquals(4, game.getNumOfSteps());

    assertFalse(game.undoStep());
    assertEquals(4, game.getNumOfSteps());
    assertEquals(2, game.getCellStack().getUndoCount());
  }

  @Test
  void updateState_duringDelay_countsDownWithoutStartingWaterFlow()
  {
    Game game = newGame(5, 7, 3, LONG_MAP);
    Map map = game.getMap();
    placeLongPath(map);
    Pipe p1 = pipeAt(map, 1, 2);
    Pipe p2 = pipeAt(map, 1, 3);
    Pipe p3 = pipeAt(map, 1, 4);
    DelayBar delayBar = game.getDelayBar();
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe front = game.getPipeQueue().peek();
    List<Pipe> snapshot = new ArrayList<Pipe>(queue);

    assertEquals(3, delayBar.getCurrentValue());
    assertEquals(0, delayBar.distance());

    game.updateState();

    assertEquals(2, delayBar.getCurrentValue());
    assertEquals(0, delayBar.distance());
    assertFalse(map.getSourceCell().isFilled());
    assertFalse(p1.isFilled());
    assertFalse(p2.isFilled());
    assertFalse(p3.isFilled());
    assertTrue(map.getFilledTiles().isEmpty());
    assertSame(front, game.getPipeQueue().peek());
    assertEquals(snapshot, new ArrayList<Pipe>(queue));
    assertEquals(0, game.getNumOfSteps());
    assertTrue(game.getCellStack().getStack().isEmpty());
  }

  @Test
  void updateState_afterDelayEnds_fillsSourceAndStartsWaterFlow()
  {
    Game game = newGame(5, 7, 0, LONG_MAP);
    Map map = game.getMap();
    placeLongPath(map);
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe front = game.getPipeQueue().peek();
    List<Pipe> snapshot = new ArrayList<Pipe>(queue);

    game.updateState();

    assertEquals(-1, game.getDelayBar().getCurrentValue());
    assertTrue(game.getDelayBar().distance() > 0);
    assertTrue(map.getSourceCell().isFilled());
    assertTrue(pipeAt(map, 1, 2).isFilled());
    assertSame(front, game.getPipeQueue().peek());
    assertEquals(snapshot, new ArrayList<Pipe>(queue));
    assertEquals(0, game.getNumOfSteps());
    assertTrue(game.getCellStack().getStack().isEmpty());
  }

  @Test
  void updateState_repeatedUpdates_eventuallyFillPathAndThenReportLoss()
  {
    Game game = newGame(5, 7, 0, LONG_MAP);
    Map map = game.getMap();
    placeLongPath(map);

    for (int i = 0; i < 10; i++)
    {
      game.updateState();
    }

    assertTrue(map.getSourceCell().isFilled());
    assertTrue(pipeAt(map, 1, 2).isFilled());
    assertTrue(pipeAt(map, 1, 3).isFilled());
    assertTrue(pipeAt(map, 1, 4).isFilled());
    assertTrue(map.getSinkCell().isFilled());

    game.updateState();

    assertTrue(game.hasLost());
    assertEquals(0, game.getNumOfSteps());
  }

  @Test
  void hasWon_reflectsStructuralPathAndDoesNotModifyState()
  {
    Game game = newGame(5, 5, 2, PATH_MAP);
    Map map = game.getMap();
    assertFalse(game.hasWon());

    Pipe p = pipe(PipeShape.TOP_LEFT);
    assertTrue(map.tryPlacePipe(1, 2, p));
    p.setFilled(true);

    assertTrue(game.hasWon());
    assertTrue(p.isFilled());
    assertFalse(map.getSourceCell().isFilled());
    assertFalse(map.getSinkCell().isFilled());
    assertEquals(0, game.getNumOfSteps());

    p.setFilled(false);
    assertTrue(game.hasWon());
    assertFalse(p.isFilled());

    Game broken = newGame(5, 5, 2, PATH_MAP);
    assertTrue(broken.getMap().tryPlacePipe(1, 2, pipe(PipeShape.HORIZONTAL)));
    assertFalse(broken.hasWon());
  }

  @Test
  void hasLost_reflectsMapLossConditionWithoutChangingGameState()
  {
    Game game = newGame(5, 5, 2, PATH_MAP);
    Map map = game.getMap();
    assertFalse(game.hasLost());

    assertTrue(map.tryPlacePipe(1, 2, pipe(PipeShape.TOP_LEFT)));
    map.fillTiles(1);
    assertFalse(game.hasLost());

    map.fillTiles(1);
    assertTrue(game.hasLost());
    assertEquals(0, game.getNumOfSteps());
    assertEquals(2, game.getDelayBar().getCurrentValue());
    assertTrue(game.getCellStack().getStack().isEmpty());
  }
}
