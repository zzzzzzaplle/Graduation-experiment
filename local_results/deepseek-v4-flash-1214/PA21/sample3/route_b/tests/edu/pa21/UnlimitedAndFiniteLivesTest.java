package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UnlimitedAndFiniteLivesTest extends AbstractScenarioTest {

    @Test
    void unlimitedLivesModeIgnoresEveryLifeAdjustment() {
        final Fixture f = buildState(new String[] {
                "WWW",
                "WPW",
                "WWW"
        }, -1);

        assertTrue(f.state.hasUnlimitedLives());
        assertEquals(Integer.MAX_VALUE, f.state.getnumLives());
        assertEquals(-1, f.state.getNumLives());
        assertFalse(f.state.hasLost());

        assertEquals(-1, f.state.increaseNumLives(5));
        assertEquals(-1, f.state.decreaseNumLives(3));
        assertEquals(-1, f.state.decrementNumLives());
        assertEquals(-1, f.state.getNumLives());
        assertEquals(Integer.MAX_VALUE, f.state.getnumLives());
        assertFalse(f.state.hasLost());

        f.state.setNumLives(-5);
        assertTrue(f.state.hasUnlimitedLives());
        assertEquals(Integer.MAX_VALUE, f.state.getnumLives());
        assertEquals(-5, f.state.increaseNumLives(10));
        assertEquals(-5, f.state.decreaseNumLives(10));
        assertEquals(-5, f.state.decrementNumLives());
        assertEquals(-5, f.state.getNumLives());
    }

    @Test
    void unlimitedLivesAliveExtraLifeAndDeadDoNotAlterRawLives() {
        final Fixture aliveFixture = buildState(new String[] {
                "WWWWWW",
                "WPGL.W",
                "WWWWWW"
        }, -1);
        final GameController aliveController = controllerFor(aliveFixture.state);

        final MoveResult aliveResult = aliveController.processMove(Direction.RIGHT);

        assertTrue(aliveResult instanceof Alive);
        final Alive alive = (Alive) aliveResult;
        assertPosition(1, 4, alive.getNewPosition());
        assertPositions(new int[][] { { 1, 2 } }, alive.getCollectedGems());
        assertPositions(new int[][] { { 1, 3 } }, alive.getCollectedExtraLives());
        assertEquals(-1, aliveFixture.state.getNumLives());
        assertEquals(Integer.MAX_VALUE, aliveFixture.state.getnumLives());
        assertEquals(1, aliveFixture.state.getNumMoves());
        assertTrue(aliveFixture.state.hasWon());
        assertEquals(18 + 10 - 1, aliveFixture.state.getScore());

        final Fixture deadFixture = buildState(new String[] {
                "WWWWW",
                "WPMWW",
                "WWWWW"
        }, -1);
        final GameController deadController = controllerFor(deadFixture.state);

        final MoveResult deadResult = deadController.processMove(Direction.RIGHT);

        assertTrue(deadResult instanceof Dead);
        assertPosition(1, 2, ((Dead) deadResult).getMinePosition());
        assertEquals(1, deadFixture.state.getNumMoves());
        assertEquals(1, deadFixture.state.getNumDeaths());
        assertEquals(-1, deadFixture.state.getNumLives());
        assertEquals(Integer.MAX_VALUE, deadFixture.state.getnumLives());
        assertFalse(deadFixture.state.hasLost());
        assertTrue(deadFixture.state.getMoveStack().isEmpty());
        assertFalse(deadController.processUndo());
    }

    @Test
    void finiteLivesAreFlooredAtZeroAndCanIncreaseAgain() {
        final Fixture f = buildState(new String[] {
                "WWW",
                "WPW",
                "WWW"
        }, 2);

        assertFalse(f.state.hasUnlimitedLives());
        assertEquals(2, f.state.getnumLives());
        assertFalse(f.state.hasLost());

        assertEquals(1, f.state.decrementNumLives());
        assertEquals(1, f.state.getNumLives());
        assertFalse(f.state.hasLost());

        assertEquals(0, f.state.decreaseNumLives(5));
        assertEquals(0, f.state.getNumLives());
        assertEquals(0, f.state.getnumLives());
        assertTrue(f.state.hasLost());

        assertEquals(0, f.state.decrementNumLives());
        assertEquals(0, f.state.decrementNumLives());
        assertTrue(f.state.hasLost());

        assertEquals(3, f.state.increaseNumLives(3));
        assertEquals(3, f.state.getNumLives());
        assertEquals(3, f.state.getnumLives());
        assertFalse(f.state.hasLost());

        assertEquals(3, f.state.increaseNumLives(0));
        assertEquals(3, f.state.decreaseNumLives(0));
    }
}
