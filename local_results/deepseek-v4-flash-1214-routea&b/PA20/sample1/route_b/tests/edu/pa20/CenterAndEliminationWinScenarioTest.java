package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.junit.jupiter.api.Test;

public class CenterAndEliminationWinScenarioTest {

    private static Place place(int x, int y) {
        Place p = Pa20Factory.eINSTANCE.createPlace();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static Move move(int sx, int sy, int dx, int dy) {
        Move m = Pa20Factory.eINSTANCE.createMove();
        m.setSource(place(sx, sy));
        m.setDestination(place(dx, dy));
        return m;
    }

    private static Piece[][] copyBoard(Piece[][] src) {
        int n = src.length;
        Piece[][] b = new Piece[n][n];
        for (int i = 0; i < n; i++) {
            System.arraycopy(src[i], 0, b[i], 0, n);
        }
        return b;
    }

    private static JesonMor buildGame(int size, int protection, Player p1, Player p2,
            Piece[] pieces, int[] xs, int[] ys) {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        BasicEList<Player> players = new BasicEList<>();
        players.add(p1);
        players.add(p2);
        Configuration config = f.createConfiguration();
        config.InitConfiguration(size, players, protection);
        for (int i = 0; i < pieces.length; i++) {
            config.addInitialPiece(pieces[i], xs[i], ys[i]);
        }
        JesonMor game = f.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(copyBoard(config.getInitialBoard()));
        game.setCurrentPlayer(p1);
        return game;
    }

    @Test
    public void testKnightLeavingCentralSquareWinsAfterProtection() {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        ConsolePlayer p1 = f.createConsolePlayer();
        p1.setName("Alice");
        p1.setColor(Color.WHITE);
        ConsolePlayer p2 = f.createConsolePlayer();
        p2.setName("Bob");
        p2.setColor(Color.BLACK);

        Knight knight = f.createKnight();
        knight.setPlayer(p1);
        Archer opponent = f.createArcher();
        opponent.setPlayer(p2);

        JesonMor game = buildGame(5, 1, p1, p2,
                new Piece[] { knight, opponent }, new int[] { 2, 4 }, new int[] { 2, 4 });
        game.setNumMoves(1);

        Player winner = game.getWinner(p1, knight, move(2, 2, 3, 4));
        assertSame(p1, winner);
    }

    @Test
    public void testOpponentEliminationWinsAfterProtection() {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        ConsolePlayer p1 = f.createConsolePlayer();
        p1.setName("Alice");
        p1.setColor(Color.WHITE);
        ConsolePlayer p2 = f.createConsolePlayer();
        p2.setName("Bob");
        p2.setColor(Color.BLACK);

        Archer archer = f.createArcher();
        archer.setPlayer(p1);

        JesonMor game = buildGame(5, 0, p1, p2,
                new Piece[] { archer }, new int[] { 0 }, new int[] { 0 });
        game.setNumMoves(1);

        Player winner = game.getWinner(p1, archer, move(1, 0, 0, 0));
        assertSame(p1, winner, "opponent has no pieces remaining on the board");
    }

    @Test
    public void testNoWinConditionReturnsNull() {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        ConsolePlayer p1 = f.createConsolePlayer();
        p1.setName("Alice");
        p1.setColor(Color.WHITE);
        ConsolePlayer p2 = f.createConsolePlayer();
        p2.setName("Bob");
        p2.setColor(Color.BLACK);

        Archer archer = f.createArcher();
        archer.setPlayer(p1);
        Archer opponent = f.createArcher();
        opponent.setPlayer(p2);

        JesonMor game = buildGame(5, 0, p1, p2,
                new Piece[] { archer, opponent }, new int[] { 0, 4 }, new int[] { 0, 4 });
        game.setNumMoves(1);

        assertNull(game.getWinner(p1, archer, move(1, 0, 0, 0)));
    }
}
