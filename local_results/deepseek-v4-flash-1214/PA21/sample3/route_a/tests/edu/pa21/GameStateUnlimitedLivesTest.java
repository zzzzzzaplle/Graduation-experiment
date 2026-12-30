package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GameStateUnlimitedLivesTest {

    @Test
    @DisplayName("04_gamestate_unlimited_lives-01")
    void tc04_gamestate_unlimited_lives_01() {
        final GameState state = Pa21Factory.eINSTANCE.createGameState();
        state.setNumLives(-1);
        assertEquals(-1, state.getNumLives());

        assertTrue(state.hasUnlimitedLives());
        assertTrue(state.hasUnlimitedLives());

        assertEquals(Integer.MAX_VALUE, state.getnumLives());
        assertTrue(state.hasUnlimitedLives());

        assertFalse(state.hasLost());
        assertFalse(state.hasLost());

        assertEquals(-1, state.increaseNumLives(2));
        assertTrue(state.hasUnlimitedLives());
        assertEquals(Integer.MAX_VALUE, state.getnumLives());

        assertEquals(-1, state.decreaseNumLives(3));
        assertTrue(state.hasUnlimitedLives());
        assertEquals(Integer.MAX_VALUE, state.getnumLives());

        assertEquals(-1, state.decrementNumLives());
        assertTrue(state.hasUnlimitedLives());
        assertFalse(state.hasLost());
    }
}
