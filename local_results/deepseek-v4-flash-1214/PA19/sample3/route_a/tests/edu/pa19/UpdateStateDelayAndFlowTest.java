package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class UpdateStateDelayAndFlowTest {

  @Test
  void test01_delayStillPositive() {
    // 04_update_state_delay_and_flow-01
    Game game = game(5, 5, 2, MAP_5_WATER, defaultPipes());
    assertEquals(2, game.getDelayBar().getCurrentValue());
    assertEquals(2, game.getDelayBar().getInitialValue());

    assertTrue(game.placePipe(1, 'B'));
    assertEquals(PipeShape.HORIZONTAL, fillable(game.getMap(), 1, 2).getPipe().getShape());
    assertEquals(1, game.getNumOfSteps());

    game.updateState();
    assertEquals(1, game.getDelayBar().getCurrentValue());
    assertEquals(2, game.getDelayBar().getInitialValue());
    assertFalse(game.getMap().getSourceCell().isFilled());
    assertFalse(fillable(game.getMap(), 1, 2).getPipe().isFilled());
    assertEquals(1, game.getNumOfSteps());
  }

  @Test
  void test02_delayPassedAndWaterFlows() {
    // 04_update_state_delay_and_flow-02
    Game game = game(5, 5, 1, MAP_5_WATER, defaultPipes());
    assertEquals(1, game.getDelayBar().getCurrentValue());

    assertTrue(game.placePipe(1, 'B'));
    assertEquals(PipeShape.HORIZONTAL, fillable(game.getMap(), 1, 2).getPipe().getShape());
    assertFalse(fillable(game.getMap(), 1, 2).getPipe().isFilled());

    game.updateState();
    assertEquals(0, game.getDelayBar().getCurrentValue());

    game.updateState();
    assertEquals(-1, game.getDelayBar().getCurrentValue());
    assertTrue(game.getMap().getSourceCell().isFilled());
    assertTrue(fillable(game.getMap(), 1, 2).getPipe().isFilled());
    assertTrue(game.getMap().getFilledTiles().contains(coord(1, 2)));
    assertNull(fillable(game.getMap(), 1, 3).getPipe());
  }
}
