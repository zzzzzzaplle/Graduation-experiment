package edu.pa20;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;

public final class TestFixtures {

    public static final Pa20Factory F = Pa20Factory.eINSTANCE;

    private TestFixtures() {
    }

    public static Player player(String name, Color color) {
        ConsolePlayer p = F.createConsolePlayer();
        p.setName(name);
        p.setColor(color);
        return p;
    }

    public static Configuration configuration(int size, int protection, Player p1, Player p2) {
        Configuration c = F.createConfiguration();
        EList<Player> players = new BasicEList<Player>();
        players.add(p1);
        players.add(p2);
        c.InitConfiguration(size, players, protection);
        return c;
    }

    public static JesonMor game(int size, int protection, Player p1, Player p2) {
        JesonMor g = F.createJesonMor();
        g.setConfiguration(configuration(size, protection, p1, p2));
        g.setBoard(new Piece[size][size]);
        g.setCurrentPlayer(p1);
        return g;
    }

    public static Piece[][] copyBoard(Piece[][] src, int size) {
        Piece[][] dst = new Piece[size][size];
        if (src != null) {
            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    dst[x][y] = src[x][y];
                }
            }
        }
        return dst;
    }

    public static JesonMor gameFromConfiguration(Configuration c) {
        JesonMor g = F.createJesonMor();
        g.setConfiguration(c);
        g.setBoard(copyBoard(c.getInitialBoard(), c.getSize()));
        if (c.getPlayers() != null && !c.getPlayers().isEmpty()) {
            g.setCurrentPlayer(c.getPlayers().get(0));
        }
        return g;
    }

    public static Place place(int x, int y) {
        Place p = F.createPlace();
        p.setX(x);
        p.setY(y);
        return p;
    }

    public static Move move(int sx, int sy, int dx, int dy) {
        Move m = F.createMove();
        m.setSource(place(sx, sy));
        m.setDestination(place(dx, dy));
        return m;
    }

    public static <T extends Piece> T owned(T piece, Player owner) {
        piece.setPlayer(owner);
        return piece;
    }

    public static <T extends Piece> T put(Piece[][] board, T piece, int x, int y) {
        board[x][y] = piece;
        return piece;
    }

    public static boolean containsMove(EList<Move> moves, int sx, int sy, int dx, int dy) {
        if (moves == null) {
            return false;
        }
        for (Move m : moves) {
            if (sameMove(m, sx, sy, dx, dy)) {
                return true;
            }
        }
        return false;
    }

    public static boolean sameMove(Move m, int sx, int sy, int dx, int dy) {
        if (m == null || m.getSource() == null || m.getDestination() == null) {
            return false;
        }
        return m.getSource().getX() == sx
                && m.getSource().getY() == sy
                && m.getDestination().getX() == dx
                && m.getDestination().getY() == dy;
    }

    public static boolean hasMoveEqualTo(Move expected, Move actual) {
        if (expected == null || actual == null) {
            return false;
        }
        return sameMove(actual,
                expected.getSource().getX(), expected.getSource().getY(),
                expected.getDestination().getX(), expected.getDestination().getY());
    }
}
