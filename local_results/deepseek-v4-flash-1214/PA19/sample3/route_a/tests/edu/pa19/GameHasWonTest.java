package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GameHasWonTest {

  @Test
  void test01_intermediateCellEmpty() {
    // 05_game_has_won-01
    Game game = game(4, 4, 0, MAP_4_WATER, defaultPipes());
    assertEquals(PipeShape.HORIZONTAL, game.getPipeQueue().peek().getShape());
    assertNull(fillable(game.getMap(), 1, 2).getPipe());

    assertFalse(game.hasWon());
    assertNull(fillable(game.getMap(), 1, 2).getPipe());
    assertEquals(0, game.getNumOfSteps());
    assertTrue(game.getMap().getFilledTiles().isEmpty());
  }

  @Test
  void test02_verticalPipeDoesNotConnect() {
    // 05_game_has_won-02
    Game game = game(4, 4, 0, MAP_4_WATER, pipes("VT", "HZ", "TL", "TR", "BL"));
    assertEquals(PipeShape.VERTICAL, game.getPipeQueue().peek().getShape());

    assertTrue(game.placePipe(1, 'B'));
    assertEquals(PipeShape.VERTICAL, fillable(game.getMap(), 1, 2).getPipe().getShape());

    assertFalse(game.hasWon());
    assertEquals(PipeShape.VERTICAL, fillable(game.getMap(), 1, 2).getPipe().getShape());
    assertFalse(fillable(game.getMap(), 1, 2).getPipe().isFilled());
    assertEquals(1, game.getNumOfSteps());
  }

  @Test
  void test03_horizontalPipeConnects() {
    // 05_game_has_won-03
    Game game = game(4, 4, 0, MAP_4_WATER, defaultPipes());
    assertEquals(Direction.RIGHT, game.getMap().getSourceCell().getPointingTo());
    assertEquals(1, game.getMap().getSinkCell().getCoord().getRow());
    assertEquals(3, game.getMap().getSinkCell().getCoord().getCol());

    assertTrue(game.placePipe(1, 'B'));
    assertEquals(PipeShape.HORIZONTAL, fillable(game.getMap(), 1, 2).getPipe().getShape());
    assertFalse(fillable(game.getMap(), 1, 2).getPipe().isFilled());

    assertTrue(game.hasWon());
    assertEquals(PipeShape.HORIZONTAL, fillable(game.getMap(), 1, 2).getPipe().getShape());
    assertFalse(fillable(game.getMap(), 1, 2).getPipe().isFilled());
    assertTrue(game.getMap().getFilledTiles().isEmpty());
    assertEquals(1, game.getNumOfSteps());
  }
}
