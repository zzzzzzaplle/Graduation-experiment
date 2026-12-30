package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BoardControllerMakeMoveTest {

    private GameBoardController controllerFor(final GameBoard board) {
        final GameBoardController controller = Pa21Factory.eINSTANCE.createGameBoardController();
        controller.setGameBoard(board);
        assertSame(board, controller.getGameBoard());
        return controller;
    }

    @Test
    @DisplayName("09_board_controller_make_move-01")
    void tc09_board_controller_make_move_01() {
        final GameBoard board = TestFixtures.board("PGM");
        final GameBoardController controller = controllerFor(board);

        final MoveResult result = controller.makeMove(Direction.RIGHT);
        assertTrue(result instanceof Dead);
        final Dead dead = (Dead) result;
        assertTrue(TestFixtures.sameCoords(dead.getOrigPosition(), 0, 0));
        assertTrue(TestFixtures.sameCoords(dead.getNewPosition(), 0, 0));
        assertTrue(TestFixtures.sameCoords(dead.getMinePosition(), 0, 2));

        assertTrue(TestFixtures.entityAt(board, 0, 0) instanceof Player);
        assertTrue(TestFixtures.entityAt(board, 0, 1) instanceof Gem);
        assertTrue(TestFixtures.entityAt(board, 0, 2) instanceof Mine);
    }

    @Test
    @DisplayName("09_board_controller_make_move-02")
    void tc09_board_controller_make_move_02() {
        final GameBoard board = TestFixtures.board("PW");
        final GameBoardController controller = controllerFor(board);

        final MoveResult result = controller.makeMove(Direction.RIGHT);
        assertTrue(result instanceof Invalid);
        assertTrue(TestFixtures.sameCoords(result.getNewPosition(), 0, 0));

        assertTrue(TestFixtures.entityAt(board, 0, 0) instanceof Player);
        assertTrue(board.getCell1(0, 1) instanceof Wall);
    }

    @Test
    @DisplayName("09_board_controller_make_move-03")
    void tc09_board_controller_make_move_03() {
        final GameBoard board = TestFixtures.board("PG");
        final GameBoardController controller = controllerFor(board);

        final MoveResult result = controller.makeMove(Direction.RIGHT);
        assertTrue(result instanceof Alive);
        final Alive alive = (Alive) result;
        assertTrue(TestFixtures.sameCoords(alive.getOrigPosition(), 0, 0));
        assertTrue(TestFixtures.sameCoords(alive.getNewPosition(), 0, 1));
        assertTrue(TestFixtures.containsCoords(alive.getCollectedGems(), 0, 1));

        assertTrue(TestFixtures.entityAt(board, 0, 1) instanceof Player);
        assertFalse(TestFixtures.entityAt(board, 0, 1) instanceof Gem);
        assertTrue(alive.getCollectedExtraLives().isEmpty());
    }

    @Test
    @DisplayName("09_board_controller_make_move-04")
    void tc09_board_controller_make_move_04() {
        final GameBoard board = TestFixtures.board("PLS");
        final GameBoardController controller = controllerFor(board);

        final MoveResult result = controller.makeMove(Direction.RIGHT);
        assertTrue(result instanceof Alive);
        final Alive alive = (Alive) result;
        assertTrue(TestFixtures.sameCoords(alive.getOrigPosition(), 0, 0));
        assertTrue(TestFixtures.sameCoords(alive.getNewPosition(), 0, 2));
        assertTrue(TestFixtures.containsCoords(alive.getCollectedExtraLives(), 0, 1));

        assertTrue(board.getCell1(0, 2) instanceof StopCell);
        assertTrue(TestFixtures.entityAt(board, 0, 2) instanceof Player);
        assertFalse(TestFixtures.entityAt(board, 0, 1) instanceof ExtraLife);
        assertTrue(alive.getCollectedGems().isEmpty());
    }
}
