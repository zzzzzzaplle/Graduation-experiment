package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DelayBarTest
{
  @Test
  void countdown_decrementsCurrentValueByOne()
  {
    DelayBar bar = Pa19Factory.eINSTANCE.createDelayBar();
    bar.setCurrentValue(3);

    bar.countdown();
    assertEquals(2, bar.getCurrentValue());

    bar.countdown();
    assertEquals(1, bar.getCurrentValue());
  }

  @Test
  void countdown_atZero_goesNegative()
  {
    DelayBar bar = Pa19Factory.eINSTANCE.createDelayBar();
    bar.setCurrentValue(0);

    bar.countdown();

    assertEquals(-1, bar.getCurrentValue());
  }

  @Test
  void distance_duringPositiveDelay_isZero()
  {
    DelayBar bar = Pa19Factory.eINSTANCE.createDelayBar();
    bar.setCurrentValue(5);
    assertEquals(0, bar.distance());

    bar.setCurrentValue(1);
    assertEquals(0, bar.distance());
    assertEquals(1, bar.getCurrentValue());
  }

  @Test
  void distance_afterDelayEnds_isPositiveAndAdvancesByOneEachRound()
  {
    DelayBar bar = Pa19Factory.eINSTANCE.createDelayBar();
    bar.setCurrentValue(0);
    bar.countdown();

    int firstDistance = bar.distance();
    assertTrue(firstDistance > 0);
    assertEquals(0, bar.getCurrentValue() + 1);
    assertEquals(firstDistance, bar.distance());

    bar.countdown();
    int secondDistance = bar.distance();
    assertEquals(firstDistance + 1, secondDistance);

    bar.countdown();
    assertEquals(secondDistance + 1, bar.distance());
  }
}
