package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AliveSlideCollectAndUndoTest extends AbstractScenarioTest {

    @Test
    void aliveSlideCollectsItemsAndUndoRestoresBoardAndLives() {
        final Fixture f = buildState(new String[] {
                "WWWWWWW",
                "WP.GLGW",
                "WWWWWWW"
        }, 3);
        final GameController controller = controllerFor(f.state);

        final MoveResult result = controller.processMove(Direction.RIGHT);

        assertTrue(result instanceof Alive);
        final Alive alive = (Alive) result;
        assertPosition(1, 1, alive.getOrigPosition());
        assertPosition(1, 5, alive.getNewPosition());
        assertPositions(new int[][] { { 1, 3 }, { 1, 5 } }, alive.getCollectedGems());
        assertPositions(new int[][] { { 1, 4 } }, alive.getCollectedExtraLives());

        assertNull(entityAt(f.board, 1, 1));
        assertNull(entityAt(f.board, 1, 2));
        assertNull(entityAt(f.board, 1, 3));
        assertNull(entityAt(f.board, 1, 4));
        assertSame(f.board.getPlayer(), entityAt(f.board, 1, 5));

        assertEquals(0, f.state.getNumGems());
        assertEquals(0, f.board.getNumGems());
        assertTrue(f.state.hasWon());
        assertFalse(f.state.hasLost());
        assertEquals(1, f.state.getNumMoves());
        assertEquals(0, f.state.getNumDeaths());
        assertEquals(4, f.state.getNumLives());
        assertEquals(4, f.state.getnumLives());
        assertEquals(0, f.state.getMoveStack().getPopCount());
        assertFalse(f.state.getMoveStack().isEmpty());
        assertSame(alive, f.state.getMoveStack().peek());
        assertEquals(21 + 20 - 1, f.state.getScore());

        assertTrue(controller.processUndo());

        assertSame(f.board.getPlayer(), entityAt(f.board, 1, 1));
        assertNull(entityAt(f.board, 1, 2));
        assertTrue(entityAt(f.board, 1, 3) instanceof Gem);
        assertTrue(entityAt(f.board, 1, 4) instanceof ExtraLife);
        assertTrue(entityAt(f.board, 1, 5) instanceof Gem);

        assertEquals(2, f.state.getNumGems());
        assertFalse(f.state.hasWon());
        assertEquals(1, f.state.getNumMoves());
        assertEquals(3, f.state.getNumLives());
        assertEquals(1, f.state.getMoveStack().getPopCount());
        assertTrue(f.state.getMoveStack().isEmpty());
        assertEquals(21 - 1 - 2, f.state.getScore());

        assertFalse(controller.processUndo());
        assertEquals(1, f.state.getMoveStack().getPopCount());
        assertEquals(1, f.state.getNumMoves());
        assertEquals(3, f.state.getNumLives());
        assertSame(f.board.getPlayer(), entityAt(f.board, 1, 1));
        assertTrue(entityAt(f.board, 1, 3) instanceof Gem);
        assertEquals(21 - 1 - 2, f.state.getScore());
    }

    @Test
    void boardControllerMakesAliveMoveAndUndoesItDirectly() {
        final Fixture f = buildState(new String[] {
                "WWWWW",
                "WPG.W",
                "WWWWW"
        }, 3);
        final GameBoardController controller = Pa21Factory.eINSTANCE.createGameBoardController();
        controller.setGameBoard(f.board);

        final MoveResult result = controller.makeMove(Direction.RIGHT);
        assertTrue(result instanceof Alive);
        final Alive alive = (Alive) result;
        assertPosition(1, 1, alive.getOrigPosition());
        assertPosition(1, 3, alive.getNewPosition());
        assertPositions(new int[][] { { 1, 2 } }, alive.getCollectedGems());
        assertSame(f.board.getPlayer(), entityAt(f.board, 1, 3));
        assertNull(entityAt(f.board, 1, 1));
        assertNull(entityAt(f.board, 1, 2));

        controller.undoMove(alive);

        assertSame(f.board.getPlayer(), entityAt(f.board, 1, 1));
        assertTrue(entityAt(f.board, 1, 2) instanceof Gem);
        assertNull(entityAt(f.board, 1, 3));
    }
}
