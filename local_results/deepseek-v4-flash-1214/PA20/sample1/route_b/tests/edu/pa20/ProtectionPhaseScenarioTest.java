package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class ProtectionPhaseScenarioTest {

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

    private static boolean contains(List<Move> moves, int sx, int sy, int dx, int dy) {
        for (Move m : moves) {
            Place s = m.getSource();
            Place d = m.getDestination();
            if (s.getX() == sx && s.getY() == sy && d.getX() == dx && d.getY() == dy) {
                return true;
            }
        }
        return false;
    }

    private static Piece[][] copyBoard(Piece[][] src) {
        int n = src.length;
        Piece[][] b = new Piece[n][n];
        for (int i = 0; i < n; i++) {
            System.arraycopy(src[i], 0, b[i], 0, n);
        }
        return b;
    }

    private static JesonMor buildGame(int size, int protection, Player[] players, Piece[] pieces,
            int[] xs, int[] ys, Configuration[] outConfig) {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        BasicEList<Player> playerList = new BasicEList<>();
        playerList.add(players[0]);
        playerList.add(players[1]);
        Configuration config = f.createConfiguration();
        config.InitConfiguration(size, playerList, protection);
        for (int i = 0; i < pieces.length; i++) {
            config.addInitialPiece(pieces[i], xs[i], ys[i]);
        }
        JesonMor game = f.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(copyBoard(config.getInitialBoard()));
        game.setCurrentPlayer(players[0]);
        outConfig[0] = config;
        return game;
    }

    @Test
    public void testProtectionBlocksCapturesAndWinConditions() {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        ConsolePlayer p1 = f.createConsolePlayer();
        p1.setName("Alice");
        p1.setColor(Color.WHITE);
        ConsolePlayer p2 = f.createConsolePlayer();
        p2.setName("Bob");
        p2.setColor(Color.BLACK);

        Archer archer = f.createArcher();
        archer.setPlayer(p1);
        Knight screen = f.createKnight();
        screen.setPlayer(p2);
        Archer target = f.createArcher();
        target.setPlayer(p2);

        Player[] players = { p1, p2 };
        Piece[] pieces = { archer, screen, target };
        int[] xs = { 0, 1, 3 };
        int[] ys = { 0, 0, 0 };
        Configuration[] cfg = new Configuration[1];
        JesonMor game = buildGame(5, 2, players, pieces, xs, ys, cfg);

        EList<Move> moves = game.getAvailableMoves(p1);
        assertFalse(contains(moves, 0, 0, 3, 0), "capture must be forbidden during protection");
        assertFalse(contains(moves, 0, 0, 2, 0), "path blocked by screen for non-capture");
        assertTrue(contains(moves, 0, 0, 0, 1), "vertical clear move should be legal");

        FirstNMovesProtectionRule rule = f.createFirstNMovesProtectionRule();
        rule.setNumProtectedMoves(2);

        assertFalse(rule.validate(game, move(0, 0, 3, 0)), "capture forbidden while numMoves < protection");
        assertTrue(rule.validate(game, move(0, 0, 0, 2)), "quiet move allowed during protection");

        game.setNumMoves(2);
        assertTrue(rule.validate(game, move(0, 0, 3, 0)), "capture allowed once protection inactive");
    }

    @Test
    public void testGetWinnerSuppressedDuringProtectionAndEnabledAfter() {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        ConsolePlayer p1 = f.createConsolePlayer();
        p1.setName("Alice");
        p1.setColor(Color.WHITE);
        ConsolePlayer p2 = f.createConsolePlayer();
        p2.setName("Bob");
        p2.setColor(Color.BLACK);

        Knight centerKnight = f.createKnight();
        centerKnight.setPlayer(p1);
        Archer opponent = f.createArcher();
        opponent.setPlayer(p2);

        Player[] players = { p1, p2 };
        Piece[] pieces = { centerKnight, opponent };
        int[] xs = { 2, 4 };
        int[] ys = { 2, 4 };
        Configuration[] cfg = new Configuration[1];
        JesonMor game = buildGame(5, 2, players, pieces, xs, ys, cfg);

        Move leavingCenter = move(2, 2, 3, 4);
        game.setNumMoves(0);
        assertNull(game.getWinner(p1, centerKnight, leavingCenter),
                "post-move win conditions cannot trigger during protection");

        game.setNumMoves(2);
        assertSame(p1, game.getWinner(p1, centerKnight, leavingCenter),
                "knight leaving central square wins once protection is inactive");
    }
}
