package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class ArcherTest extends BaseTest {

    @Test
    void returnsAllOrthogonalMovesOnEmptyBoard() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(7, 0, p1, p2);
        Archer archer = newArcher(p1);
        c.addInitialPiece(archer, 2, 2);
        JesonMor game = newGame(c);

        EList<Move> moves = archer.getAvailableMoves(game, place(2, 2));

        assertNotNull(moves);
        assertEquals(12, moves.size());
        assertHasMove(moves, 2, 2, 0, 2);
        assertHasMove(moves, 2, 2, 6, 2);
        assertHasMove(moves, 2, 2, 2, 0);
        assertHasMove(moves, 2, 2, 2, 6);
        assertNoMove(moves, 2, 2, 3, 3);
    }

    @Test
    void friendlyPieceAtDestinationCannotBeCapturedAndBlocksPathBeyondIt() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(7, 0, p1, p2);
        Archer archer = newArcher(p1);
        c.addInitialPiece(archer, 2, 2);
        c.addInitialPiece(newKnight(p1), 3, 2);
        JesonMor game = newGame(c);

        EList<Move> moves = archer.getAvailableMoves(game, place(2, 2));

        assertEquals(8, moves.size());
        assertNoMove(moves, 2, 2, 3, 2);
        assertNoMove(moves, 2, 2, 4, 2);
        assertNoMove(moves, 2, 2, 6, 2);
        assertHasMove(moves, 2, 2, 1, 2);
        assertHasMove(moves, 2, 2, 0, 2);
    }

    @Test
    void adjacentEnemyWithoutScreenCannotBeCaptured() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(7, 0, p1, p2);
        Archer archer = newArcher(p1);
        c.addInitialPiece(archer, 2, 2);
        c.addInitialPiece(newKnight(p2), 3, 2);
        JesonMor game = newGame(c);

        EList<Move> moves = archer.getAvailableMoves(game, place(2, 2));

        assertEquals(8, moves.size());
        assertNoMove(moves, 2, 2, 3, 2);
        assertNoMove(moves, 2, 2, 4, 2);
        assertNoMove(moves, 2, 2, 5, 2);
    }

    @Test
    void enemyCanBeCapturedWithExactlyOneScreenOutsideProtection() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(7, 0, p1, p2);
        Archer archer = newArcher(p1);
        c.addInitialPiece(archer, 2, 2);
        c.addInitialPiece(newKnight(p1), 3, 2);
        c.addInitialPiece(newKnight(p2), 5, 2);
        JesonMor game = newGame(c);

        EList<Move> moves = archer.getAvailableMoves(game, place(2, 2));

        assertEquals(9, moves.size());
        assertHasMove(moves, 2, 2, 5, 2);
        assertNoMove(moves, 2, 2, 3, 2);
        assertNoMove(moves, 2, 2, 4, 2);
        assertNoMove(moves, 2, 2, 6, 2);
    }

    @Test
    void enemyCaptureExcludedDuringProtection() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(7, 3, p1, p2);
        Archer archer = newArcher(p1);
        c.addInitialPiece(archer, 2, 2);
        c.addInitialPiece(newKnight(p1), 3, 2);
        c.addInitialPiece(newKnight(p2), 5, 2);
        JesonMor game = newGame(c);
        game.setNumMoves(0);

        EList<Move> moves = archer.getAvailableMoves(game, place(2, 2));

        assertEquals(8, moves.size());
        assertNoMove(moves, 2, 2, 5, 2);
        assertHasMove(moves, 2, 2, 0, 2);
    }

    @Test
    void verticalCaptureWithOneScreenIsLegal() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(7, 0, p1, p2);
        Archer archer = newArcher(p1);
        c.addInitialPiece(archer, 2, 2);
        c.addInitialPiece(newKnight(p1), 2, 4);
        c.addInitialPiece(newKnight(p2), 2, 6);
        JesonMor game = newGame(c);

        EList<Move> moves = archer.getAvailableMoves(game, place(2, 2));

        assertHasMove(moves, 2, 2, 2, 6);
        assertNoMove(moves, 2, 2, 2, 4);
    }
}
