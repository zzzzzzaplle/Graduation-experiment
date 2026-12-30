package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class DelayBarTest
{
  private final Pa19Factory factory = Pa19Factory.eINSTANCE;

  @Test
  void countdownDecrementsCurrentValueAndKeepsInitialValue()
  {
    DelayBar bar = factory.createDelayBar();
    bar.setCurrentValue(3);
    int initial = bar.getInitialValue();

    bar.countdown();

    assertEquals(2, bar.getCurrentValue());
    assertEquals(initial, bar.getInitialValue());
  }

  @Test
  void countdownContinuesBelowZero()
  {
    DelayBar bar = factory.createDelayBar();
    bar.setCurrentValue(0);
    bar.countdown();
    assertEquals(-1, bar.getCurrentValue());

    bar.setCurrentValue(-3);
    bar.countdown();
    assertEquals(-4, bar.getCurrentValue());
  }

  @Test
  void distanceIsZeroWhileDelayPositive()
  {
    DelayBar bar = factory.createDelayBar();
    bar.setCurrentValue(3);

    assertEquals(0, bar.distance());
    assertEquals(3, bar.getCurrentValue());
  }

  @Test
  void distanceIsZeroAtZero()
  {
    DelayBar bar = factory.createDelayBar();
    bar.setCurrentValue(0);

    assertEquals(0, bar.distance());
    assertEquals(0, bar.getCurrentValue());
  }

  @Test
  void distanceEqualsNegativeCurrentValueAfterDelayPassed()
  {
    DelayBar bar = factory.createDelayBar();
    bar.setCurrentValue(-1);
    assertEquals(1, bar.distance());
    assertEquals(-1, bar.getCurrentValue());

    bar.setCurrentValue(-5);
    assertEquals(5, bar.distance());
    assertEquals(-5, bar.getCurrentValue());
  }
}
