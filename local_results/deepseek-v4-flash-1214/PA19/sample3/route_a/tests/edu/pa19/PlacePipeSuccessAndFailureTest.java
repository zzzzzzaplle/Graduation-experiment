package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class PlacePipeSuccessAndFailureTest {

  @Test
  void test01_termCellTarget() {
    // 01_place_pipe_success_and_failure-01
    Game game = game(4, 4, 0, MAP_4_STD, defaultPipes());
    assertEquals(0, game.getNumOfSteps());
    assertEquals(PipeShape.HORIZONTAL, game.getPipeQueue().peek().getShape());
    assertNull(fillable(game.getMap(), 1, 1).getPipe());
    assertNull(fillable(game.getMap(), 1, 2).getPipe());

    assertFalse(game.placePipe(2, 'B'));
    assertEquals(0, game.getNumOfSteps());
    assertEquals(PipeShape.HORIZONTAL, game.getPipeQueue().peek().getShape());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertNull(fillable(game.getMap(), 1, 1).getPipe());
    assertTrue(game.getCellStack().getStack().isEmpty());
    TerminationCell term = (TerminationCell) game.getMap().getCell()[2][2];
    assertEquals(Direction.RIGHT, term.getPointingTo());
  }

  @Test
  void test02_emptyFillableTarget() {
    // 01_place_pipe_success_and_failure-02
    Game game = game(4, 4, 0, MAP_4_STD, defaultPipes());
    assertEquals(0, game.getNumOfSteps());
    assertEquals(PipeShape.HORIZONTAL, game.getPipeQueue().peek().getShape());
    assertNull(fillable(game.getMap(), 1, 1).getPipe());
    assertNull(fillable(game.getMap(), 1, 2).getPipe());

    Pipe front = game.getPipeQueue().peek();
    assertTrue(game.placePipe(1, 'A'));
    assertSame(front, fillable(game.getMap(), 1, 1).getPipe());
    assertEquals(PipeShape.HORIZONTAL, fillable(game.getMap(), 1, 1).getPipe().getShape());
    assertEquals(PipeShape.VERTICAL, game.getPipeQueue().peek().getShape());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertEquals(1, game.getNumOfSteps());
    assertEquals(1, game.getCellStack().getStack().size());
    assertSame(fillable(game.getMap(), 1, 1), game.getCellStack().getStack().get(0));
    assertEquals(0, game.getCellStack().getUndoCount());
  }

  @Test
  void test03_occupiedTarget() {
    // 01_place_pipe_success_and_failure-03
    Game game = game(4, 4, 0, MAP_4_STD, defaultPipes());
    assertEquals(0, game.getNumOfSteps());
    assertEquals(PipeShape.HORIZONTAL, game.getPipeQueue().peek().getShape());
    assertNull(fillable(game.getMap(), 1, 1).getPipe());
    assertNull(fillable(game.getMap(), 1, 2).getPipe());

    assertTrue(game.placePipe(1, 'A'));
    Pipe first = fillable(game.getMap(), 1, 1).getPipe();
    assertNotNull(first);
    assertEquals(PipeShape.HORIZONTAL, first.getShape());

    assertFalse(game.placePipe(1, 'A'));
    assertSame(first, fillable(game.getMap(), 1, 1).getPipe());
    assertEquals(1, game.getNumOfSteps());
    assertEquals(PipeShape.VERTICAL, game.getPipeQueue().peek().getShape());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertEquals(1, game.getCellStack().getStack().size());
  }

  @Test
  void test04_outsidePlayableArea() {
    // 01_place_pipe_success_and_failure-04
    Game game = game(4, 4, 0, MAP_4_STD, defaultPipes());
    assertEquals(0, game.getNumOfSteps());
    assertEquals(PipeShape.HORIZONTAL, game.getPipeQueue().peek().getShape());
    assertNull(fillable(game.getMap(), 1, 1).getPipe());
    assertNull(fillable(game.getMap(), 1, 2).getPipe());

    assertFalse(game.placePipe(0, 'A'));
    assertEquals(0, game.getNumOfSteps());
    assertEquals(PipeShape.HORIZONTAL, game.getPipeQueue().peek().getShape());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertNull(fillable(game.getMap(), 1, 1).getPipe());
    assertTrue(game.getCellStack().getStack().isEmpty());
  }
}
