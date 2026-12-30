package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class InvalidAndDeadMoveTest extends AbstractScenarioTest {

    @Test
    void invalidMoveAgainstWallLeavesEverythingUnchanged() {
        final Fixture f = buildState(new String[] {
                "WWWW",
                "WPWW",
                "WWWW"
        }, 3);
        final GameController controller = controllerFor(f.state);

        final MoveResult result = controller.processMove(Direction.RIGHT);

        assertTrue(result instanceof Invalid);
        assertPosition(1, 1, result.getNewPosition());
        assertSame(f.board.getPlayer(), entityAt(f.board, 1, 1));
        assertNull(entityAt(f.board, 1, 2));
        assertEquals(0, f.state.getNumMoves());
        assertEquals(0, f.state.getNumDeaths());
        assertEquals(3, f.state.getNumLives());
        assertEquals(0, f.state.getMoveStack().getPopCount());
        assertTrue(f.state.getMoveStack().isEmpty());
        assertEquals(12, f.state.getScore());
        assertFalse(controller.processUndo());
    }

    @Test
    void invalidMoveAtBoardBoundaryLeavesEverythingUnchanged() {
        final Fixture f = buildState(new String[] {
                "WW",
                "PW",
                "WW"
        }, 2);
        final GameController controller = controllerFor(f.state);

        final MoveResult result = controller.processMove(Direction.LEFT);

        assertTrue(result instanceof Invalid);
        assertPosition(1, 0, result.getNewPosition());
        assertSame(f.board.getPlayer(), entityAt(f.board, 1, 0));
        assertEquals(0, f.state.getNumMoves());
        assertEquals(0, f.state.getNumDeaths());
        assertEquals(2, f.state.getNumLives());
        assertTrue(f.state.getMoveStack().isEmpty());
    }

    @Test
    void deadMoveHitsMineWithoutCollectingPendingItems() {
        final Fixture f = buildState(new String[] {
                "WWWWWW",
                "WPGLMW",
                "WWWWWW"
        }, 2);
        final GameController controller = controllerFor(f.state);

        final MoveResult result = controller.processMove(Direction.RIGHT);

        assertTrue(result instanceof Dead);
        final Dead dead = (Dead) result;
        assertPosition(1, 1, dead.getOrigPosition());
        assertPosition(1, 1, dead.getNewPosition());
        assertPosition(1, 4, dead.getMinePosition());

        assertSame(f.board.getPlayer(), entityAt(f.board, 1, 1));
        assertTrue(entityAt(f.board, 1, 2) instanceof Gem);
        assertTrue(entityAt(f.board, 1, 3) instanceof ExtraLife);
        assertTrue(entityAt(f.board, 1, 4) instanceof Mine);
        assertEquals(1, f.state.getNumGems());

        assertEquals(1, f.state.getNumMoves());
        assertEquals(1, f.state.getNumDeaths());
        assertEquals(1, f.state.getNumLives());
        assertEquals(1, f.state.getnumLives());
        assertEquals(0, f.state.getMoveStack().getPopCount());
        assertTrue(f.state.getMoveStack().isEmpty());
        assertFalse(f.state.hasWon());
        assertFalse(f.state.hasLost());
        assertEquals(18 - 1 - 4, f.state.getScore());

        assertFalse(controller.processUndo());
        assertEquals(1, f.state.getNumMoves());
        assertEquals(1, f.state.getNumDeaths());
        assertEquals(1, f.state.getNumLives());
        assertEquals(0, f.state.getMoveStack().getPopCount());
        assertTrue(entityAt(f.board, 1, 2) instanceof Gem);
        assertSame(f.board.getPlayer(), entityAt(f.board, 1, 1));
    }

    @Test
    void deadMoveOnLastLifeLosesTheGame() {
        final Fixture f = buildState(new String[] {
                "WWWWWW",
                "WPMWWW",
                "WWWWWW"
        }, 1);
        final GameController controller = controllerFor(f.state);

        final MoveResult result = controller.processMove(Direction.RIGHT);

        assertTrue(result instanceof Dead);
        assertPosition(1, 2, ((Dead) result).getMinePosition());
        assertEquals(0, f.state.getNumLives());
        assertEquals(0, f.state.getnumLives());
        assertTrue(f.state.hasLost());
        assertEquals(1, f.state.getNumMoves());
        assertEquals(1, f.state.getNumDeaths());
        assertTrue(f.state.getMoveStack().isEmpty());
        assertEquals(18 - 1 - 4, f.state.getScore());
    }
}
