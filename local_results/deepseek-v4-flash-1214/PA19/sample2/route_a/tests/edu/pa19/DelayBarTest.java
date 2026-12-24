package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DelayBarTest
{
  private Pa19Factory factory;

  @BeforeEach
  public void setUp()
  {
    factory = Pa19Factory.eINSTANCE;
  }

  private void setInitialValue(DelayBar bar, int value) throws Exception
  {
    Field field = DelayBar.class.getDeclaredField("initialValue");
    field.setAccessible(true);
    field.setInt(bar, value);
  }

  @Test
  public void countdownDecrementsPositiveCurrentValue()
  {
    DelayBar bar = factory.createDelayBar();
    bar.setCurrentValue(3);

    bar.countdown();

    assertEquals(2, bar.getCurrentValue());
  }

  @Test
  public void countdownDoesNotGoBelowZero()
  {
    DelayBar bar = factory.createDelayBar();
    bar.setCurrentValue(0);

    bar.countdown();

    assertEquals(0, bar.getCurrentValue());
  }

  @Test
  public void countdownLeavesInitialValueUnchanged() throws Exception
  {
    DelayBar bar = factory.createDelayBar();
    setInitialValue(bar, 5);
    bar.setCurrentValue(5);

    bar.countdown();
    bar.countdown();

    assertEquals(5, bar.getInitialValue());
    assertEquals(3, bar.getCurrentValue());
  }

  @Test
  public void distanceIsZeroWhileDelayIsPositive() throws Exception
  {
    DelayBar bar = factory.createDelayBar();
    setInitialValue(bar, 3);

    bar.setCurrentValue(3);
    assertEquals(0, bar.distance());

    bar.setCurrentValue(2);
    assertEquals(0, bar.distance());

    bar.setCurrentValue(1);
    assertEquals(0, bar.distance());
  }

  @Test
  public void distanceIsNonNegativeWhenDelayHasEnded() throws Exception
  {
    DelayBar bar = factory.createDelayBar();
    setInitialValue(bar, 2);
    bar.setCurrentValue(0);

    int distance = bar.distance();

    assertTrue(distance >= 0);
  }

  @Test
  public void distanceDoesNotModifyState() throws Exception
  {
    DelayBar bar = factory.createDelayBar();
    setInitialValue(bar, 4);
    bar.setCurrentValue(2);

    bar.distance();

    assertEquals(4, bar.getInitialValue());
    assertEquals(2, bar.getCurrentValue());
  }
}
