package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;

public abstract class BaseTest {

    protected static Player newRandomPlayer(String name, Color color) {
        Player p = Pa20Factory.eINSTANCE.createRandomPlayer();
        p.setName(name);
        p.setColor(color);
        p.setScore(0);
        return p;
    }

    protected static Player newConsolePlayer(String name, Color color) {
        Player p = Pa20Factory.eINSTANCE.createConsolePlayer();
        p.setName(name);
        p.setColor(color);
        p.setScore(0);
        return p;
    }

    protected static Knight newKnight(Player owner) {
        Knight k = Pa20Factory.eINSTANCE.createKnight();
        k.setPlayer(owner);
        return k;
    }

    protected static Archer newArcher(Player owner) {
        Archer a = Pa20Factory.eINSTANCE.createArcher();
        a.setPlayer(owner);
        return a;
    }

    protected static Configuration newConfiguration(int size, int protection, Player first, Player second) {
        BasicEList<Player> players = new BasicEList<Player>();
        players.add(first);
        players.add(second);
        Configuration c = Pa20Factory.eINSTANCE.createConfiguration();
        c.InitConfiguration(size, players, protection);
        return c;
    }

    protected static JesonMor newGame(Configuration c) {
        JesonMor g = Pa20Factory.eINSTANCE.createJesonMor();
        g.setConfiguration(c);
        Piece[][] src = c.getInitialBoard();
        if (src != null) {
            int size = c.getSize();
            Piece[][] board = new Piece[size][size];
            for (int x = 0; x < size; x++) {
                System.arraycopy(src[x], 0, board[x], 0, size);
            }
            g.setBoard(board);
        }
        g.setCurrentPlayer(c.getPlayers().get(0));
        g.setNumMoves(0);
        return g;
    }

    protected static Place place(int x, int y) {
        Place p = Pa20Factory.eINSTANCE.createPlace();
        p.setX(x);
        p.setY(y);
        return p;
    }

    protected static Move move(int sx, int sy, int dx, int dy) {
        Move m = Pa20Factory.eINSTANCE.createMove();
        m.setSource(place(sx, sy));
        m.setDestination(place(dx, dy));
        return m;
    }

    protected static boolean hasMove(List<Move> moves, int sx, int sy, int dx, int dy) {
        for (Move m : moves) {
            if (m.getSource().getX() == sx && m.getSource().getY() == sy
                    && m.getDestination().getX() == dx && m.getDestination().getY() == dy) {
                return true;
            }
        }
        return false;
    }

    protected static void assertHasMove(List<Move> moves, int sx, int sy, int dx, int dy) {
        assertTrue(hasMove(moves, sx, sy, dx, dy),
                "Expected move (" + sx + "," + sy + ")->(" + dx + "," + dy + ") in " + describe(moves));
    }

    protected static void assertNoMove(List<Move> moves, int sx, int sy, int dx, int dy) {
        assertFalse(hasMove(moves, sx, sy, dx, dy),
                "Unexpected move (" + sx + "," + sy + ")->(" + dx + "," + dy + ") in " + describe(moves));
    }

    protected static String describe(List<Move> moves) {
        StringBuilder sb = new StringBuilder("[");
        for (Move m : moves) {
            sb.append("(").append(m.getSource().getX()).append(",").append(m.getSource().getY()).append(")->(")
                    .append(m.getDestination().getX()).append(",").append(m.getDestination().getY()).append(") ");
        }
        return sb.append("]").toString();
    }

    protected static EList<Move> moveList(Move... moves) {
        BasicEList<Move> list = new BasicEList<Move>();
        for (Move m : moves) {
            list.add(m);
        }
        return list;
    }
}
