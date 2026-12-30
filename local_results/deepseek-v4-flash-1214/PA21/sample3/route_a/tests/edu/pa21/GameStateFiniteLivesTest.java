package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GameStateFiniteLivesTest {

    private GameState newState() {
        final GameState state = Pa21Factory.eINSTANCE.createGameState();
        state.setNumLives(2);
        assertEquals(2, state.getNumLives());
        assertFalse(state.hasUnlimitedLives());
        assertEquals(2, state.getnumLives());
        assertEquals(5, state.increaseNumLives(3));
        assertEquals(5, state.getNumLives());
        assertFalse(state.hasLost());
        assertEquals(1, state.decreaseNumLives(4));
        assertEquals(1, state.getNumLives());
        assertFalse(state.hasLost());
        assertEquals(0, state.decrementNumLives());
        assertEquals(0, state.getNumLives());
        assertTrue(state.hasLost());
        assertFalse(state.hasUnlimitedLives());
        return state;
    }

    @Test
    @DisplayName("05_gamestate_finite_lives-01")
    void tc05_gamestate_finite_lives_01() {
        final GameState state = newState();

        state.setNumLives(2);
        assertEquals(2, state.getNumLives());
        assertEquals(0, state.decreaseNumLives(5));
        assertEquals(0, state.getNumLives());
        assertTrue(state.hasLost());
        assertFalse(state.hasUnlimitedLives());
    }

    @Test
    @DisplayName("05_gamestate_finite_lives-02")
    void tc05_gamestate_finite_lives_02() {
        final GameState state = newState();

        state.setNumLives(0);
        assertEquals(0, state.getNumLives());
        assertEquals(0, state.decrementNumLives());
        assertEquals(0, state.getNumLives());
        assertTrue(state.hasLost());
    }

    @Test
    @DisplayName("05_gamestate_finite_lives-03")
    void tc05_gamestate_finite_lives_03() {
        final GameState state = newState();

        state.setNumLives(3);
        assertEquals(3, state.getNumLives());
        assertEquals(2, state.decrementNumLives());
        assertEquals(2, state.getNumLives());
        assertFalse(state.hasLost());
    }
}
