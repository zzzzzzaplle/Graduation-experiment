package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GameHasLostTest {

  @Test
  void test01_waterAdvancesWithoutConnectedPipe() {
    // 06_game_has_lost-01
    Game game = game(4, 4, 0, MAP_4_WATER, pipes("VT", "HZ", "TL", "TR", "BL"));
    assertEquals(0, game.getDelayBar().getCurrentValue());

    assertTrue(game.placePipe(1, 'B'));
    assertEquals(PipeShape.VERTICAL, fillable(game.getMap(), 1, 2).getPipe().getShape());

    game.updateState();
    assertEquals(-1, game.getDelayBar().getCurrentValue());
    assertTrue(game.getMap().getSourceCell().isFilled());
    assertFalse(fillable(game.getMap(), 1, 2).getPipe().isFilled());
    assertTrue(game.getMap().getFilledTiles().isEmpty());

    assertTrue(game.hasLost());
    assertTrue(game.getMap().getSourceCell().isFilled());
    assertFalse(fillable(game.getMap(), 1, 2).getPipe().isFilled());
    assertTrue(game.getMap().getFilledTiles().isEmpty());
  }

  @Test
  void test02_delayNotExpired() {
    // 06_game_has_lost-02
    Game game = game(4, 4, 2, MAP_4_WATER, defaultPipes());
    assertEquals(2, game.getDelayBar().getCurrentValue());

    assertTrue(game.placePipe(1, 'B'));
    assertEquals(PipeShape.HORIZONTAL, fillable(game.getMap(), 1, 2).getPipe().getShape());

    game.updateState();
    assertEquals(1, game.getDelayBar().getCurrentValue());
    assertFalse(game.getMap().getSourceCell().isFilled());

    assertFalse(game.hasLost());
    assertFalse(fillable(game.getMap(), 1, 2).getPipe().isFilled());
    assertTrue(game.getMap().getFilledTiles().isEmpty());
  }

  @Test
  void test03_waterAdvancesAndFillsNewPipe() {
    // 06_game_has_lost-03
    Game game = game(4, 4, 0, MAP_4_WATER, defaultPipes());
    assertEquals(0, game.getDelayBar().getCurrentValue());

    assertTrue(game.placePipe(1, 'B'));
    assertEquals(PipeShape.HORIZONTAL, fillable(game.getMap(), 1, 2).getPipe().getShape());

    game.updateState();
    assertEquals(-1, game.getDelayBar().getCurrentValue());
    assertTrue(game.getMap().getSourceCell().isFilled());
    assertTrue(fillable(game.getMap(), 1, 2).getPipe().isFilled());
    assertTrue(game.getMap().getFilledTiles().contains(coord(1, 2)));

    assertFalse(game.hasLost());
    assertEquals(1, game.getMap().getFilledTiles().size());
  }
}
