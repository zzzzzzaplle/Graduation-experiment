package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class ArcherSlideCaptureScenarioTest {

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

    @Test
    public void testArcherAvailableMovesAndScreenCapture() {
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

        BasicEList<Player> players = new BasicEList<>();
        players.add(p1);
        players.add(p2);
        Configuration config = f.createConfiguration();
        config.InitConfiguration(5, players, 0);
        config.addInitialPiece(archer, 0, 0);
        config.addInitialPiece(screen, 1, 0);
        config.addInitialPiece(target, 3, 0);

        JesonMor game = f.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(copyBoard(config.getInitialBoard()));
        game.setCurrentPlayer(p1);

        EList<Move> moves = game.getAvailableMoves(p1);
        assertTrue(contains(moves, 0, 0, 3, 0), "capture over exactly one screen allowed");
        assertTrue(contains(moves, 0, 0, 0, 1), "clear vertical slide allowed");
        assertTrue(contains(moves, 0, 0, 0, 4), "clear vertical slide allowed");
        assertFalse(contains(moves, 0, 0, 1, 0), "no screen between for capture");
        assertFalse(contains(moves, 0, 0, 2, 0), "blocked path for non-capture");
        assertFalse(contains(moves, 0, 0, 4, 0), "two pieces between disqualify capture");

        Move capture = move(0, 0, 3, 0);
        game.movePiece(capture);

        assertNull(game.getPiece(0, 0));
        assertSame(archer, game.getPiece(3, 0));
        assertEquals(1, game.getNumMoves());
        assertEquals(3, p1.getScore());
        assertNull(game.getWinner(p1, archer, capture));
    }
}
