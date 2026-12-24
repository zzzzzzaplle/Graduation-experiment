package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GameStateTest {

    private Position position(int row, int col) {
        Position p = Pa21Factory.eINSTANCE.createPosition();
        p.setRow(row);
        p.setCol(col);
        return p;
    }

    private EntityCell entityCell(int row, int col, Entity entity) {
        EntityCell c = Pa21Factory.eINSTANCE.createEntityCell();
        c.setPosition(position(row, col));
        if (entity != null) {
            c.setEntity(entity);
        }
        return c;
    }

    private GameBoard boardWithGems(int rows, int cols, int gemCount) {
        GameBoard board = Pa21Factory.eINSTANCE.createGameBoard();
        board.setNumRows(rows);
        board.setNumCols(cols);
        Cell[][] cells = new Cell[rows][cols];
        int placed = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Entity e = null;
                if (placed < gemCount) {
                    e = Pa21Factory.eINSTANCE.createGem();
                    placed++;
                }
                cells[r][c] = entityCell(r, c, e);
            }
        }
        board.setBoard(cells);
        return board;
    }

    private GameState state(int lives, int initialGems, GameBoard board) {
        GameState s = Pa21Factory.eINSTANCE.createGameState();
        s.setGameBoard(board);
        s.setMoveStack(Pa21Factory.eINSTANCE.createMoveStack());
        s.setNumLives(lives);
        s.setInitialNumOfGems(initialGems);
        return s;
    }

    @Test
    void hasWonTrueWhenNoGemsRemain() {
        GameState s = state(3, 0, boardWithGems(2, 2, 0));
        assertTrue(s.hasWon());
    }

    @Test
    void hasWonFalseWhenGemsRemain() {
        GameState s = state(3, 1, boardWithGems(2, 2, 1));
        assertFalse(s.hasWon());
    }

    @Test
    void hasLostTrueWhenFiniteLivesReachZero() {
        GameState s = state(0, 0, boardWithGems(1, 1, 0));
        assertTrue(s.hasLost());
    }

    @Test
    void hasLostFalseWhenFiniteLivesPositive() {
        GameState s = state(1, 0, boardWithGems(1, 1, 0));
        assertFalse(s.hasLost());
    }

    @Test
    void hasLostFalseInUnlimitedLivesMode() {
        GameState s = state(-1, 0, boardWithGems(1, 1, 0));
        assertFalse(s.hasLost());
    }

    @Test
    void getScoreFollowsFormula() {
        GameState s = state(3, 3, boardWithGems(2, 2, 1));
        s.setNumMoves(5);
        s.setNumDeaths(2);
        s.getMoveStack().setPopCount(1);

        int expected = 2 * 2 + ((3 - 1) * 10) - 5 - (1 * 2) - (2 * 4);
        assertEquals(expected, s.getScore());
    }

    @Test
    void getScoreWithNoPenalties() {
        GameState s = state(3, 1, boardWithGems(1, 3, 0));
        assertEquals(3 + 10, s.getScore());
    }

    @Test
    void increaseNumLivesIncreasesFiniteLives() {
        GameState s = state(3, 0, boardWithGems(1, 1, 0));
        assertEquals(5, s.increaseNumLives(2));
        assertEquals(5, s.getNumLives());
    }

    @Test
    void increaseNumLivesLeavesUnlimitedModeUnchanged() {
        GameState s = state(-1, 0, boardWithGems(1, 1, 0));
        assertEquals(-1, s.increaseNumLives(5));
        assertEquals(-1, s.getNumLives());
    }

    @Test
    void decreaseNumLivesReducesFiniteLives() {
        GameState s = state(5, 0, boardWithGems(1, 1, 0));
        assertEquals(3, s.decreaseNumLives(2));
        assertEquals(3, s.getNumLives());
    }

    @Test
    void decreaseNumLivesFloorsAtZero() {
        GameState s = state(2, 0, boardWithGems(1, 1, 0));
        assertEquals(0, s.decreaseNumLives(5));
        assertEquals(0, s.getNumLives());
    }

    @Test
    void decreaseNumLivesLeavesUnlimitedModeUnchanged() {
        GameState s = state(-1, 0, boardWithGems(1, 1, 0));
        assertEquals(-1, s.decreaseNumLives(3));
        assertEquals(-1, s.getNumLives());
    }

    @Test
    void decrementNumLivesReducesByOne() {
        GameState s = state(2, 0, boardWithGems(1, 1, 0));
        assertEquals(1, s.decrementNumLives());
    }

    @Test
    void decrementNumLivesFloorsAtZero() {
        GameState s = state(0, 0, boardWithGems(1, 1, 0));
        assertEquals(0, s.decrementNumLives());
        assertEquals(0, s.getNumLives());
    }

    @Test
    void decrementNumLivesLeavesUnlimitedModeUnchanged() {
        GameState s = state(-1, 0, boardWithGems(1, 1, 0));
        assertEquals(-1, s.decrementNumLives());
    }

    @Test
    void incrementNumMovesIncrementsAndReturnsNewValue() {
        GameState s = state(3, 0, boardWithGems(1, 1, 0));
        s.setNumMoves(2);
        assertEquals(3, s.incrementNumMoves());
        assertEquals(3, s.getNumMoves());
    }

    @Test
    void incrementNumDeathsIncrementsAndReturnsNewValue() {
        GameState s = state(3, 0, boardWithGems(1, 1, 0));
        s.setNumDeaths(4);
        assertEquals(5, s.incrementNumDeaths());
        assertEquals(5, s.getNumDeaths());
    }

    @Test
    void hasUnlimitedLivesTrueForNegativeLives() {
        GameState s = state(-1, 0, boardWithGems(1, 1, 0));
        assertTrue(s.hasUnlimitedLives());
        s.setNumLives(-7);
        assertTrue(s.hasUnlimitedLives());
    }

    @Test
    void hasUnlimitedLivesFalseForNonNegativeLives() {
        GameState s = state(0, 0, boardWithGems(1, 1, 0));
        assertFalse(s.hasUnlimitedLives());
        s.setNumLives(3);
        assertFalse(s.hasUnlimitedLives());
    }

    @Test
    void getnumLivesReturnsIntegerMaxInUnlimitedMode() {
        GameState s = state(-1, 0, boardWithGems(1, 1, 0));
        assertEquals(Integer.MAX_VALUE, s.getnumLives());
    }

    @Test
    void getnumLivesReturnsFiniteCount() {
        GameState s = state(4, 0, boardWithGems(1, 1, 0));
        assertEquals(4, s.getnumLives());
    }

    @Test
    void getNumGemsDelegatesToBoard() {
        GameState s = state(3, 2, boardWithGems(2, 2, 2));
        assertEquals(2, s.getNumGems());
    }

    @Test
    void getGameBoardViewReferencesSameBoard() {
        GameBoard board = boardWithGems(2, 2, 1);
        GameState s = state(3, 1, board);

        GameBoardView view = s.getGameBoardView();

        assertNotNull(view);
        assertSame(board, view.getGameBoard());
        assertSame(board, s.getGameBoard());
    }
}
