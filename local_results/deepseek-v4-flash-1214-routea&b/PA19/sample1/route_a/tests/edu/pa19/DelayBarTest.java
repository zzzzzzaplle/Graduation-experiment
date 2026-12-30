package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

public class DelayBarTest
{
  private DelayBar newDelayBar(int initial, int current)
  {
    DelayBar bar = Pa19Factory.eINSTANCE.createDelayBar();
    bar.eSet(Pa19Package.Literals.DELAY_BAR__INITIAL_VALUE, initial);
    bar.setCurrentValue(current);
    return bar;
  }

  @Test
  public void countdownDecrementsCurrentValue()
  {
    DelayBar bar = newDelayBar(3, 3);
    bar.countdown();
    assertEquals(2, bar.getCurrentValue());
    bar.countdown();
    assertEquals(1, bar.getCurrentValue());
    bar.countdown();
    assertEquals(0, bar.getCurrentValue());
  }

  @Test
  public void countdownMayGoNegative()
  {
    DelayBar bar = newDelayBar(1, 0);
    bar.countdown();
    assertEquals(-1, bar.getCurrentValue());
    bar.countdown();
    assertEquals(-2, bar.getCurrentValue());
  }

  @Test
  public void distanceZeroWhileDelayPositive()
  {
    assertEquals(0, newDelayBar(5, 5).distance());
    assertEquals(0, newDelayBar(5, 3).distance());
    assertEquals(0, newDelayBar(5, 1).distance());
    assertEquals(0, newDelayBar(5, 0).distance());
  }

  @Test
  public void distanceGrowsAsValuePassesZero()
  {
    assertEquals(1, newDelayBar(1, -1).distance());
    assertEquals(2, newDelayBar(1, -2).distance());
    assertEquals(5, newDelayBar(1, -5).distance());
  }

  @Test
  public void distanceAdvancesOnePerCountdownAfterDelay()
  {
    DelayBar bar = newDelayBar(1, 1);
    bar.countdown();
    assertEquals(0, bar.distance());
    bar.countdown();
    assertEquals(1, bar.distance());
    bar.countdown();
    assertEquals(2, bar.distance());
  }

  @Test
  public void distanceDoesNotChangeState()
  {
    DelayBar bar = newDelayBar(4, -2);
    int before = bar.getCurrentValue();
    bar.distance();
    assertEquals(before, bar.getCurrentValue());
  }
}
