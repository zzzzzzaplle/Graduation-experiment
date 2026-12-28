package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class UnlimitedLivesAndWinTest {

    @Test
    void unlimitedLivesSentinelIsReportedAsMaxValueAndNotChangedByLifeOperations() {
        final GameState state = InertiaFixtures.stateFrom(-1,
                "WWWW",
                "WPLW",
                "WWWW");

        assertTrue(state.hasUnlimitedLives());
        assertEquals(-1, state.getNumLives());
        assertEquals(Integer.MAX_VALUE, state.getnumLives());
        assertFalse(state.hasLost());

        assertEquals(-1, state.increaseNumLives(2));
        assertEquals(-1, state.decreaseNumLives(3));
        assertEquals(-1, state.decrementNumLives());
        assertEquals(-1, state.getNumLives());
        assertEquals(Integer.MAX_VALUE, state.getnumLives());
        assertTrue(state.hasUnlimitedLives());

        final GameController controller = InertiaFixtures.controllerFor(state);
        final MoveResult result = controller.processMove(Direction.RIGHT);
        assertTrue(result instanceof Alive);
        final Alive alive = (Alive) result;
        InertiaFixtures.assertPos(alive.getNewPosition(), 1, 2);
        assertEquals(1, alive.getCollectedExtraLives().size());
        InertiaFixtures.assertPos(alive.getCollectedExtraLives().get(0), 1, 2);

        assertEquals(-1, state.getNumLives());
        assertEquals(Integer.MAX_VALUE, state.getnumLives());
        assertTrue(state.hasUnlimitedLives());
        assertEquals(1, state.getNumMoves());
        assertEquals(0, state.getNumDeaths());
        assertTrue(InertiaFixtures.entityCellAt(state, 1, 2).getEntity() instanceof Player);

        assertTrue(controller.processUndo());
        assertEquals(-1, state.getNumLives());
        assertTrue(state.hasUnlimitedLives());
        assertTrue(InertiaFixtures.entityCellAt(state, 1, 2).getEntity() instanceof ExtraLife);
        assertEquals(1, state.getMoveStack().getPopCount());
    }

    @Test
    void deathInUnlimitedLivesModeDoesNotCauseLoss() {
        final GameState state = InertiaFixtures.stateFrom(-1,
                "WWWW",
                "WPMW",
                "WWWW");
        final GameController controller = InertiaFixtures.controllerFor(state);

        final MoveResult result = controller.processMove(Direction.RIGHT);

        assertTrue(result instanceof Dead);
        final Dead dead = (Dead) result;
        InertiaFixtures.assertPos(dead.getNewPosition(), 1, 1);
        InertiaFixtures.assertPos(dead.getMinePosition(), 1, 2);

        assertEquals(1, state.getNumMoves());
        assertEquals(1, state.getNumDeaths());
        assertEquals(-1, state.getNumLives());
        assertEquals(Integer.MAX_VALUE, state.getnumLives());
        assertTrue(state.hasUnlimitedLives());
        assertFalse(state.hasLost());
        assertTrue(state.getMoveStack().isEmpty());
        assertSame(state.getGameBoard().getPlayer(),
                InertiaFixtures.entityCellAt(state, 1, 1).getEntity());
    }

    @Test
    void collectingAllGemsWinsAndScoreReflectsCollectedGemsAndMoves() {
        final GameState state = InertiaFixtures.stateFrom(3,
                "WWWWW",
                "WPGGW",
                "WWWWW");
        final GameController controller = InertiaFixtures.controllerFor(state);
        final GameBoard board = state.getGameBoard();

        assertFalse(state.hasWon());
        assertEquals(2, state.getNumGems());

        final MoveResult result = controller.processMove(Direction.RIGHT);

        assertTrue(result instanceof Alive);
        final Alive alive = (Alive) result;
        InertiaFixtures.assertPos(alive.getNewPosition(), 1, 3);
        InertiaFixtures.assertPos(alive.getOrigPosition(), 1, 1);
        assertEquals(2, alive.getCollectedGems().size());

        assertEquals(0, state.getNumGems());
        assertTrue(state.hasWon());
        assertFalse(state.hasLost());
        assertEquals(3, state.getNumLives());
        assertEquals(0, state.getNumDeaths());
        assertEquals(1, state.getNumMoves());
        assertEquals(34, state.getScore());

        final GameBoardView view = state.getGameBoardView();
        assertNotNull(view);
        assertSame(board, view.getGameBoard());
    }
}
