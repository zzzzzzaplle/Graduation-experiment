package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class GameTest
{
  private final Pa19Factory factory = Pa19Factory.eINSTANCE;
  private final Pa19Helper helper = factory.createPa19Helper();

  private Coordinate coord(int row, int col)
  {
    Coordinate c = factory.createCoordinate();
    c.setRow(row);
    c.setCol(col);
    return c;
  }

  private Pipe pipe(PipeShape shape)
  {
    Pipe p = factory.createPipe();
    p.setShape(shape);
    p.setFilled(false);
    return p;
  }

  private Cell[][] gridWithWallsAndFillable(int rows, int cols)
  {
    Cell[][] cells = new Cell[rows][cols];
    for (int r = 0; r < rows; r++)
    {
      for (int c = 0; c < cols; c++)
      {
        if (r == 0 || r == rows - 1 || c == 0 || c == cols - 1)
        {
          cells[r][c] = helper.createWall(coord(r, c));
        }
        else
        {
          cells[r][c] = helper.createFillableCell(coord(r, c), null);
        }
      }
    }
    return cells;
  }

  private Game buildGame(int rows, int cols, int delay, Cell[][] cells, List<Pipe> pipes)
  {
    Map map = factory.createMap();
    map.setRows(rows);
    map.setCols(cols);
    map.setCell(cells);
    for (int r = 0; r < rows; r++)
    {
      for (int c = 0; c < cols; c++)
      {
        if (cells[r][c] instanceof TerminationCell)
        {
          TerminationCell tc = (TerminationCell) cells[r][c];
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

    PipeQueue queue = factory.createPipeQueue();
    if (pipes != null)
    {
      queue.getPipeQueue().addAll(pipes);
    }

    DelayBar delayBar = factory.createDelayBar();
    delayBar.setCurrentValue(delay);

    Game game = factory.createGame();
    game.setMap(map);
    game.setPipeQueue(queue);
    game.setDelayBar(delayBar);
    game.setCellStack(factory.createCellStack());
    return game;
  }

  private List<Pipe> fivePipes()
  {
    List<Pipe> pipes = new ArrayList<>();
    pipes.add(pipe(PipeShape.HORIZONTAL));
    pipes.add(pipe(PipeShape.VERTICAL));
    pipes.add(pipe(PipeShape.TOP_LEFT));
    pipes.add(pipe(PipeShape.TOP_RIGHT));
    pipes.add(pipe(PipeShape.BOTTOM_LEFT));
    return pipes;
  }

  @Test
  void placePipeSucceedsAndUpdatesGameState()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 3);
    List<Pipe> pipes = fivePipes();
    Game game = buildGame(3, 3, 5, cells, pipes);
    Pipe firstPipe = pipes.get(0);
    Pipe secondPipe = pipes.get(1);
    FillableCell target = (FillableCell) cells[1][1];

    boolean placed = game.placePipe(1, 'A');

    assertTrue(placed);
    assertSame(firstPipe, target.getPipe());
    assertEquals(1, game.getNumOfSteps());
    PipeQueue queue = game.getPipeQueue();
    assertEquals(queue.getMaxGenLength(), queue.getPipeQueue().size());
    assertSame(secondPipe, queue.peek());
    assertFalse(queue.getPipeQueue().contains(firstPipe));
    CellStack stack = game.getCellStack();
    assertEquals(1, stack.getStack().size());
    assertSame(target, stack.getStack().get(0));
  }

  @Test
  void placePipeFailsOnWallAndLeavesStateUnchanged()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 3);
    List<Pipe> pipes = fivePipes();
    Game game = buildGame(3, 3, 5, cells, pipes);
    Pipe frontBefore = game.getPipeQueue().peek();
    int queueSizeBefore = game.getPipeQueue().getPipeQueue().size();

    boolean placed = game.placePipe(1, 'B');

    assertFalse(placed);
    assertEquals(0, game.getNumOfSteps());
    assertSame(frontBefore, game.getPipeQueue().peek());
    assertEquals(queueSizeBefore, game.getPipeQueue().getPipeQueue().size());
    assertTrue(game.getCellStack().getStack().isEmpty());
  }

  @Test
  void placePipeFailsOutsidePlayableAreaAndLeavesStateUnchanged()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 3);
    List<Pipe> pipes = fivePipes();
    Game game = buildGame(3, 3, 5, cells, pipes);
    Pipe frontBefore = game.getPipeQueue().peek();

    assertFalse(game.placePipe(0, 'A'));
    assertFalse(game.placePipe(2, 'A'));
    assertFalse(game.placePipe(1, '0'));

    assertEquals(0, game.getNumOfSteps());
    assertSame(frontBefore, game.getPipeQueue().peek());
    assertTrue(game.getCellStack().getStack().isEmpty());
  }

  @Test
  void placePipeFailsOnOccupiedCellWithoutChanges()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 3);
    List<Pipe> pipes = fivePipes();
    Game game = buildGame(3, 3, 5, cells, pipes);
    FillableCell target = (FillableCell) cells[1][1];

    assertTrue(game.placePipe(1, 'A'));
    Pipe occupiedPipe = target.getPipe();
    Pipe frontBeforeSecond = game.getPipeQueue().peek();
    int queueSizeBeforeSecond = game.getPipeQueue().getPipeQueue().size();

    assertFalse(game.placePipe(1, 'A'));

    assertSame(occupiedPipe, target.getPipe());
    assertEquals(1, game.getNumOfSteps());
    assertSame(frontBeforeSecond, game.getPipeQueue().peek());
    assertEquals(queueSizeBeforeSecond, game.getPipeQueue().getPipeQueue().size());
    assertEquals(1, game.getCellStack().getStack().size());
  }

  @Test
  void skipPipeConsumesFrontAndCountsStep()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 3);
    List<Pipe> pipes = fivePipes();
    Game game = buildGame(3, 3, 5, cells, pipes);
    Pipe first = pipes.get(0);
    Pipe second = pipes.get(1);

    game.skipPipe();

    assertEquals(1, game.getNumOfSteps());
    PipeQueue queue = game.getPipeQueue();
    assertEquals(queue.getMaxGenLength(), queue.getPipeQueue().size());
    assertSame(second, queue.peek());
    assertFalse(queue.getPipeQueue().contains(first));
  }

  @Test
  void undoStepWithEmptyHistoryReturnsFalseAndChangesNothing()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 3);
    List<Pipe> pipes = fivePipes();
    Game game = buildGame(3, 3, 5, cells, pipes);
    Pipe frontBefore = game.getPipeQueue().peek();
    int queueSizeBefore = game.getPipeQueue().getPipeQueue().size();

    assertFalse(game.undoStep());

    assertEquals(0, game.getNumOfSteps());
    assertSame(frontBefore, game.getPipeQueue().peek());
    assertEquals(queueSizeBefore, game.getPipeQueue().getPipeQueue().size());
    assertNull(((FillableCell) cells[1][1]).getPipe());
  }

  @Test
  void undoStepRevertsLastPlacementAndCountsStep()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 3);
    List<Pipe> pipes = fivePipes();
    Game game = buildGame(3, 3, 5, cells, pipes);
    FillableCell target = (FillableCell) cells[1][1];
    Pipe placedPipe = pipes.get(0);
    assertTrue(game.placePipe(1, 'A'));
    int queueSizeBeforeUndo = game.getPipeQueue().getPipeQueue().size();

    boolean undone = game.undoStep();

    assertTrue(undone);
    assertNull(target.getPipe());
    assertEquals(2, game.getNumOfSteps());
    assertSame(placedPipe, game.getPipeQueue().peek());
    assertEquals(queueSizeBeforeUndo + 1, game.getPipeQueue().getPipeQueue().size());
    assertTrue(game.getCellStack().getStack().isEmpty());
  }

  @Test
  void updateStateCountsDownDelayAndDelaysWaterFlow()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 3);
    TerminationCell source = helper.createTerminationCell(coord(1, 1), TerminationType.SOURCE, Direction.UP);
    cells[1][1] = source;
    Game game = buildGame(3, 3, 2, cells, fivePipes());

    game.updateState();
    assertEquals(1, game.getDelayBar().getCurrentValue());
    assertFalse(source.isFilled());

    game.updateState();
    assertEquals(0, game.getDelayBar().getCurrentValue());
    assertFalse(source.isFilled());
  }

  @Test
  void updateStateAdvancesWaterFlowOnceDistancePositive()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 3);
    TerminationCell source = helper.createTerminationCell(coord(1, 1), TerminationType.SOURCE, Direction.UP);
    cells[1][1] = source;
    Game game = buildGame(3, 3, 1, cells, fivePipes());

    game.updateState();
    assertEquals(0, game.getDelayBar().getCurrentValue());
    assertFalse(source.isFilled());

    game.updateState();
    assertEquals(-1, game.getDelayBar().getCurrentValue());
    assertTrue(source.isFilled());
  }

  private Game pathGame(boolean connected)
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 5);
    cells[1][1] = helper.createTerminationCell(coord(1, 1), TerminationType.SOURCE, Direction.RIGHT);
    cells[1][4] = helper.createTerminationCell(coord(1, 4), TerminationType.SINK, Direction.LEFT);
    cells[1][2] = helper.createFillableCell(coord(1, 2), pipe(PipeShape.HORIZONTAL));
    if (connected)
    {
      cells[1][3] = helper.createFillableCell(coord(1, 3), pipe(PipeShape.HORIZONTAL));
    }
    return buildGame(3, 5, 5, cells, fivePipes());
  }

  @Test
  void hasWonIsTrueWhenConnectedPathExists()
  {
    assertTrue(pathGame(true).hasWon());
  }

  @Test
  void hasWonIsFalseWhenPathIsBroken()
  {
    assertFalse(pathGame(false).hasWon());
  }

  @Test
  void hasLostIsFalseInitiallyAndTrueAfterFailedWaterAdvance()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 3);
    cells[1][1] = helper.createTerminationCell(coord(1, 1), TerminationType.SOURCE, Direction.UP);
    Game game = buildGame(3, 3, 5, cells, fivePipes());

    assertFalse(game.hasLost());

    game.getMap().fillTiles(1);
    game.getMap().fillTiles(2);

    assertTrue(game.hasLost());
  }
}
