package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GameControllerExtraLifeTest {

    private GameState newState(final int numLives) {
        final GameBoard board = TestFixtures.board("PL");
        assertEquals(1, board.getNumRows());
        assertEquals(2, board.getNumCols());
        assertTrue(TestFixtures.entityAt(board, 0, 0) instanceof Player);
        assertTrue(TestFixtures.entityAt(board, 0, 1) instanceof ExtraLife);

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
    @DisplayName("12_game_controller_extra_life-01")
    void tc12_game_controller_extra_life_01() {
        final GameState state = newState(2);
        assertFalse(state.hasUnlimitedLives());
        final GameController controller = controllerFor(state);
        final GameBoard board = state.getGameBoard();

        final MoveResult result = controller.processMove(Direction.RIGHT);
        assertTrue(result instanceof Alive);
        final Alive alive = (Alive) result;
        assertTrue(TestFixtures.sameCoords(alive.getNewPosition(), 0, 1));
        assertTrue(TestFixtures.containsCoords(alive.getCollectedExtraLives(), 0, 1));

        assertEquals(1, state.getNumMoves());
        assertEquals(0, state.getNumDeaths());
        assertEquals(3, state.getNumLives());
        assertEquals(3, state.getnumLives());
        assertFalse(state.hasUnlimitedLives());
        assertFalse(TestFixtures.entityAt(board, 0, 1) instanceof ExtraLife);
        assertEquals(1, state.getMoveStack().getMoves().size());
    }

    @Test
    @DisplayName("12_game_controller_extra_life-02")
    void tc12_game_controller_extra_life_02() {
        final GameState state = newState(-1);
        assertTrue(state.hasUnlimitedLives());
        final GameController controller = controllerFor(state);
        final GameBoard board = state.getGameBoard();

        final MoveResult result = controller.processMove(Direction.RIGHT);
        assertTrue(result instanceof Alive);
        final Alive alive = (Alive) result;
        assertTrue(TestFixtures.sameCoords(alive.getNewPosition(), 0, 1));
        assertTrue(TestFixtures.containsCoords(alive.getCollectedExtraLives(), 0, 1));

        assertEquals(1, state.getNumMoves());
        assertEquals(0, state.getNumDeaths());
        assertEquals(-1, state.getNumLives());
        assertTrue(state.hasUnlimitedLives());
        assertEquals(Integer.MAX_VALUE, state.getnumLives());
        assertFalse(TestFixtures.entityAt(board, 0, 1) instanceof ExtraLife);
        assertEquals(1, state.getMoveStack().getMoves().size());
    }
}
