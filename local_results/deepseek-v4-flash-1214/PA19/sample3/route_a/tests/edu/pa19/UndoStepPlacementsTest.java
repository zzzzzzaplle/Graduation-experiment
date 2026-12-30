package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class UndoStepPlacementsTest {

  @Test
  void test01_undoWithoutHistoryFails() {
    // 03_undo_step_placements-01
    Game game = game(4, 4, 0, MAP_4_STD, defaultPipes());
    assertEquals(PipeShape.HORIZONTAL, game.getPipeQueue().peek().getShape());
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertEquals(0, game.getNumOfSteps());

    assertFalse(game.undoStep());
    assertEquals(0, game.getNumOfSteps());
    assertEquals(PipeShape.HORIZONTAL, game.getPipeQueue().peek().getShape());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertEquals(0, game.getCellStack().getUndoCount());
    assertNull(fillable(game.getMap(), 1, 1).getPipe());
  }

  @Test
  void test02_undoTwoPlacementsInLifoOrder() {
    // 03_undo_step_placements-02
    Game game = game(4, 4, 0, MAP_4_STD, defaultPipes());
    assertEquals(PipeShape.HORIZONTAL, game.getPipeQueue().peek().getShape());

    assertTrue(game.placePipe(1, 'A'));
    assertEquals(PipeShape.HORIZONTAL, fillable(game.getMap(), 1, 1).getPipe().getShape());
    assertEquals(1, game.getCellStack().getStack().size());
    assertEquals(1, game.getNumOfSteps());

    assertTrue(game.placePipe(1, 'B'));
    assertEquals(PipeShape.VERTICAL, fillable(game.getMap(), 1, 2).getPipe().getShape());
    assertEquals(2, game.getCellStack().getStack().size());
    assertEquals(2, game.getNumOfSteps());
    assertEquals(PipeShape.TOP_LEFT, game.getPipeQueue().peek().getShape());

    assertTrue(game.undoStep());
    assertNull(fillable(game.getMap(), 1, 2).getPipe());
    assertEquals(PipeShape.HORIZONTAL, fillable(game.getMap(), 1, 1).getPipe().getShape());
    assertEquals(PipeShape.VERTICAL, game.getPipeQueue().peek().getShape());
    assertEquals(6, game.getPipeQueue().getPipeQueue().size());
    assertEquals(3, game.getNumOfSteps());
    assertEquals(1, game.getCellStack().getStack().size());
    assertEquals(1, game.getCellStack().getUndoCount());
    assertFalse(game.getPipeQueue().peek().isFilled());

    assertTrue(game.undoStep());
    assertNull(fillable(game.getMap(), 1, 1).getPipe());
    assertEquals(PipeShape.HORIZONTAL, game.getPipeQueue().peek().getShape());
    assertEquals(7, game.getPipeQueue().getPipeQueue().size());
    assertEquals(4, game.getNumOfSteps());
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertEquals(2, game.getCellStack().getUndoCount());
  }
}
