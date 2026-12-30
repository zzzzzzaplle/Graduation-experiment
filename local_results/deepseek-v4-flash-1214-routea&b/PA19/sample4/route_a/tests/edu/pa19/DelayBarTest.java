package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    bar.countdown();
    assertEquals(0, bar.getCurrentValue());

    bar.countdown();
    assertEquals(-1, bar.getCurrentValue());
    assertEquals(0, bar.getInitialValue());
  }

  @Test
  void countdown_fromNegativeValueStillDecrements()
  {
    DelayBar bar = Pa19Factory.eINSTANCE.createDelayBar();
    bar.setCurrentValue(-2);

    bar.countdown();

    assertEquals(-3, bar.getCurrentValue());
  }

  @Test
  void distance_isZeroWhileDelayIsPositiveOrZero()
  {
    DelayBar bar = Pa19Factory.eINSTANCE.createDelayBar();

    assertEquals(0, bar.distance());

    bar.setCurrentValue(1);
    assertEquals(0, bar.distance());

    bar.setCurrentValue(5);
    assertEquals(0, bar.distance());

    bar.setCurrentValue(0);
    assertEquals(0, bar.distance());
  }

  @Test
  void distance_growsAsCurrentValuePassesBelowZero()
  {
    DelayBar bar = Pa19Factory.eINSTANCE.createDelayBar();

    bar.setCurrentValue(-1);
    assertEquals(1, bar.distance());

    bar.setCurrentValue(-2);
    assertEquals(2, bar.distance());

    bar.setCurrentValue(-10);
    assertEquals(10, bar.distance());

    bar.setCurrentValue(-1);
    bar.countdown();
    assertEquals(2, bar.distance());
  }

  @Test
  void distance_isNonNegativeAndDoesNotModifyDelayBar()
  {
    DelayBar bar = Pa19Factory.eINSTANCE.createDelayBar();
    bar.setCurrentValue(-7);

    int first = bar.distance();
    int second = bar.distance();

    assertTrue(first >= 0);
    assertEquals(first, second);
    assertEquals(-7, bar.getCurrentValue());
  }
}
