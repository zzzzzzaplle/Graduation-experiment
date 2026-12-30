package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GameStateWinCheckTest {

    @Test
    @DisplayName("07_gamestate_win_check-01")
    void tc07_gamestate_win_check_01() {
        final GameBoard board = TestFixtures.board("..", "..");
        final GameState state = Pa21Factory.eINSTANCE.createGameState();
        state.setGameBoard(board);
        assertEquals(0, state.getNumGems());
        assertTrue(state.hasWon());
        assertEquals(0, state.getNumGems());
        assertEquals(0, state.getNumGems());
    }

    @Test
    @DisplayName("07_gamestate_win_check-02")
    void tc07_gamestate_win_check_02() {
        final GameBoard board = TestFixtures.board("G.", "..");
        final GameState state = Pa21Factory.eINSTANCE.createGameState();
        state.setGameBoard(board);
        assertEquals(1, state.getNumGems());
        assertFalse(state.hasWon());
        assertEquals(1, state.getNumGems());
        assertEquals(4, board.getNumRows() * board.getNumCols());
    }
}
