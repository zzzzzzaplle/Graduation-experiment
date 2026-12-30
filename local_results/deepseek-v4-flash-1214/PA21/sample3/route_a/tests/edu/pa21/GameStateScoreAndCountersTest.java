package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GameStateScoreAndCountersTest {

    @Test
    @DisplayName("06_gamestate_score_and_counters-01")
    void tc06_gamestate_score_and_counters_01() {
        final GameBoard board = TestFixtures.board("G..", "...", "...");
        final GameState state = Pa21Factory.eINSTANCE.createGameState();
        state.setGameBoard(board);
        assertSame(board, state.getGameBoard());
        assertEquals(1, state.getNumGems());

        state.setInitialNumOfGems(2);
        assertEquals(2, state.getInitialNumOfGems());

        final MoveStack moveStack = Pa21Factory.eINSTANCE.createMoveStack();
        moveStack.setPopCount(1);
        state.setMoveStack(moveStack);
        assertSame(moveStack, state.getMoveStack());
        assertEquals(1, state.getMoveStack().getPopCount());

        state.setNumLives(3);
        assertEquals(3, state.getNumLives());

        assertEquals(1, state.incrementNumMoves());
        assertEquals(1, state.getNumMoves());
        assertEquals(2, state.incrementNumMoves());
        assertEquals(2, state.getNumMoves());
        assertEquals(1, state.incrementNumDeaths());
        assertEquals(1, state.getNumDeaths());

        assertEquals(1, state.getNumGems());
        assertEquals(1, state.getNumGems());

        assertEquals(11, state.getScore());
        assertEquals(11, state.getScore());
        assertEquals(1, state.getNumGems());

        final GameBoardView view = state.getGameBoardView();
        assertNotNull(view);
        assertSame(state.getGameBoard(), view.getGameBoard());
        assertEquals(11, state.getScore());
        assertSame(board, state.getGameBoard());
    }
}
