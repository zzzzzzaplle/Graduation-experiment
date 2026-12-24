package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class DelayBarTest
{
  private DelayBar newDelayBar(int currentValue)
  {
    DelayBar bar = Pa19Factory.eINSTANCE.createDelayBar();
    bar.setCurrentValue(currentValue);
    return bar;
  }

  @Test
  public void countdownDecrementsCurrentValueByOne()
  {
    DelayBar bar = newDelayBar(3);
    int initial = bar.getInitialValue();

    bar.countdown();
    assertEquals(2, bar.getCurrentValue());
    assertEquals(initial, bar.getInitialValue());

    bar.countdown();
    assertEquals(1, bar.getCurrentValue());
    assertEquals(initial, bar.getInitialValue());
  }

  @Test
  public void countdownCanPassZeroIntoNegativeValues()
  {
    DelayBar bar = newDelayBar(1);
    int initial = bar.getInitialValue();

    bar.countdown();
    assertEquals(0, bar.getCurrentValue());
    assertEquals(initial, bar.getInitialValue());

    bar.countdown();
    assertEquals(-1, bar.getCurrentValue());
    assertEquals(initial, bar.getInitialValue());

    bar.countdown();
    assertEquals(-2, bar.getCurrentValue());
    assertEquals(initial, bar.getInitialValue());
  }

  @Test
  public void distanceIsZeroWhileDelayHasNotPassedBelowZero()
  {
    assertEquals(0, newDelayBar(5).distance());
    assertEquals(0, newDelayBar(1).distance());
    assertEquals(0, newDelayBar(0).distance());
  }

  @Test
  public void distanceIncreasesOnePerCountdownBelowZero()
  {
    assertEquals(1, newDelayBar(-1).distance());
    assertEquals(2, newDelayBar(-2).distance());
    assertEquals(5, newDelayBar(-5).distance());
  }

  @Test
  public void distanceDoesNotModifyDelayBarState()
  {
    DelayBar bar = newDelayBar(-3);
    int before = bar.getCurrentValue();
    int initial = bar.getInitialValue();

    assertEquals(3, bar.distance());
    assertEquals(before, bar.getCurrentValue());
    assertEquals(initial, bar.getInitialValue());
  }

  @Test
  public void distanceAfterSuccessiveCountdowns()
  {
    DelayBar bar = newDelayBar(2);

    assertEquals(0, bar.distance());
    bar.countdown();
    assertEquals(1, bar.getCurrentValue());
    assertEquals(0, bar.distance());
    bar.countdown();
    assertEquals(0, bar.getCurrentValue());
    assertEquals(0, bar.distance());
    bar.countdown();
    assertEquals(-1, bar.getCurrentValue());
    assertEquals(1, bar.distance());
    bar.countdown();
    assertEquals(-2, bar.getCurrentValue());
    assertEquals(2, bar.distance());
  }
}
