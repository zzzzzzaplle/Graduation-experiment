package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DeadMineAndInvalidMoveTest {

    private GameState state;
    private GameController controller;
    private Player player;

    @BeforeEach
    void setUp() {
        state = InertiaFixtures.stateFrom(3,
                "WWWWW",
                "WPGMW",
                "WWWWW");
        player = state.getGameBoard().getPlayer();
        controller = InertiaFixtures.controllerFor(state);
    }

    @Test
    void invalidMoveLeavesStateUnchanged() {
        final MoveResult result = controller.processMove(Direction.UP);

        assertTrue(result instanceof Invalid);
        InertiaFixtures.assertPos(result.getNewPosition(), 1, 1);

        assertSame(player, InertiaFixtures.entityCellAt(state, 1, 1).getEntity());
        assertTrue(InertiaFixtures.entityCellAt(state, 1, 2).getEntity() instanceof Gem);
        assertTrue(InertiaFixtures.entityCellAt(state, 1, 3).getEntity() instanceof Mine);

        assertEquals(0, state.getNumMoves());
        assertEquals(0, state.getNumDeaths());
        assertEquals(3, state.getNumLives());
        assertEquals(3, state.getnumLives());
        assertEquals(1, state.getNumGems());
        assertEquals(15, state.getScore());
        assertTrue(state.getMoveStack().isEmpty());
        assertEquals(0, state.getMoveStack().getPopCount());
        assertFalse(state.hasWon());
        assertFalse(state.hasLost());
    }

    @Test
    void deadMoveOnMineKeepsBoardUnchangedAndIsNotUndoable() {
        final MoveResult result = controller.processMove(Direction.RIGHT);

        assertTrue(result instanceof Dead);
        final Dead dead = (Dead) result;
        InertiaFixtures.assertPos(dead.getNewPosition(), 1, 1);
        InertiaFixtures.assertPos(dead.getOrigPosition(), 1, 1);
        InertiaFixtures.assertPos(dead.getMinePosition(), 1, 3);

        assertSame(player, InertiaFixtures.entityCellAt(state, 1, 1).getEntity());
        assertSame(InertiaFixtures.entityCellAt(state, 1, 1), player.getOwner());
        assertTrue(InertiaFixtures.entityCellAt(state, 1, 2).getEntity() instanceof Gem);
        assertTrue(InertiaFixtures.entityCellAt(state, 1, 3).getEntity() instanceof Mine);
        assertEquals(1, state.getNumGems());

        assertEquals(1, state.getNumMoves());
        assertEquals(1, state.getNumDeaths());
        assertEquals(2, state.getNumLives());
        assertEquals(2, state.getnumLives());
        assertFalse(state.hasLost());
        assertFalse(state.hasWon());
        assertEquals(10, state.getScore());
        assertTrue(state.getMoveStack().isEmpty());
        assertEquals(0, state.getMoveStack().getPopCount());

        assertFalse(controller.processUndo());
        assertSame(player, InertiaFixtures.entityCellAt(state, 1, 1).getEntity());
        assertTrue(InertiaFixtures.entityCellAt(state, 1, 2).getEntity() instanceof Gem);
        assertEquals(1, state.getNumMoves());
        assertEquals(1, state.getNumDeaths());
        assertEquals(2, state.getNumLives());
        assertEquals(0, state.getMoveStack().getPopCount());
        assertEquals(10, state.getScore());
    }
}
