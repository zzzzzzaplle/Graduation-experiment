package edu.pa19;

import static edu.pa19.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DelayBarCountdownDistanceTest {

  @Test
  void test01_delayPassedZero() {
    // 13_delay_bar_countdown_distance-01
    Game game = game(4, 4, 1, MAP_4_STD, defaultPipes());
    assertEquals(1, game.getDelayBar().getInitialValue());
    assertEquals(1, game.getDelayBar().getCurrentValue());

    DelayBar delayBar = game.getDelayBar();
    assertEquals(1, delayBar.getCurrentValue());

    delayBar.countdown();
    assertEquals(1, delayBar.getInitialValue());
    delayBar.countdown();
    assertEquals(-1, delayBar.getCurrentValue());

    assertEquals(1, delayBar.distance());
    assertEquals(-1, delayBar.getCurrentValue());

    delayBar.countdown();
    assertEquals(-2, delayBar.getCurrentValue());
    assertEquals(2, delayBar.distance());
  }

  @Test
  void test02_delayStillPositive() {
    // 13_delay_bar_countdown_distance-02
    Game game = game(4, 4, 2, MAP_4_STD, defaultPipes());
    assertEquals(2, game.getDelayBar().getInitialValue());
    assertEquals(2, game.getDelayBar().getCurrentValue());

    DelayBar delayBar = game.getDelayBar();
    assertEquals(2, delayBar.getInitialValue());
    assertEquals(2, delayBar.getCurrentValue());

    assertEquals(0, delayBar.distance());
    assertEquals(2, delayBar.getCurrentValue());
    assertEquals(2, delayBar.getInitialValue());

    delayBar.countdown();
    assertEquals(1, delayBar.getCurrentValue());
    assertEquals(2, delayBar.getInitialValue());
    assertEquals(0, delayBar.distance());
    assertEquals(1, delayBar.getCurrentValue());
  }
}
