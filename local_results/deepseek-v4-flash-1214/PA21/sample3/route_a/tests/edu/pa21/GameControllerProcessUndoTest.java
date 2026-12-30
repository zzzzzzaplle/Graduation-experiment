package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GameControllerProcessUndoTest {

    private GameState newState(final GameBoard board, final int numLives) {
        final GameState state = Pa21Factory.eINSTANCE.createGameState();
        state.setGameBoard(board);
        assertSame(board, state.getGameBoard());
        final MoveStack moveStack = Pa21Factory.eINSTANCE.createMoveStack();
        state.setMoveStack(moveStack);
        assertTrue(state.getMoveStack().isEmpty());
        state.setNumLives(numLives);
        assertEquals(numLives, state.getNumLives());
        return state;
    }

    private GameController controllerFor(final GameState state) {
        final GameController controller = Pa21Factory.eINSTANCE.createGameController();
        controller.setGameState(state);
        assertSame(state, controller.getGameState());
        return controller;
    }

    @Test
    @DisplayName("13_game_controller_process_undo-01")
    void tc13_game_controller_process_undo_01() {
        final GameBoard board = TestFixtures.board("PGL");
        assertEquals(1, board.getNumRows());
        assertEquals(3, board.getNumCols());
        assertTrue(TestFixtures.entityAt(board, 0, 0) instanceof Player);
        assertTrue(TestFixtures.entityAt(board, 0, 1) instanceof Gem);
        assertTrue(TestFixtures.entityAt(board, 0, 2) instanceof ExtraLife);
        final GameState state = newState(board, 2);
        final GameController controller = controllerFor(state);

        final MoveResult move = controller.processMove(Direction.RIGHT);
        assertTrue(move instanceof Alive);
        final Alive alive = (Alive) move;
        assertTrue(TestFixtures.sameCoords(alive.getNewPosition(), 0, 2));
        assertTrue(TestFixtures.containsCoords(alive.getCollectedGems(), 0, 1));
        assertTrue(TestFixtures.containsCoords(alive.getCollectedExtraLives(), 0, 2));
        assertEquals(1, state.getNumMoves());
        assertEquals(3, state.getNumLives());
        assertEquals(1, state.getMoveStack().getMoves().size());
        assertTrue(TestFixtures.entityAt(board, 0, 2) instanceof Player);
        assertFalse(TestFixtures.entityAt(board, 0, 1) instanceof Gem);
        assertFalse(TestFixtures.entityAt(board, 0, 2) instanceof ExtraLife);

        assertTrue(controller.processUndo());
        assertEquals(1, state.getMoveStack().getPopCount());
        assertTrue(state.getMoveStack().isEmpty());
        assertEquals(1, state.getNumMoves());
        assertEquals(2, state.getNumLives());
        assertEquals(0, state.getNumDeaths());
        assertTrue(TestFixtures.entityAt(board, 0, 0) instanceof Player);
        assertTrue(TestFixtures.entityAt(board, 0, 1) instanceof Gem);
        assertTrue(TestFixtures.entityAt(board, 0, 2) instanceof ExtraLife);

        assertFalse(controller.processUndo());
        assertEquals(1, state.getMoveStack().getPopCount());
        assertEquals(1, state.getNumMoves());
        assertEquals(2, state.getNumLives());
        assertTrue(TestFixtures.entityAt(board, 0, 0) instanceof Player);
        assertTrue(TestFixtures.entityAt(board, 0, 1) instanceof Gem);
        assertTrue(TestFixtures.entityAt(board, 0, 2) instanceof ExtraLife);
    }

    @Test
    @DisplayName("13_game_controller_process_undo-03")
    void tc13_game_controller_process_undo_03() {
        final GameBoard board = TestFixtures.board("PG");
        assertEquals(1, board.getNumRows());
        assertEquals(2, board.getNumCols());
        assertTrue(TestFixtures.entityAt(board, 0, 0) instanceof Player);
        assertTrue(TestFixtures.entityAt(board, 0, 1) instanceof Gem);
        final GameState state = newState(board, 3);
        final GameController controller = controllerFor(state);

        assertFalse(controller.processUndo());
        assertEquals(0, state.getMoveStack().getPopCount());
        assertEquals(0, state.getNumMoves());
        assertEquals(3, state.getNumLives());
        assertTrue(TestFixtures.entityAt(board, 0, 0) instanceof Player);
        assertTrue(TestFixtures.entityAt(board, 0, 1) instanceof Gem);
    }

    @Test
    @DisplayName("13_game_controller_process_undo-02")
    void tc13_game_controller_process_undo_02() {
        final GameBoard board = TestFixtures.board("PL");
        assertEquals(1, board.getNumRows());
        assertEquals(2, board.getNumCols());
        assertTrue(TestFixtures.entityAt(board, 0, 0) instanceof Player);
        assertTrue(TestFixtures.entityAt(board, 0, 1) instanceof ExtraLife);
        final GameState state = newState(board, -1);
        assertTrue(state.hasUnlimitedLives());
        final GameController controller = controllerFor(state);

        final MoveResult move = controller.processMove(Direction.RIGHT);
        assertTrue(move instanceof Alive);
        final Alive alive = (Alive) move;
        assertTrue(TestFixtures.sameCoords(alive.getNewPosition(), 0, 1));
        assertTrue(TestFixtures.containsCoords(alive.getCollectedExtraLives(), 0, 1));
        assertEquals(1, state.getNumMoves());
        assertEquals(-1, state.getNumLives());
        assertTrue(state.hasUnlimitedLives());
        assertEquals(1, state.getMoveStack().getMoves().size());
        assertTrue(TestFixtures.entityAt(board, 0, 1) instanceof Player);

        assertTrue(controller.processUndo());
        assertEquals(1, state.getMoveStack().getPopCount());
        assertTrue(state.getMoveStack().isEmpty());
        assertEquals(1, state.getNumMoves());
        assertEquals(-1, state.getNumLives());
        assertTrue(state.hasUnlimitedLives());
        assertEquals(Integer.MAX_VALUE, state.getnumLives());
        assertTrue(TestFixtures.entityAt(board, 0, 0) instanceof Player);
        assertTrue(TestFixtures.entityAt(board, 0, 1) instanceof ExtraLife);
    }
}
