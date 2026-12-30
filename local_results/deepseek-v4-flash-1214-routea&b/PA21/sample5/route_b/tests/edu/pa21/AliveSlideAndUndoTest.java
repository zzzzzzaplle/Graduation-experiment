package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AliveSlideAndUndoTest {

    private GameState state;
    private GameController controller;
    private Player player;

    @BeforeEach
    void setUp() {
        state = InertiaFixtures.stateFrom(3,
                "WWWWW",
                "WPGGW",
                "WGWWW",
                "WWWWW");
        player = state.getGameBoard().getPlayer();
        controller = InertiaFixtures.controllerFor(state);
    }

    @Test
    void aliveSlideCollectsGemsThenUndoRestoresBoardAndScore() {
        final MoveResult result = controller.processMove(Direction.RIGHT);

        assertTrue(result instanceof Alive);
        final Alive alive = (Alive) result;
        InertiaFixtures.assertPos(alive.getNewPosition(), 1, 3);
        InertiaFixtures.assertPos(alive.getOrigPosition(), 1, 1);
        assertEquals(2, alive.getCollectedGems().size());
        assertTrue(alive.getCollectedExtraLives().isEmpty());
        boolean sawGem12 = false;
        boolean sawGem13 = false;
        for (final Position p : alive.getCollectedGems()) {
            if (p.getRow() == 1 && p.getCol() == 2) {
                sawGem12 = true;
            }
            if (p.getRow() == 1 && p.getCol() == 3) {
                sawGem13 = true;
            }
        }
        assertTrue(sawGem12);
        assertTrue(sawGem13);

        final GameBoard board = state.getGameBoard();
        assertNull(InertiaFixtures.entityCellAt(state, 1, 1).getEntity());
        assertNull(InertiaFixtures.entityCellAt(state, 1, 2).getEntity());
        assertSame(player, InertiaFixtures.entityCellAt(state, 1, 3).getEntity());
        assertSame(InertiaFixtures.entityCellAt(state, 1, 3), player.getOwner());
        assertSame(player, board.getPlayer());

        assertEquals(1, state.getNumMoves());
        assertEquals(0, state.getNumDeaths());
        assertEquals(1, state.getNumGems());
        assertEquals(3, state.getNumLives());
        assertFalse(state.hasWon());
        assertEquals(39, state.getScore());

        final MoveStack stack = state.getMoveStack();
        assertEquals(1, stack.getMoves().size());
        assertEquals(0, stack.getPopCount());
        assertSame(alive, stack.peek());

        assertTrue(controller.processUndo());

        assertNull(InertiaFixtures.entityCellAt(state, 1, 3).getEntity());
        assertSame(player, InertiaFixtures.entityCellAt(state, 1, 1).getEntity());
        assertSame(InertiaFixtures.entityCellAt(state, 1, 1), player.getOwner());
        assertTrue(InertiaFixtures.entityCellAt(state, 1, 2).getEntity() instanceof Gem);
        assertTrue(InertiaFixtures.entityCellAt(state, 1, 3).getEntity() instanceof Gem);
        assertTrue(InertiaFixtures.entityCellAt(state, 2, 1).getEntity() instanceof Gem);

        assertEquals(1, state.getNumMoves());
        assertEquals(0, state.getNumDeaths());
        assertEquals(3, state.getNumGems());
        assertEquals(3, state.getNumLives());
        assertEquals(1, stack.getPopCount());
        assertTrue(stack.isEmpty());
        assertEquals(17, state.getScore());

        assertFalse(controller.processUndo());
        assertEquals(1, stack.getPopCount());
        assertEquals(1, state.getNumMoves());
        assertEquals(17, state.getScore());
    }
}
