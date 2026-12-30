package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ScoringAndWinMultiUndoTest extends AbstractScenarioTest {

    @Test
    void multiMoveCollectionWinScoringAndSequentialUndo() {
        final Fixture f = buildState(new String[] {
                "WWWWWW",
                "WP.G.W",
                "WWWW.W",
                "WG...W",
                "WWWWWW"
        }, 3);
        final GameController controller = controllerFor(f.state);
        assertEquals(2, f.state.getNumGems());
        assertFalse(f.state.hasWon());

        final MoveResult right = controller.processMove(Direction.RIGHT);
        assertTrue(right instanceof Alive);
        assertPosition(1, 4, right.getNewPosition());
        assertPositions(new int[][] { { 1, 3 } }, ((Alive) right).getCollectedGems());
        assertEquals(1, f.state.getNumGems());
        assertFalse(f.state.hasWon());
        assertEquals(30 + 10 - 1, f.state.getScore());

        final MoveResult down = controller.processMove(Direction.DOWN);
        assertTrue(down instanceof Alive);
        assertPosition(3, 4, down.getNewPosition());
        assertTrue(((Alive) down).getCollectedGems().isEmpty());
        assertEquals(1, f.state.getNumGems());
        assertFalse(f.state.hasWon());
        assertEquals(2, f.state.getNumMoves());
        assertEquals(30 + 10 - 2, f.state.getScore());

        final MoveResult left = controller.processMove(Direction.LEFT);
        assertTrue(left instanceof Alive);
        assertPosition(3, 1, left.getNewPosition());
        assertPositions(new int[][] { { 3, 1 } }, ((Alive) left).getCollectedGems());
        assertEquals(0, f.state.getNumGems());
        assertTrue(f.state.hasWon());
        assertEquals(3, f.state.getNumMoves());
        assertEquals(0, f.state.getMoveStack().getPopCount());
        assertEquals(30 + 20 - 3, f.state.getScore());
        assertEquals(3, f.state.getMoveStack().getMoves().size());

        assertTrue(controller.processUndo());
        assertSame(f.board.getPlayer(), entityAt(f.board, 3, 4));
        assertTrue(entityAt(f.board, 3, 1) instanceof Gem);
        assertEquals(1, f.state.getNumGems());
        assertFalse(f.state.hasWon());
        assertEquals(3, f.state.getNumMoves());
        assertEquals(1, f.state.getMoveStack().getPopCount());
        assertEquals(30 + 10 - 3 - 2, f.state.getScore());

        assertTrue(controller.processUndo());
        assertSame(f.board.getPlayer(), entityAt(f.board, 1, 4));
        assertTrue(entityAt(f.board, 3, 1) instanceof Gem);
        assertNull(entityAt(f.board, 3, 4));
        assertEquals(1, f.state.getNumGems());
        assertEquals(3, f.state.getNumMoves());
        assertEquals(2, f.state.getMoveStack().getPopCount());
        assertEquals(30 + 10 - 3 - 4, f.state.getScore());

        assertTrue(controller.processUndo());
        assertSame(f.board.getPlayer(), entityAt(f.board, 1, 1));
        assertTrue(entityAt(f.board, 1, 3) instanceof Gem);
        assertTrue(entityAt(f.board, 3, 1) instanceof Gem);
        assertEquals(2, f.state.getNumGems());
        assertFalse(f.state.hasWon());
        assertEquals(3, f.state.getNumMoves());
        assertEquals(3, f.state.getMoveStack().getPopCount());
        assertTrue(f.state.getMoveStack().isEmpty());
        assertEquals(30 - 3 - 6, f.state.getScore());

        assertFalse(controller.processUndo());
        assertEquals(3, f.state.getMoveStack().getPopCount());
        assertEquals(3, f.state.getNumMoves());
        assertSame(f.board.getPlayer(), entityAt(f.board, 1, 1));
        assertTrue(entityAt(f.board, 1, 3) instanceof Gem);
        assertEquals(30 - 3 - 6, f.state.getScore());
    }

    @Test
    void scorePenalizesDeathsAndInvalidMovesDoNotAffectAnything() {
        final Fixture f = buildState(new String[] {
                "WWWWW",
                "WPGMW",
                "WWWWW"
        }, 2);
        final GameController controller = controllerFor(f.state);

        final MoveResult deadResult = controller.processMove(Direction.RIGHT);

        assertTrue(deadResult instanceof Dead);
        assertPosition(1, 3, ((Dead) deadResult).getMinePosition());
        assertTrue(entityAt(f.board, 1, 2) instanceof Gem);
        assertEquals(1, f.state.getNumGems());
        assertEquals(1, f.state.getNumMoves());
        assertEquals(1, f.state.getNumDeaths());
        assertEquals(1, f.state.getNumLives());
        assertTrue(f.state.getMoveStack().isEmpty());
        assertEquals(15 - 1 - 4, f.state.getScore());

        final MoveResult invalidResult = controller.processMove(Direction.LEFT);

        assertTrue(invalidResult instanceof Invalid);
        assertEquals(1, f.state.getNumMoves());
        assertEquals(1, f.state.getNumDeaths());
        assertEquals(1, f.state.getNumLives());
        assertEquals(0, f.state.getMoveStack().getPopCount());
        assertTrue(f.state.getMoveStack().isEmpty());
        assertEquals(15 - 1 - 4, f.state.getScore());
    }

    @Test
    void counterIncrementsReturnUpdatedValues() {
        final Fixture f = buildState(new String[] {
                "WWW",
                "WPW",
                "WWW"
        }, 3);

        assertEquals(1, f.state.incrementNumMoves());
        assertEquals(2, f.state.incrementNumMoves());
        assertEquals(2, f.state.getNumMoves());
        assertEquals(1, f.state.incrementNumDeaths());
        assertEquals(2, f.state.incrementNumDeaths());
        assertEquals(2, f.state.getNumDeaths());
    }
}
