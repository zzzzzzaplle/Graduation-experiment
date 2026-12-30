package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class DeadlockAndWinnerScenarioTest {

    private static Piece[][] copyBoard(Piece[][] src) {
        int n = src.length;
        Piece[][] b = new Piece[n][n];
        for (int i = 0; i < n; i++) {
            System.arraycopy(src[i], 0, b[i], 0, n);
        }
        return b;
    }

    private static JesonMor buildDeadlockedGame(Player p1, Player p2, int score1, int score2) {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        p1.setScore(score1);
        p2.setScore(score2);

        Knight knight = f.createKnight();
        knight.setPlayer(p1);
        Archer blockA = f.createArcher();
        blockA.setPlayer(p2);
        Archer blockB = f.createArcher();
        blockB.setPlayer(p2);

        BasicEList<Player> players = new BasicEList<>();
        players.add(p1);
        players.add(p2);
        Configuration config = f.createConfiguration();
        config.InitConfiguration(3, players, 0);
        config.addInitialPiece(knight, 0, 0);
        config.addInitialPiece(blockA, 0, 1);
        config.addInitialPiece(blockB, 1, 0);

        JesonMor game = f.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(copyBoard(config.getInitialBoard()));
        game.setCurrentPlayer(p1);
        return game;
    }

    @Test
    public void testNoAvailableMovesDeadlock() {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        ConsolePlayer p1 = f.createConsolePlayer();
        p1.setName("Alice");
        p1.setColor(Color.WHITE);
        ConsolePlayer p2 = f.createConsolePlayer();
        p2.setName("Bob");
        p2.setColor(Color.BLACK);

        JesonMor game = buildDeadlockedGame(p1, p2, 0, 0);
        EList<Move> moves = game.getAvailableMoves(p1);
        assertNotNull(moves);
        assertTrue(moves.isEmpty(), "knight is blocked on both legs and player owns no other piece");
    }

    @Test
    public void testStartReturnsCurrentPlayerOnTie() {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        ConsolePlayer p1 = f.createConsolePlayer();
        p1.setName("Alice");
        p1.setColor(Color.WHITE);
        ConsolePlayer p2 = f.createConsolePlayer();
        p2.setName("Bob");
        p2.setColor(Color.BLACK);

        JesonMor game = buildDeadlockedGame(p1, p2, 4, 4);
        Player winner = game.start();
        assertSame(p1, winner, "tied scores award the game to the current player");
    }

    @Test
    public void testStartReturnsHigherScoringPlayerOnDeadlock() {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        ConsolePlayer p1 = f.createConsolePlayer();
        p1.setName("Alice");
        p1.setColor(Color.WHITE);
        ConsolePlayer p2 = f.createConsolePlayer();
        p2.setName("Bob");
        p2.setColor(Color.BLACK);

        JesonMor game1 = buildDeadlockedGame(p1, p2, 7, 3);
        assertSame(p1, game1.start());

        p1.setScore(1);
        p2.setScore(9);
        JesonMor game2 = buildDeadlockedGame(p1, p2, 1, 9);
        assertSame(p2, game2.start());
    }
}
