package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GameTest
{
  private static final String HORIZONTAL_MAP = "WWWWWW\nW>...<\nWWWWWW";
  private static final String UP_SOURCE_MAP = "WWWWWW\nW^...<\nWWWWWW";

  private Pa19Helper helper;

  @BeforeEach
  public void setUp()
  {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
  }

  private Game newGame(int delay, String mapRep, String... pipeReps)
  {
    Map map = helper.mapFromString(3, 6, mapRep);
    Game game = Pa19Factory.eINSTANCE.createGame();
    game.setMap(map);

    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
    for (String rep : pipeReps)
    {
      queue.getPipeQueue().add(helper.pipeFromString(rep));
    }
    while (queue.getPipeQueue().size() < queue.getMaxGenLength())
    {
      queue.getPipeQueue().add(helper.pipeFromString("HZ"));
    }
    game.setPipeQueue(queue);

    DelayBar delayBar = Pa19Factory.eINSTANCE.createDelayBar();
    delayBar.setCurrentValue(delay);
    game.setDelayBar(delayBar);

    game.setCellStack(Pa19Factory.eINSTANCE.createCellStack());
    return game;
  }

  private Pipe pipe(PipeShape shape)
  {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(shape);
    return pipe;
  }

  private FillableCell fillable(Game game, int row, int col)
  {
    return (FillableCell) game.getMap().getCell()[row][col];
  }

  private Coordinate coord(int row, int col)
  {
    Coordinate c = Pa19Factory.eINSTANCE.createCoordinate();
    c.setRow(row);
    c.setCol(col);
    return c;
  }

  private Game gameWithHorizontalPath(int delay)
  {
    Game game = newGame(delay, HORIZONTAL_MAP, "HZ", "VT", "TL", "TR", "BL");
    fillable(game, 1, 2).setPipe(pipe(PipeShape.HORIZONTAL));
    fillable(game, 1, 3).setPipe(pipe(PipeShape.HORIZONTAL));
    fillable(game, 1, 4).setPipe(pipe(PipeShape.HORIZONTAL));
    return game;
  }

  @Test
  public void placePipeSucceedsOnEmptyFillableCellAndUpdatesGameState()
  {
    Game game = newGame(2, HORIZONTAL_MAP, "HZ", "VT", "TL", "TR", "BL");
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe front = queue.get(0);
    Pipe second = queue.get(1);
    FillableCell target = fillable(game, 1, 2);

    assertTrue(game.placePipe(1, 'B'));

    assertSame(front, target.getPipe());
    assertSame(second, queue.get(0));
    assertEquals(5, queue.size());
    assertEquals(1, game.getNumOfSteps());
    assertEquals(1, game.getCellStack().getStack().size());
    assertSame(target, game.getCellStack().getStack().get(0));
    assertEquals(0, game.getCellStack().getUndoCount());
  }

  @Test
  public void placePipeMapsColumnLettersToPlayableIndices()
  {
    Game first = newGame(2, HORIZONTAL_MAP, "HZ", "VT", "TL", "TR", "BL");
    assertTrue(first.placePipe(1, 'C'));
    assertNotNull(fillable(first, 1, 3).getPipe());
    assertNull(fillable(first, 1, 2).getPipe());

    Game second = newGame(2, HORIZONTAL_MAP, "HZ", "VT", "TL", "TR", "BL");
    assertTrue(second.placePipe(1, 'D'));
    assertNotNull(fillable(second, 1, 4).getPipe());
    assertNull(fillable(second, 1, 3).getPipe());
  }

  @Test
  public void placePipeFailsOutsidePlayableAreaOrNonFillableCell()
  {
    Game game = newGame(2, HORIZONTAL_MAP, "HZ", "VT", "TL", "TR", "BL");
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe front = queue.get(0);
    int queueSize = queue.size();

    assertFalse(game.placePipe(0, 'B'));
    assertFalse(game.placePipe(2, 'B'));
    assertFalse(game.placePipe(5, 'B'));
    assertFalse(game.placePipe(1, 'A'));
    assertFalse(game.placePipe(1, 'E'));
    assertFalse(game.placePipe(1, 'F'));
    assertFalse(game.placePipe(1, '@'));
    assertFalse(game.placePipe(1, 'a'));

    assertEquals(0, game.getNumOfSteps());
    assertEquals(queueSize, queue.size());
    assertSame(front, queue.get(0));
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertEquals(0, game.getCellStack().getUndoCount());
    assertNull(fillable(game, 1, 2).getPipe());
    assertNull(fillable(game, 1, 3).getPipe());
    assertNull(fillable(game, 1, 4).getPipe());
  }

  @Test
  public void placePipeFailsWhenCellIsOccupiedAndLeavesStateUnchanged()
  {
    Game game = newGame(2, HORIZONTAL_MAP, "HZ", "VT", "TL", "TR", "BL");
    FillableCell target = fillable(game, 1, 2);

    assertTrue(game.placePipe(1, 'B'));

    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe placed = target.getPipe();
    Pipe nextFront = queue.get(0);
    int steps = game.getNumOfSteps();
    int queueSize = queue.size();
    int historySize = game.getCellStack().getStack().size();

    assertFalse(game.placePipe(1, 'B'));

    assertSame(placed, target.getPipe());
    assertSame(nextFront, queue.get(0));
    assertEquals(queueSize, queue.size());
    assertEquals(steps, game.getNumOfSteps());
    assertEquals(historySize, game.getCellStack().getStack().size());
    assertEquals(0, game.getCellStack().getUndoCount());
  }

  @Test
  public void skipPipeConsumesFrontIncrementsStepsAndRefillsQueue()
  {
    Game game = newGame(2, HORIZONTAL_MAP, "HZ", "VT", "TL", "TR", "BL");
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe front = queue.get(0);
    Pipe second = queue.get(1);

    game.skipPipe();

    assertEquals(1, game.getNumOfSteps());
    assertEquals(5, queue.size());
    assertSame(second, queue.get(0));
    assertFalse(queue.contains(front));
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertEquals(0, game.getCellStack().getUndoCount());
    assertNull(fillable(game, 1, 2).getPipe());
    assertNull(fillable(game, 1, 3).getPipe());
    assertNull(fillable(game, 1, 4).getPipe());
  }

  @Test
  public void skipPipeDoesNotModifyMapSourceOrSink()
  {
    Game game = newGame(2, HORIZONTAL_MAP, "HZ", "VT", "TL", "TR", "BL");
    Map map = game.getMap();

    game.skipPipe();

    assertFalse(map.getSourceCell().isFilled());
    assertFalse(map.getSinkCell().isFilled());
    assertTrue(map.getFilledTiles().isEmpty());
  }

  @Test
  public void undoStepRestoresPlacementAndCountsAsStep()
  {
    Game game = newGame(2, HORIZONTAL_MAP, "HZ", "VT", "TL", "TR", "BL");
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe first = queue.get(0);
    Pipe second = queue.get(1);
    FillableCell target = fillable(game, 1, 2);

    assertTrue(game.placePipe(1, 'B'));
    assertSame(second, queue.get(0));
    assertEquals(5, queue.size());

    assertTrue(game.undoStep());

    assertNull(target.getPipe());
    assertSame(first, queue.get(0));
    assertSame(second, queue.get(1));
    assertEquals(6, queue.size());
    assertEquals(1, game.getCellStack().getUndoCount());
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertEquals(2, game.getNumOfSteps());
  }

  @Test
  public void undoStepFailsWhenNoPlacementExists()
  {
    Game game = newGame(2, HORIZONTAL_MAP, "HZ", "VT", "TL", "TR", "BL");
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe front = queue.get(0);
    int size = queue.size();

    assertFalse(game.undoStep());

    assertEquals(0, game.getNumOfSteps());
    assertEquals(0, game.getCellStack().getUndoCount());
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertEquals(size, queue.size());
    assertSame(front, queue.get(0));
    assertNull(fillable(game, 1, 2).getPipe());
  }

  @Test
  public void undoStepRevertsMostRecentPlacementFirst()
  {
    Game game = newGame(2, HORIZONTAL_MAP, "HZ", "VT", "TL", "TR", "BL");
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe first = queue.get(0);
    Pipe second = queue.get(1);
    FillableCell firstCell = fillable(game, 1, 2);
    FillableCell secondCell = fillable(game, 1, 3);

    assertTrue(game.placePipe(1, 'B'));
    assertTrue(game.placePipe(1, 'C'));
    assertSame(first, firstCell.getPipe());
    assertSame(second, secondCell.getPipe());

    assertTrue(game.undoStep());

    assertNull(secondCell.getPipe());
    assertSame(first, firstCell.getPipe());
    assertSame(second, queue.get(0));
    assertEquals(3, game.getNumOfSteps());
    assertEquals(1, game.getCellStack().getUndoCount());

    assertTrue(game.undoStep());

    assertNull(firstCell.getPipe());
    assertSame(first, queue.get(0));
    assertEquals(2, game.getCellStack().getUndoCount());
    assertEquals(4, game.getNumOfSteps());
  }

  @Test
  public void updateStateCountsDownWithoutFlowWhileDelayIsPositive()
  {
    Game game = gameWithHorizontalPath(2);
    DelayBar bar = game.getDelayBar();
    Map map = game.getMap();
    Pipe p1 = fillable(game, 1, 2).getPipe();

    game.updateState();

    assertEquals(1, bar.getCurrentValue());
    assertFalse(map.getSourceCell().isFilled());
    assertFalse(p1.isFilled());
    assertTrue(map.getFilledTiles().isEmpty());
    assertNull(map.getPrevFilledDistance());
    assertFalse(game.hasLost());
  }

  @Test
  public void updateStateFillsSourceOnceDelayEnds()
  {
    Game game = gameWithHorizontalPath(2);
    DelayBar bar = game.getDelayBar();
    Map map = game.getMap();
    Pipe p1 = fillable(game, 1, 2).getPipe();

    game.updateState();
    game.updateState();

    assertEquals(0, bar.getCurrentValue());
    assertTrue(map.getSourceCell().isFilled());
    assertFalse(p1.isFilled());
    assertTrue(map.getFilledTiles().isEmpty());
    assertFalse(game.hasLost());
  }

  @Test
  public void updateStateAdvancesWaterAfterDelayAndLeavesOtherStateUnchanged()
  {
    Game game = gameWithHorizontalPath(2);
    DelayBar bar = game.getDelayBar();
    Map map = game.getMap();
    EList<Pipe> queue = game.getPipeQueue().getPipeQueue();
    Pipe queueFront = queue.get(0);
    int queueSize = queue.size();
    Pipe p1 = fillable(game, 1, 2).getPipe();
    Pipe p2 = fillable(game, 1, 3).getPipe();
    Pipe p3 = fillable(game, 1, 4).getPipe();

    game.updateState();
    game.updateState();
    game.updateState();

    assertEquals(-1, bar.getCurrentValue());
    assertTrue(map.getSourceCell().isFilled());
    assertTrue(p1.isFilled());
    assertFalse(p2.isFilled());
    assertFalse(p3.isFilled());
    assertFalse(map.getSinkCell().isFilled());
    assertEquals(1, map.getFilledTiles().size());
    assertTrue(map.getFilledTiles().contains(coord(1, 2)));
    assertEquals(Integer.valueOf(1), map.getPrevFilledDistance());
    assertEquals(0, map.getPrevFilledTiles());
    assertFalse(game.hasLost());

    for (int i = 0; i < 10; i++)
    {
      game.updateState();
    }

    assertTrue(p1.isFilled());
    assertTrue(p2.isFilled());
    assertTrue(p3.isFilled());
    assertTrue(map.getSinkCell().isFilled());
    assertEquals(0, game.getNumOfSteps());
    assertEquals(queueSize, queue.size());
    assertSame(queueFront, queue.get(0));
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertEquals(0, game.getCellStack().getUndoCount());
  }

  @Test
  public void hasWonIsTrueForConnectedPathRegardlessOfFilledState()
  {
    Game game = gameWithHorizontalPath(2);
    Pipe p1 = fillable(game, 1, 2).getPipe();
    Pipe p2 = fillable(game, 1, 3).getPipe();
    Pipe p3 = fillable(game, 1, 4).getPipe();

    assertTrue(game.hasWon());
    assertFalse(game.getMap().getSourceCell().isFilled());

    p1.setFilled(true);
    p2.setFilled(true);
    p3.setFilled(true);
    assertTrue(game.hasWon());
    assertFalse(game.getMap().getSourceCell().isFilled());
  }

  @Test
  public void hasWonIsFalseWhenPathIsMissingOrDisconnected()
  {
    Game missing = newGame(2, HORIZONTAL_MAP, "HZ", "VT", "TL", "TR", "BL");
    fillable(missing, 1, 2).setPipe(pipe(PipeShape.HORIZONTAL));
    fillable(missing, 1, 3).setPipe(pipe(PipeShape.HORIZONTAL));
    assertFalse(missing.hasWon());

    Game disconnected = newGame(2, HORIZONTAL_MAP, "HZ", "VT", "TL", "TR", "BL");
    fillable(disconnected, 1, 2).setPipe(pipe(PipeShape.HORIZONTAL));
    fillable(disconnected, 1, 3).setPipe(pipe(PipeShape.VERTICAL));
    fillable(disconnected, 1, 4).setPipe(pipe(PipeShape.HORIZONTAL));
    assertFalse(disconnected.hasWon());

    Game wrongSourceDirection = newGame(2, UP_SOURCE_MAP, "HZ", "VT", "TL", "TR", "BL");
    fillable(wrongSourceDirection, 1, 2).setPipe(pipe(PipeShape.HORIZONTAL));
    fillable(wrongSourceDirection, 1, 3).setPipe(pipe(PipeShape.HORIZONTAL));
    fillable(wrongSourceDirection, 1, 4).setPipe(pipe(PipeShape.HORIZONTAL));
    assertFalse(wrongSourceDirection.hasWon());
  }

  @Test
  public void hasLostIsFalseInitiallyAndDuringDelay()
  {
    Game game = gameWithHorizontalPath(2);

    assertFalse(game.hasLost());

    game.updateState();
    assertFalse(game.hasLost());

    game.updateState();
    assertFalse(game.hasLost());
  }

  @Test
  public void hasLostIsFalseWhenWaterFillsANewPipe()
  {
    Game game = gameWithHorizontalPath(2);
    Pipe p1 = fillable(game, 1, 2).getPipe();

    game.getMap().fillTiles(1);

    assertTrue(p1.isFilled());
    assertFalse(game.hasLost());
  }

  @Test
  public void hasLostBecomesTrueWhenActiveUpdateFillsNothing()
  {
    Game game = newGame(2, HORIZONTAL_MAP, "HZ", "VT", "TL", "TR", "BL");
    fillable(game, 1, 2).setPipe(pipe(PipeShape.VERTICAL));

    game.getMap().fillTiles(1);

    assertTrue(game.hasLost());
  }

  @Test
  public void updateStateTriggersLossAfterDelayWhenWaterCannotAdvance()
  {
    Game game = newGame(1, HORIZONTAL_MAP, "HZ", "VT", "TL", "TR", "BL");
    fillable(game, 1, 2).setPipe(pipe(PipeShape.VERTICAL));

    game.updateState();
    assertEquals(0, game.getDelayBar().getCurrentValue());
    assertTrue(game.getMap().getSourceCell().isFilled());
    assertFalse(game.hasLost());

    game.updateState();
    assertEquals(-1, game.getDelayBar().getCurrentValue());
    assertTrue(game.hasLost());
  }
}
