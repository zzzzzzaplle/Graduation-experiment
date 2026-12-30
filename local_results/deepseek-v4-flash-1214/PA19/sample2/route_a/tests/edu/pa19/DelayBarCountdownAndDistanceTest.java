package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class DelayBarCountdownAndDistanceTest
{
    @Test
    public void test_06_delay_bar_countdown_and_distance_01()
    {
        DelayBar bar = Pa19Factory.eINSTANCE.createDelayBar();
        bar.setCurrentValue(2);
        int initialBefore = bar.getInitialValue();

        bar.countdown();

        assertEquals(1, bar.getCurrentValue());
        assertEquals(initialBefore, bar.getInitialValue());
        assertEquals(0, bar.distance());
    }

    @Test
    public void test_06_delay_bar_countdown_and_distance_02()
    {
        DelayBar bar = Pa19Factory.eINSTANCE.createDelayBar();
        bar.setCurrentValue(-2);
        int initialBefore = bar.getInitialValue();

        bar.countdown();

        assertEquals(-3, bar.getCurrentValue());
        assertEquals(initialBefore, bar.getInitialValue());
        assertEquals(3, bar.distance());
        assertTrue(bar.distance() >= 0);

        bar.countdown();

        assertEquals(-4, bar.getCurrentValue());
        assertEquals(initialBefore, bar.getInitialValue());
    }
}
