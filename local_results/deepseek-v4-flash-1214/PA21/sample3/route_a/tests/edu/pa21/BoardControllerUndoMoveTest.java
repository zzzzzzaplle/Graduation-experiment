package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BoardControllerUndoMoveTest {

    private GameBoardController controllerFor(final GameBoard board) {
        final GameBoardController controller = Pa21Factory.eINSTANCE.createGameBoardController();
        controller.setGameBoard(board);
        assertSame(board, controller.getGameBoard());
        return controller;
    }

    @Test
    @DisplayName("10_board_controller_undo_move-01")
    void tc10_board_controller_undo_move_01() {
        final GameBoard board = TestFixtures.board("P.");
        final GameBoardController controller = controllerFor(board);

        final MoveResult result = controller.makeMove(Direction.RIGHT);
        assertTrue(result instanceof Alive);
        final Alive alive = (Alive) result;
        assertTrue(TestFixtures.sameCoords(alive.getOrigPosition(), 0, 0));
        assertTrue(TestFixtures.sameCoords(alive.getNewPosition(), 0, 1));
        assertTrue(alive.getCollectedGems().isEmpty());
        assertTrue(alive.getCollectedExtraLives().isEmpty());
        assertTrue(TestFixtures.entityAt(board, 0, 1) instanceof Player);

        controller.undoMove(alive);
        assertTrue(TestFixtures.entityAt(board, 0, 0) instanceof Player);
        assertNull(TestFixtures.entityAt(board, 0, 1));
    }

    @Test
    @DisplayName("10_board_controller_undo_move-02")
    void tc10_board_controller_undo_move_02() {
        final GameBoard board = TestFixtures.board("PGL.");
        final GameBoardController controller = controllerFor(board);

        final MoveResult result = controller.makeMove(Direction.RIGHT);
        assertTrue(result instanceof Alive);
        final Alive alive = (Alive) result;
        assertTrue(TestFixtures.sameCoords(alive.getOrigPosition(), 0, 0));
        assertTrue(TestFixtures.sameCoords(alive.getNewPosition(), 0, 3));
        assertTrue(TestFixtures.containsCoords(alive.getCollectedGems(), 0, 1));
        assertTrue(TestFixtures.containsCoords(alive.getCollectedExtraLives(), 0, 2));
        assertTrue(TestFixtures.entityAt(board, 0, 3) instanceof Player);
        assertNull(TestFixtures.entityAt(board, 0, 1));
        assertNull(TestFixtures.entityAt(board, 0, 2));

        controller.undoMove(alive);
        assertTrue(TestFixtures.entityAt(board, 0, 0) instanceof Player);
        assertTrue(TestFixtures.entityAt(board, 0, 1) instanceof Gem);
        assertTrue(TestFixtures.entityAt(board, 0, 2) instanceof ExtraLife);
        assertNull(TestFixtures.entityAt(board, 0, 3));
    }
}
