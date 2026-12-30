package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.common.util.EList;

public class GameTest
{
  private static final String[] ROWS = {
    "WWWWW",
    "W>..<",
    "W...W",
    "W...W",
    "WWWWW"
  };

  private Pa19Helper helper()
  {
    return Pa19Factory.eINSTANCE.createPa19Helper();
  }

  private Pipe pipe(PipeShape shape)
  {
    Pipe p = Pa19Factory.eINSTANCE.createPipe();
    p.setShape(shape);
    return p;
  }

  private List<Pipe> pipeList(PipeShape... shapes)
  {
    List<Pipe> list = new ArrayList<>();
    for (PipeShape s : shapes)
    {
      list.add(pipe(s));
    }
    while (list.size() < 5)
    {
      list.add(pipe(PipeShape.CROSS));
    }
    return list;
  }

  private Game newGame(int delay, List<Pipe> pipes)
  {
    Pa19Helper h = helper();
    Map map = h.mapFromString(5, 5, String.join("\n", ROWS));
    Game game = Pa19Factory.eINSTANCE.createGame();
    game.setMap(map);

    PipeQueue pq = Pa19Factory.eINSTANCE.createPipeQueue();
    pq.getPipeQueue().addAll(pipes);
    game.setPipeQueue(pq);

    DelayBar db = Pa19Factory.eINSTANCE.createDelayBar();
    db.eSet(Pa19Package.Literals.DELAY_BAR__INITIAL_VALUE, delay);
    db.setCurrentValue(delay);
    game.setDelayBar(db);

    game.setCellStack(Pa19Factory.eINSTANCE.createCellStack());
    return game;
  }

  private FillableCell cell(Game game, int row, int col)
  {
    return (FillableCell) game.getMap().getCell()[row][col];
  }

  private void connectPath(Game game)
  {
    cell(game, 1, 2).setPipe(pipe(PipeShape.HORIZONTAL));
    cell(game, 1, 3).setPipe(pipe(PipeShape.HORIZONTAL));
  }

  @Test
  public void placePipeSucceedsAndUpdatesState()
  {
    List<Pipe> pipes = pipeList(PipeShape.HORIZONTAL, PipeShape.VERTICAL, PipeShape.CROSS, PipeShape.TOP_LEFT, PipeShape.BOTTOM_RIGHT);
    Game game = newGame(2, pipes);
    Pipe front = game.getPipeQueue().peek();
    Pipe second = game.getPipeQueue().getPipeQueue().get(1);

    assertTrue(game.placePipe(1, 'B'));

    assertSame(front, cell(game, 1, 2).getPipe());
    assertEquals(1, game.getNumOfSteps());
    assertEquals(1, game.getCellStack().getStack().size());
    assertSame(second, game.getPipeQueue().peek());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertFalse(game.getPipeQueue().getPipeQueue().contains(front));
  }

  @Test
  public void placePipeFailsOnWallLeavingStateUnchanged()
  {
    Game game = newGame(2, pipeList(PipeShape.HORIZONTAL));
    Pipe before = game.getPipeQueue().peek();

    assertFalse(game.placePipe(0, 'A'));

    assertEquals(0, game.getNumOfSteps());
    assertEquals(0, game.getCellStack().getStack().size());
    assertSame(before, game.getPipeQueue().peek());
  }

  @Test
  public void placePipeFailsOnSourceCell()
  {
    Game game = newGame(2, pipeList(PipeShape.HORIZONTAL));
    assertFalse(game.placePipe(1, 'A'));
    assertEquals(0, game.getNumOfSteps());
  }

  @Test
  public void placePipeFailsOutsidePlayableArea()
  {
    Game game = newGame(2, pipeList(PipeShape.HORIZONTAL));
    assertFalse(game.placePipe(-1, 'B'));
    assertFalse(game.placePipe(5, 'B'));
    assertFalse(game.placePipe(1, 'Z'));
    assertEquals(0, game.getNumOfSteps());
  }

  @Test
  public void placePipeFailsOnOccupiedCell()
  {
    Game game = newGame(2, pipeList(PipeShape.HORIZONTAL, PipeShape.VERTICAL));
    assertTrue(game.placePipe(1, 'B'));
    Pipe placed = cell(game, 1, 2).getPipe();
    Pipe frontBefore = game.getPipeQueue().peek();
    int stepsBefore = game.getNumOfSteps();

    assertFalse(game.placePipe(1, 'B'));

    assertSame(placed, cell(game, 1, 2).getPipe());
    assertSame(frontBefore, game.getPipeQueue().peek());
    assertEquals(stepsBefore, game.getNumOfSteps());
    assertEquals(1, game.getCellStack().getStack().size());
  }

  @Test
  public void skipPipeConsumesFrontAndCountsStep()
  {
    Game game = newGame(2, pipeList(PipeShape.HORIZONTAL, PipeShape.VERTICAL));
    Pipe oldFront = game.getPipeQueue().peek();
    Pipe newFront = game.getPipeQueue().getPipeQueue().get(1);

    game.skipPipe();

    assertEquals(1, game.getNumOfSteps());
    assertSame(newFront, game.getPipeQueue().peek());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertFalse(game.getPipeQueue().getPipeQueue().contains(oldFront));
  }

  @Test
  public void undoStepFailsWhenHistoryEmpty()
  {
    Game game = newGame(2, pipeList(PipeShape.HORIZONTAL));
    Pipe before = game.getPipeQueue().peek();

    assertFalse(game.undoStep());

    assertEquals(0, game.getNumOfSteps());
    assertSame(before, game.getPipeQueue().peek());
    assertEquals(0, game.getCellStack().getUndoCount());
  }

  @Test
  public void undoStepRevertsMostRecentPlacement()
  {
    Game game = newGame(2, pipeList(PipeShape.HORIZONTAL, PipeShape.VERTICAL));
    Pipe placed = game.getPipeQueue().peek();
    assertTrue(game.placePipe(1, 'B'));
    assertEquals(1, game.getNumOfSteps());

    assertTrue(game.undoStep());

    assertNull(cell(game, 1, 2).getPipe());
    assertSame(placed, game.getPipeQueue().peek());
    assertEquals(2, game.getNumOfSteps());
    assertEquals(1, game.getCellStack().getUndoCount());
    assertEquals(0, game.getCellStack().getStack().size());
  }

  @Test
  public void undoStepRestoresOnlyMostRecentOfMultiplePlacements()
  {
    Game game = newGame(2, pipeList(PipeShape.HORIZONTAL, PipeShape.VERTICAL));
    assertTrue(game.placePipe(1, 'B'));
    Pipe firstPlaced = cell(game, 1, 2).getPipe();
    assertTrue(game.placePipe(1, 'C'));

    assertTrue(game.undoStep());

    assertNull(cell(game, 1, 3).getPipe());
    assertSame(firstPlaced, cell(game, 1, 2).getPipe());
    assertEquals(3, game.getNumOfSteps());
    assertEquals(1, game.getCellStack().getUndoCount());
  }

  @Test
  public void updateStateCountsDownDelayBeforeWaterFlows()
  {
    Game game = newGame(2, pipeList(PipeShape.HORIZONTAL));
    connectPath(game);

    game.updateState();

    assertEquals(1, game.getDelayBar().getCurrentValue());
    assertFalse(game.getMap().getSourceCell().isFilled());
    assertFalse(cell(game, 1, 2).getPipe().isFilled());
  }

  @Test
  public void updateStateAdvancesWaterAfterDelayEnds()
  {
    Game game = newGame(2, pipeList(PipeShape.HORIZONTAL));
    connectPath(game);

    game.updateState();
    game.updateState();
    game.updateState();

    assertEquals(-1, game.getDelayBar().getCurrentValue());
    assertTrue(game.getMap().getSourceCell().isFilled());
    assertTrue(cell(game, 1, 2).getPipe().isFilled());
  }

  @Test
  public void updateStateDecrementsDelayEachRound()
  {
    Game game = newGame(5, pipeList(PipeShape.HORIZONTAL));
    game.updateState();
    assertEquals(4, game.getDelayBar().getCurrentValue());
    game.updateState();
    assertEquals(3, game.getDelayBar().getCurrentValue());
  }

  @Test
  public void hasWonTrueWhenPathExists()
  {
    Game game = newGame(2, pipeList(PipeShape.HORIZONTAL));
    connectPath(game);
    assertTrue(game.hasWon());
  }

  @Test
  public void hasWonFalseWhenNoPath()
  {
    Game game = newGame(2, pipeList(PipeShape.HORIZONTAL));
    assertFalse(game.hasWon());
  }

  @Test
  public void hasLostFalseBeforeWaterAdvances()
  {
    Game game = newGame(2, pipeList(PipeShape.HORIZONTAL));
    assertFalse(game.hasLost());
  }

  @Test
  public void hasLostTrueWhenWaterFlowFillsNothingNew()
  {
    Game game = newGame(0, pipeList(PipeShape.HORIZONTAL));
    game.updateState();
    assertTrue(game.hasLost());
  }
}
