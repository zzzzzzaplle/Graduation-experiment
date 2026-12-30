package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GameControllerProcessMoveTest {

    private GameController newController(final GameState state) {
        final GameController controller = Pa21Factory.eINSTANCE.createGameController();
        controller.setGameState(state);
        assertSame(state, controller.getGameState());
        return controller;
    }

    private GameState newState() {
        final GameBoard board = TestFixtures.board("WGW", "WPW", "WMW");
        assertEquals(3, board.getNumRows());
        assertEquals(3, board.getNumCols());
        assertTrue(TestFixtures.entityAt(board, 0, 1) instanceof Gem);
        assertTrue(TestFixtures.entityAt(board, 2, 1) instanceof Mine);
        assertTrue(TestFixtures.entityAt(board, 1, 1) instanceof Player);

        final GameState state = Pa21Factory.eINSTANCE.createGameState();
        state.setGameBoard(board);
        assertSame(board, state.getGameBoard());
        final MoveStack moveStack = Pa21Factory.eINSTANCE.createMoveStack();
        state.setMoveStack(moveStack);
        assertTrue(state.getMoveStack().isEmpty());
        state.setNumLives(3);
        assertEquals(3, state.getNumLives());
        state.setInitialNumOfGems(1);
        assertEquals(1, state.getInitialNumOfGems());
        return state;
    }

    @Test
    @DisplayName("11_game_controller_process_move-01")
    void tc11_game_controller_process_move_01() {
        final GameState state = newState();
        final GameController controller = newController(state);
        final GameBoard board = state.getGameBoard();

        final MoveResult result = controller.processMove(Direction.LEFT);
        assertTrue(result instanceof Invalid);
        assertTrue(TestFixtures.sameCoords(result.getNewPosition(), 1, 1));

        assertEquals(0, state.getNumMoves());
        assertEquals(0, state.getNumDeaths());
        assertEquals(3, state.getNumLives());
        assertTrue(state.getMoveStack().isEmpty());
        assertEquals(1, state.getNumGems());
        assertTrue(TestFixtures.entityAt(board, 1, 1) instanceof Player);
    }

    @Test
    @DisplayName("11_game_controller_process_move-02")
    void tc11_game_controller_process_move_02() {
        final GameState state = newState();
        final GameController controller = newController(state);
        final GameBoard board = state.getGameBoard();

        final MoveResult result = controller.processMove(Direction.DOWN);
        assertTrue(result instanceof Dead);
        final Dead dead = (Dead) result;
        assertTrue(TestFixtures.sameCoords(dead.getMinePosition(), 2, 1));
        assertTrue(TestFixtures.sameCoords(dead.getNewPosition(), 1, 1));

        assertEquals(1, state.getNumMoves());
        assertEquals(1, state.getNumDeaths());
        assertEquals(2, state.getNumLives());
        assertTrue(state.getMoveStack().isEmpty());
        assertEquals(1, state.getNumGems());
        assertTrue(TestFixtures.entityAt(board, 1, 1) instanceof Player);
    }

    @Test
    @DisplayName("11_game_controller_process_move-03")
    void tc11_game_controller_process_move_03() {
        final GameState state = newState();
        final GameController controller = newController(state);
        final GameBoard board = state.getGameBoard();

        final MoveResult result = controller.processMove(Direction.UP);
        assertTrue(result instanceof Alive);
        assertTrue(TestFixtures.sameCoords(result.getNewPosition(), 0, 1));

        assertEquals(1, state.getNumMoves());
        assertEquals(0, state.getNumDeaths());
        assertEquals(3, state.getNumLives());
        assertEquals(1, state.getMoveStack().getMoves().size());
        assertSame(result, state.getMoveStack().getMoves().get(0));
        assertEquals(0, state.getMoveStack().getPopCount());
        assertEquals(0, state.getNumGems());
        assertTrue(TestFixtures.entityAt(board, 0, 1) instanceof Player);
    }
}
