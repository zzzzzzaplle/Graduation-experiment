package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GameTest
{
  private Pa19Factory factory;
  private Pa19Helper helper;

  @BeforeEach
  public void setUp()
  {
    factory = Pa19Factory.eINSTANCE;
    helper = factory.createPa19Helper();
  }

  private void setInitialValue(DelayBar bar, int value) throws Exception
  {
    Field field = DelayBar.class.getDeclaredField("initialValue");
    field.setAccessible(true);
    field.setInt(bar, value);
  }

  private List<Pipe> createPipes(int count)
  {
    List<Pipe> pipes = new ArrayList<Pipe>();
    PipeShape[] shapes = PipeShape.values();
    for (int i = 0; i < count; i++)
    {
      Pipe pipe = factory.createPipe();
      pipe.setShape(shapes[i % shapes.length]);
      pipes.add(pipe);
    }
    return pipes;
  }

  private Pipe createPipe(PipeShape shape)
  {
    Pipe pipe = factory.createPipe();
    pipe.setShape(shape);
    return pipe;
  }

  private Game createGame(int rows, int cols, String rep, int delay, List<Pipe> pipes) throws Exception
  {
    Game game = factory.createGame();
    game.setMap(helper.mapFromString(rows, cols, rep));

    PipeQueue queue = factory.createPipeQueue();
    if (pipes != null)
    {
      queue.getPipeQueue().addAll(pipes);
    }
    game.setPipeQueue(queue);

    DelayBar delayBar = factory.createDelayBar();
    setInitialValue(delayBar, delay);
    delayBar.setCurrentValue(delay);
    game.setDelayBar(delayBar);

    game.setCellStack(factory.createCellStack());
    return game;
  }

  private FillableCell cellAt(Game game, int row, int col)
  {
    Cell cell = game.getMap().getCell()[row][col];
    assertTrue(cell instanceof FillableCell, "Expected fillable cell at [" + row + "][" + col + "]");
    return (FillableCell) cell;
  }

  @Test
  public void placePipeSucceedsOnEmptyFillableCellAndUpdatesState() throws Exception
  {
    List<Pipe> pipes = createPipes(5);
    Game game = createGame(3, 4, "WWWW\nW>.<\nWWWW", 0, pipes);
    Pipe front = pipes.get(0);
    Pipe next = pipes.get(1);

    boolean result = game.placePipe(1, 'B');

    assertTrue(result);
    assertEquals(1, game.getNumOfSteps());
    FillableCell cell = cellAt(game, 1, 2);
    assertSame(front, cell.getPipe());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertSame(next, game.getPipeQueue().peek());
    assertEquals(1, game.getCellStack().getStack().size());
    assertSame(cell, game.getCellStack().getStack().get(0));
  }

  @Test
  public void placePipeFailsOnWallAndLeavesStateUnchanged() throws Exception
  {
    List<Pipe> pipes = createPipes(5);
    Game game = createGame(3, 4, "WWWW\nW>.<\nWWWW", 0, pipes);
    Pipe front = pipes.get(0);

    boolean result = game.placePipe(0, 'B');

    assertFalse(result);
    assertEquals(0, game.getNumOfSteps());
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertSame(front, game.getPipeQueue().peek());
    assertNull(cellAt(game, 1, 2).getPipe());
  }

  @Test
  public void placePipeFailsOnTerminationCellAndLeavesStateUnchanged() throws Exception
  {
    List<Pipe> pipes = createPipes(5);
    Game game = createGame(3, 4, "WWWW\nW>.<\nWWWW", 0, pipes);

    boolean result = game.placePipe(1, 'A');

    assertFalse(result);
    assertEquals(0, game.getNumOfSteps());
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertSame(pipes.get(0), game.getPipeQueue().peek());
  }

  @Test
  public void placePipeFailsOnOccupiedCellAndLeavesStateUnchanged() throws Exception
  {
    List<Pipe> pipes = createPipes(5);
    Game game = createGame(3, 4, "WWWW\nW>.<\nWWWW", 0, pipes);
    Pipe first = pipes.get(0);
    assertTrue(game.placePipe(1, 'B'));
    Pipe remainingFront = game.getPipeQueue().peek();
    int queueSizeAfterFirst = game.getPipeQueue().getPipeQueue().size();

    boolean result = game.placePipe(1, 'B');

    assertFalse(result);
    assertEquals(1, game.getNumOfSteps());
    assertEquals(1, game.getCellStack().getStack().size());
    assertSame(first, cellAt(game, 1, 2).getPipe());
    assertSame(remainingFront, game.getPipeQueue().peek());
    assertEquals(queueSizeAfterFirst, game.getPipeQueue().getPipeQueue().size());
  }

  @Test
  public void placePipeFailsOnOutOfBoundsCoordinates() throws Exception
  {
    List<Pipe> pipes = createPipes(5);
    Game game = createGame(3, 4, "WWWW\nW>.<\nWWWW", 0, pipes);

    assertFalse(game.placePipe(-1, 'B'));
    assertFalse(game.placePipe(3, 'B'));
    assertFalse(game.placePipe(1, 'Z'));

    assertEquals(0, game.getNumOfSteps());
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertSame(pipes.get(0), game.getPipeQueue().peek());
  }

  @Test
  public void skipPipeDiscardsFrontPipeAndCountsStep() throws Exception
  {
    List<Pipe> pipes = createPipes(5);
    Game game = createGame(3, 4, "WWWW\nW>.<\nWWWW", 0, pipes);
    Pipe discarded = pipes.get(0);

    game.skipPipe();

    assertEquals(1, game.getNumOfSteps());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertSame(pipes.get(1), game.getPipeQueue().peek());
    for (Pipe p : game.getPipeQueue().getPipeQueue())
    {
      assertNotSame(discarded, p);
    }
  }

  @Test
  public void skipPipeOnEmptyQueueDoesNotThrowOrFillQueue() throws Exception
  {
    Game game = createGame(3, 4, "WWWW\nW>.<\nWWWW", 0, null);

    assertDoesNotThrow(game::skipPipe);

    assertTrue(game.getPipeQueue().getPipeQueue().isEmpty());
  }

  @Test
  public void undoStepRevertsMostRecentPlacement() throws Exception
  {
    List<Pipe> pipes = createPipes(5);
    Game game = createGame(3, 4, "WWWW\nW>.<\nWWWW", 0, pipes);
    FillableCell target = cellAt(game, 1, 2);
    Pipe placed = createPipe(PipeShape.HORIZONTAL);
    target.setPipe(placed);
    game.getCellStack().getStack().add(target);

    boolean result = game.undoStep();

    assertTrue(result);
    assertNull(target.getPipe());
    assertSame(placed, game.getPipeQueue().peek());
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertEquals(1, game.getNumOfSteps());
  }

  @Test
  public void undoStepFailsWhenHistoryIsEmpty() throws Exception
  {
    List<Pipe> pipes = createPipes(5);
    Game game = createGame(3, 4, "WWWW\nW>.<\nWWWW", 0, pipes);

    boolean result = game.undoStep();

    assertFalse(result);
    assertEquals(0, game.getNumOfSteps());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertSame(pipes.get(0), game.getPipeQueue().peek());
  }

  @Test
  public void placePipeThenUndoStepRestoresPipeAndCell() throws Exception
  {
    List<Pipe> pipes = createPipes(5);
    Game game = createGame(3, 4, "WWWW\nW>.<\nWWWW", 0, pipes);
    Pipe originalFront = pipes.get(0);
    assertTrue(game.placePipe(1, 'B'));

    boolean undone = game.undoStep();

    assertTrue(undone);
    assertNull(cellAt(game, 1, 2).getPipe());
    assertSame(originalFront, game.getPipeQueue().peek());
    assertEquals(2, game.getNumOfSteps());
  }

  @Test
  public void updateStateCountsDownDelayWithoutFillingWhileDelayPositive() throws Exception
  {
    Game game = createGame(3, 4, "WWWW\nW>.<\nWWWW", 3, createPipes(5));
    Pipe pipe = createPipe(PipeShape.HORIZONTAL);
    cellAt(game, 1, 2).setPipe(pipe);

    game.updateState();
    assertEquals(2, game.getDelayBar().getCurrentValue());
    assertFalse(pipe.isFilled());

    game.updateState();
    assertEquals(1, game.getDelayBar().getCurrentValue());
    assertFalse(pipe.isFilled());
    assertEquals(3, game.getDelayBar().getInitialValue());
  }

  @Test
  public void updateStateFillsConnectedPipeAfterDelayEnds() throws Exception
  {
    Game game = createGame(3, 4, "WWWW\nW>.<\nWWWW", 2, createPipes(5));
    Pipe pipe = createPipe(PipeShape.HORIZONTAL);
    cellAt(game, 1, 2).setPipe(pipe);

    for (int i = 0; i < 8 && !pipe.isFilled(); i++)
    {
      game.updateState();
    }

    assertTrue(pipe.isFilled());
    assertTrue(game.getMap().getSourceCell().isFilled());
    assertTrue(game.getDelayBar().getCurrentValue() <= 0);
  }

  @Test
  public void hasWonDelegatesToMapPathCheckWithoutModifyingState() throws Exception
  {
    Game winGame = createGame(3, 4, "WWWW\nW>.<\nWWWW", 0, createPipes(5));
    Pipe pipe = createPipe(PipeShape.HORIZONTAL);
    pipe.setFilled(false);
    cellAt(winGame, 1, 2).setPipe(pipe);

    assertTrue(winGame.hasWon());
    assertFalse(pipe.isFilled());

    Game loseGame = createGame(3, 4, "WWWW\nW>.<\nWWWW", 0, createPipes(5));
    assertFalse(loseGame.hasWon());
  }

  @Test
  public void hasLostDelegatesToMapLossDetectionWithoutModifyingState() throws Exception
  {
    Game game = createGame(3, 5, "WWWWW\nW>..<\nWWWWW", 0, createPipes(5));
    Pipe pipe = createPipe(PipeShape.HORIZONTAL);
    cellAt(game, 1, 2).setPipe(pipe);

    assertFalse(game.hasLost());

    game.getMap().fillBeginTile();
    game.getMap().fillTiles(1);
    assertFalse(game.hasLost());

    game.getMap().fillTiles(2);
    int filledCount = game.getMap().getFilledTiles().size();
    game.hasLost();

    assertTrue(game.hasLost());
    assertEquals(filledCount, game.getMap().getFilledTiles().size());
    assertTrue(pipe.isFilled());
  }
}
