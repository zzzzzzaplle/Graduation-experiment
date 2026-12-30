package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class JesonMorTest {

    private static class CentralExitPlayer extends Player {
        Move chosen;

        @Override
        public Move nextMove(Game game, EList<Move> availableMoves) {
            Place central = game.getCentralPlace();
            for (Move m : availableMoves) {
                boolean fromCentral = m.getSource().getX() == central.getX()
                        && m.getSource().getY() == central.getY();
                boolean toCentral = m.getDestination().getX() == central.getX()
                        && m.getDestination().getY() == central.getY();
                if (fromCentral && !toCentral) {
                    chosen = m;
                    return m;
                }
            }
            if (availableMoves.isEmpty()) {
                return null;
            }
            chosen = availableMoves.get(0);
            return chosen;
        }
    }

    @Test
    void movePieceMovesPieceAndClearsSource() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Piece knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Piece other = TestFixtures.owned(TestFixtures.F.createArcher(), p2);
        TestFixtures.put(game.getBoard(), knight, 1, 1);
        TestFixtures.put(game.getBoard(), other, 3, 3);

        game.movePiece(TestFixtures.move(1, 1, 2, 3));

        assertNull(game.getBoard()[1][1]);
        assertSame(knight, game.getBoard()[2][3]);
        assertSame(other, game.getBoard()[3][3]);
    }

    @Test
    void movePieceOverwritesDestinationOnCapture() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Piece archer = TestFixtures.owned(TestFixtures.F.createArcher(), p1);
        Piece enemy = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        TestFixtures.put(game.getBoard(), archer, 0, 0);
        TestFixtures.put(game.getBoard(), enemy, 2, 0);

        game.movePiece(TestFixtures.move(0, 0, 2, 0));

        assertNull(game.getBoard()[0][0]);
        assertSame(archer, game.getBoard()[2][0]);
    }

    @Test
    void updateScoreAddsManhattanDistance() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        p1.setScore(10);
        p2.setScore(4);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Piece piece = TestFixtures.owned(TestFixtures.F.createKnight(), p1);

        game.updateScore(p1, piece, TestFixtures.move(0, 0, 2, 1));

        assertEquals(13, p1.getScore());
        assertEquals(4, p2.getScore());
    }

    @Test
    void updateScoreAccumulatesOverMultipleMoves() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Piece piece = TestFixtures.owned(TestFixtures.F.createArcher(), p1);

        game.updateScore(p1, piece, TestFixtures.move(1, 2, 1, 5));
        game.updateScore(p1, piece, TestFixtures.move(1, 5, 4, 5));

        assertEquals(6, p1.getScore());
    }

    @Test
    void getAvailableMovesAggregatesAllPlayerPieces() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Knight k = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Archer a = TestFixtures.owned(TestFixtures.F.createArcher(), p1);
        Knight enemy = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        TestFixtures.put(game.getBoard(), k, 0, 0);
        TestFixtures.put(game.getBoard(), a, 2, 2);
        TestFixtures.put(game.getBoard(), enemy, 4, 4);

        EList<Move> moves = game.getAvailableMoves(p1);

        assertNotNull(moves);
        assertEquals(10, moves.size());
        assertTrue(TestFixtures.containsMove(moves, 0, 0, 1, 2));
        assertTrue(TestFixtures.containsMove(moves, 0, 0, 2, 1));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 0, 2));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 2, 4));
        for (Move m : moves) {
            assertFalse(m.getSource().getX() == 4 && m.getSource().getY() == 4);
        }
    }

    @Test
    void getAvailableMovesReturnsEmptyWhenPlayerHasNoPieces() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Knight enemy = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        TestFixtures.put(game.getBoard(), enemy, 2, 2);

        EList<Move> moves = game.getAvailableMoves(p1);

        assertNotNull(moves);
        assertTrue(moves.isEmpty());
    }

    @Test
    void getWinnerReturnsNullDuringProtectionEvenForCentralExit() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 2, p1, p2);
        game.setNumMoves(1);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Knight opponent = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        Move move = TestFixtures.move(2, 2, 1, 4);
        TestFixtures.put(game.getBoard(), knight, 1, 4);
        TestFixtures.put(game.getBoard(), opponent, 4, 4);

        assertNull(game.getWinner(p1, knight, move));
    }

    @Test
    void getWinnerReturnsMoverWhenKnightLeavesCentralAfterProtection() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        game.setNumMoves(1);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Knight opponent = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        Move move = TestFixtures.move(2, 2, 1, 4);
        TestFixtures.put(game.getBoard(), knight, 1, 4);
        TestFixtures.put(game.getBoard(), opponent, 4, 4);

        assertSame(p1, game.getWinner(p1, knight, move));
    }

    @Test
    void getWinnerTriggersAtProtectionBoundary() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 2, p1, p2);
        game.setNumMoves(2);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Knight opponent = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        Move move = TestFixtures.move(2, 2, 1, 4);
        TestFixtures.put(game.getBoard(), knight, 1, 4);
        TestFixtures.put(game.getBoard(), opponent, 4, 4);

        assertSame(p1, game.getWinner(p1, knight, move));
    }

    @Test
    void getWinnerReturnsNullWhenNonKnightLeavesCentral() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        game.setNumMoves(1);
        Archer archer = TestFixtures.owned(TestFixtures.F.createArcher(), p1);
        Knight opponent = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        Move move = TestFixtures.move(2, 2, 2, 4);
        TestFixtures.put(game.getBoard(), archer, 2, 4);
        TestFixtures.put(game.getBoard(), opponent, 4, 4);

        assertNull(game.getWinner(p1, archer, move));
    }

    @Test
    void getWinnerReturnsNullWhenKnightMovesFromNonCentral() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        game.setNumMoves(1);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Knight opponent = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        Move move = TestFixtures.move(0, 0, 1, 2);
        TestFixtures.put(game.getBoard(), knight, 1, 2);
        TestFixtures.put(game.getBoard(), opponent, 4, 4);

        assertNull(game.getWinner(p1, knight, move));
    }

    @Test
    void getWinnerReturnsMoverWhenOpponentHasNoPieces() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        game.setNumMoves(1);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Move move = TestFixtures.move(0, 0, 1, 2);
        TestFixtures.put(game.getBoard(), knight, 1, 2);

        assertSame(p1, game.getWinner(p1, knight, move));
    }

    @Test
    void getWinnerReturnsSecondPlayerWhenFirstOpponentHasNoPieces() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        game.setNumMoves(1);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        Move move = TestFixtures.move(0, 0, 1, 2);
        TestFixtures.put(game.getBoard(), knight, 1, 2);

        assertSame(p2, game.getWinner(p2, knight, move));
    }

    @Test
    void startOnDeadlockReturnsHigherScoringPlayer() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        p1.setScore(10);
        p2.setScore(5);
        Configuration config = TestFixtures.configuration(5, 0, p1, p2);
        JesonMor game = TestFixtures.gameFromConfiguration(config);

        assertSame(p1, game.start());
    }

    @Test
    void startOnDeadlockReturnsLowerScoringHigherPlayer() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        p1.setScore(2);
        p2.setScore(9);
        Configuration config = TestFixtures.configuration(5, 0, p1, p2);
        JesonMor game = TestFixtures.gameFromConfiguration(config);

        assertSame(p2, game.start());
    }

    @Test
    void startOnDeadlockTieReturnsCurrentPlayer() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        p1.setScore(4);
        p2.setScore(4);
        Configuration config = TestFixtures.configuration(5, 0, p1, p2);
        JesonMor game = TestFixtures.gameFromConfiguration(config);

        assertSame(p1, game.start());
    }

    @Test
    void startRunsMoveAndReturnsWinner() {
        CentralExitPlayer p1 = new CentralExitPlayer();
        p1.setName("P1");
        p1.setColor(Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        Configuration config = TestFixtures.configuration(5, 0, p1, p2);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Archer enemy = TestFixtures.owned(TestFixtures.F.createArcher(), p2);
        config.addInitialPiece(knight, 2, 2);
        config.addInitialPiece(enemy, 4, 4);
        JesonMor game = TestFixtures.gameFromConfiguration(config);

        Player winner = game.start();

        assertSame(p1, winner);
        assertEquals(1, game.getNumMoves());
        assertNotNull(p1.chosen);
        assertSame(knight, game.getBoard()[p1.chosen.getDestination().getX()][p1.chosen.getDestination().getY()]);
        assertNull(game.getBoard()[2][2]);
    }
}
