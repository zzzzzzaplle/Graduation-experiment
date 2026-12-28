package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class JesonMorTest extends BaseTest {

    @Test
    void getAvailableMovesAggregatesAllMovesOfPlayersPieces() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(7, 0, p1, p2);
        c.addInitialPiece(newKnight(p1), 1, 1);
        c.addInitialPiece(newKnight(p1), 5, 5);
        c.addInitialPiece(newKnight(p2), 0, 6);
        JesonMor game = newGame(c);

        EList<Move> moves = game.getAvailableMoves(p1);

        assertNotNull(moves);
        assertEquals(8, moves.size());
        assertHasMove(moves, 1, 1, 3, 2);
        assertHasMove(moves, 1, 1, 3, 0);
        assertHasMove(moves, 1, 1, 2, 3);
        assertHasMove(moves, 1, 1, 0, 3);
        assertHasMove(moves, 5, 5, 3, 6);
        assertHasMove(moves, 5, 5, 3, 4);
        assertHasMove(moves, 5, 5, 4, 3);
        assertHasMove(moves, 5, 5, 6, 3);
        assertNoMove(moves, 0, 6, 2, 5);
    }

    @Test
    void getAvailableMovesReturnsEmptyWhenPlayerHasNoPieces() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 0, p1, p2);
        c.addInitialPiece(newKnight(p2), 0, 0);
        JesonMor game = newGame(c);

        EList<Move> moves = game.getAvailableMoves(p1);

        assertNotNull(moves);
        assertTrue(moves.isEmpty());
    }

    @Test
    void movePieceUpdatesSourceDestinationAndNumMoves() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 0, p1, p2);
        Knight moving = newKnight(p1);
        Knight otherP1 = newKnight(p1);
        Knight otherP2 = newKnight(p2);
        c.addInitialPiece(moving, 1, 1);
        c.addInitialPiece(otherP1, 0, 3);
        c.addInitialPiece(otherP2, 4, 4);
        JesonMor game = newGame(c);
        game.setNumMoves(2);

        game.movePiece(move(1, 1, 3, 2));

        assertNull(game.getPiece(1, 1));
        assertSame(moving, game.getPiece(3, 2));
        assertSame(otherP1, game.getPiece(0, 3));
        assertSame(otherP2, game.getPiece(4, 4));
        assertEquals(3, game.getNumMoves());
        assertEquals(0, p1.getScore());
        assertEquals(0, p2.getScore());
    }

    @Test
    void movePieceReplacesCapturedDestinationPiece() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 0, p1, p2);
        Knight moving = newKnight(p1);
        Knight victim = newKnight(p2);
        c.addInitialPiece(moving, 1, 1);
        c.addInitialPiece(victim, 3, 2);
        JesonMor game = newGame(c);

        game.movePiece(move(1, 1, 3, 2));

        assertNull(game.getPiece(1, 1));
        assertSame(moving, game.getPiece(3, 2));
        assertEquals(1, game.getNumMoves());
    }

    @Test
    void updateScoreAddsManhattanDistance() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(7, 0, p1, p2);
        Knight k = newKnight(p1);
        c.addInitialPiece(k, 0, 0);
        JesonMor game = newGame(c);
        p1.setScore(10);
        p2.setScore(7);

        game.updateScore(p1, k, move(0, 0, 3, 4));

        assertEquals(17, p1.getScore());
        assertEquals(7, p2.getScore());
    }

    @Test
    void updateScoreHandlesNegativeDisplacements() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(7, 0, p1, p2);
        Knight k = newKnight(p1);
        c.addInitialPiece(k, 4, 4);
        JesonMor game = newGame(c);

        game.updateScore(p1, k, move(4, 4, 1, 2));

        assertEquals(5, p1.getScore());
    }

    @Test
    void getWinnerReturnsNullWhileProtectionActive() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 2, p1, p2);
        Knight knight = newKnight(p1);
        c.addInitialPiece(knight, 4, 3);
        c.addInitialPiece(newKnight(p2), 0, 0);
        JesonMor game = newGame(c);
        game.setNumMoves(1);

        assertNull(game.getWinner(p1, knight, move(2, 2, 4, 3)));
    }

    @Test
    void getWinnerKnightLeavingCentralSquareWinsWhenProtectionEnds() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 2, p1, p2);
        Knight knight = newKnight(p1);
        c.addInitialPiece(knight, 4, 3);
        c.addInitialPiece(newKnight(p2), 0, 0);
        JesonMor game = newGame(c);
        game.setNumMoves(1);

        assertNull(game.getWinner(p1, knight, move(2, 2, 4, 3)));

        game.setNumMoves(2);
        assertSame(p1, game.getWinner(p1, knight, move(2, 2, 4, 3)));
    }

    @Test
    void getWinnerArcherLeavingCentralSquareDoesNotWin() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 0, p1, p2);
        Archer archer = newArcher(p1);
        c.addInitialPiece(archer, 4, 2);
        c.addInitialPiece(newKnight(p2), 0, 0);
        JesonMor game = newGame(c);
        game.setNumMoves(1);

        assertNull(game.getWinner(p1, archer, move(2, 2, 4, 2)));
    }

    @Test
    void getWinnerKnightNotMovingFromCentralSquareDoesNotWin() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 0, p1, p2);
        Knight knight = newKnight(p1);
        c.addInitialPiece(knight, 2, 1);
        c.addInitialPiece(newKnight(p2), 4, 4);
        JesonMor game = newGame(c);
        game.setNumMoves(1);

        assertNull(game.getWinner(p1, knight, move(0, 0, 2, 1)));
    }

    @Test
    void getWinnerOpponentEliminationWinsRegardlessOfPieceType() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 0, p1, p2);
        Archer archer = newArcher(p1);
        c.addInitialPiece(archer, 3, 2);
        JesonMor game = newGame(c);
        game.setNumMoves(1);

        assertSame(p1, game.getWinner(p1, archer, move(1, 1, 3, 2)));
    }

    @Test
    void getWinnerOpponentEliminationBlockedDuringProtection() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 3, p1, p2);
        Knight knight = newKnight(p1);
        c.addInitialPiece(knight, 3, 2);
        JesonMor game = newGame(c);
        game.setNumMoves(2);

        assertNull(game.getWinner(p1, knight, move(1, 1, 3, 2)));

        game.setNumMoves(3);
        assertSame(p1, game.getWinner(p1, knight, move(1, 1, 3, 2)));
    }

    @Test
    void startEndsImmediatelyOnDeadlockDuringProtectionAndTieGoesToCurrentPlayer() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 5, p1, p2);
        c.addInitialPiece(newKnight(p1), 0, 0);
        c.addInitialPiece(newKnight(p2), 1, 0);
        c.addInitialPiece(newKnight(p2), 0, 1);
        JesonMor game = newGame(c);

        assertSame(p1, game.start());
    }

    @Test
    void startEndsOnDeadlockDuringProtectionWithHigherScoreWinning() {
        Player p1 = newConsolePlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 10, p1, p2);
        c.addInitialPiece(newArcher(p1), 4, 4);
        c.addInitialPiece(newKnight(p1), 1, 0);
        c.addInitialPiece(newKnight(p1), 0, 1);
        c.addInitialPiece(newKnight(p2), 0, 0);
        JesonMor game = newGame(c);

        InputStream origIn = System.in;
        PrintStream origOut = System.out;
        try {
            System.setIn(new ByteArrayInputStream("e5->a5\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(new ByteArrayOutputStream()));

            assertSame(p1, game.start());
            assertEquals(4, p1.getScore());
            assertEquals(0, p2.getScore());
            assertEquals(1, game.getNumMoves());
            assertNotNull(game.getPiece(0, 4));
            assertNull(game.getPiece(4, 4));
        } finally {
            System.setIn(origIn);
            System.setOut(origOut);
        }
    }

    @Test
    void startReturnsWinnerAndUpdatesStateAfterEliminationMove() {
        Player p1 = newConsolePlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 0, p1, p2);
        Knight p1Knight = newKnight(p1);
        c.addInitialPiece(p1Knight, 0, 0);
        c.addInitialPiece(newKnight(p2), 2, 1);
        JesonMor game = newGame(c);

        InputStream origIn = System.in;
        PrintStream origOut = System.out;
        try {
            System.setIn(new ByteArrayInputStream("a1->c2\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(new ByteArrayOutputStream()));

            assertSame(p1, game.start());
            assertEquals(3, p1.getScore());
            assertEquals(1, game.getNumMoves());
            assertNull(game.getPiece(0, 0));
            assertSame(p1Knight, game.getPiece(2, 1));
        } finally {
            System.setIn(origIn);
            System.setOut(origOut);
        }
    }
}
