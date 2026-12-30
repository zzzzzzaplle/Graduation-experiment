package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class KnightTest extends BaseTest {

    @Test
    void returnsAllEightMovesFromOpenCentralArea() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(9, 0, p1, p2);
        Knight knight = newKnight(p1);
        c.addInitialPiece(knight, 3, 3);
        JesonMor game = newGame(c);

        EList<Move> moves = knight.getAvailableMoves(game, place(3, 3));

        assertNotNull(moves);
        assertEquals(8, moves.size());
        assertHasMove(moves, 3, 3, 5, 4);
        assertHasMove(moves, 3, 3, 5, 2);
        assertHasMove(moves, 3, 3, 1, 4);
        assertHasMove(moves, 3, 3, 1, 2);
        assertHasMove(moves, 3, 3, 4, 5);
        assertHasMove(moves, 3, 3, 2, 5);
        assertHasMove(moves, 3, 3, 4, 1);
        assertHasMove(moves, 3, 3, 2, 1);
    }

    @Test
    void excludesMovesOutsideBoard() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 0, p1, p2);
        Knight knight = newKnight(p1);
        c.addInitialPiece(knight, 0, 0);
        JesonMor game = newGame(c);

        EList<Move> moves = knight.getAvailableMoves(game, place(0, 0));

        assertEquals(2, moves.size());
        assertHasMove(moves, 0, 0, 2, 1);
        assertHasMove(moves, 0, 0, 1, 2);
    }

    @Test
    void excludesMovesBlockedOnLegSquare() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(9, 0, p1, p2);
        Knight knight = newKnight(p1);
        c.addInitialPiece(knight, 3, 3);
        c.addInitialPiece(newKnight(p2), 4, 3);
        JesonMor game = newGame(c);

        EList<Move> moves = knight.getAvailableMoves(game, place(3, 3));

        assertEquals(6, moves.size());
        assertNoMove(moves, 3, 3, 5, 4);
        assertNoMove(moves, 3, 3, 5, 2);
        assertHasMove(moves, 3, 3, 1, 4);
        assertHasMove(moves, 3, 3, 4, 5);
    }

    @Test
    void excludesFriendlyOccupiedDestination() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(9, 0, p1, p2);
        Knight knight = newKnight(p1);
        c.addInitialPiece(knight, 3, 3);
        c.addInitialPiece(newKnight(p1), 5, 4);
        JesonMor game = newGame(c);

        EList<Move> moves = knight.getAvailableMoves(game, place(3, 3));

        assertEquals(7, moves.size());
        assertNoMove(moves, 3, 3, 5, 4);
        assertHasMove(moves, 3, 3, 5, 2);
    }

    @Test
    void allowsEnemyOccupiedDestinationOutsideProtection() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(9, 0, p1, p2);
        Knight knight = newKnight(p1);
        c.addInitialPiece(knight, 3, 3);
        c.addInitialPiece(newKnight(p2), 5, 4);
        JesonMor game = newGame(c);

        EList<Move> moves = knight.getAvailableMoves(game, place(3, 3));

        assertEquals(8, moves.size());
        assertHasMove(moves, 3, 3, 5, 4);
    }

    @Test
    void excludesEnemyCaptureDuringProtection() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(9, 3, p1, p2);
        Knight knight = newKnight(p1);
        c.addInitialPiece(knight, 3, 3);
        c.addInitialPiece(newKnight(p2), 5, 4);
        JesonMor game = newGame(c);
        game.setNumMoves(0);

        EList<Move> moves = knight.getAvailableMoves(game, place(3, 3));

        assertEquals(7, moves.size());
        assertNoMove(moves, 3, 3, 5, 4);
    }
}
