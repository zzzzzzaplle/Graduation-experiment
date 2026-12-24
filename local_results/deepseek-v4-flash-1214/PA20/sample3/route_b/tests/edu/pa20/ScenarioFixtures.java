package edu.pa20;

import java.util.Arrays;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;

final class ScenarioFixtures {

    private ScenarioFixtures() {
    }

    static Player consolePlayer(String name, Color color) {
        Player p = Pa20Factory.eINSTANCE.createConsolePlayer();
        p.setName(name);
        p.setColor(color);
        return p;
    }

    static Player randomPlayer(String name, Color color) {
        Player p = Pa20Factory.eINSTANCE.createRandomPlayer();
        p.setName(name);
        p.setColor(color);
        return p;
    }

    static Configuration configuration(int size, int protection, Player... players) {
        Configuration config = Pa20Factory.eINSTANCE.createConfiguration();
        EList<Player> list = new BasicEList<Player>();
        list.addAll(Arrays.asList(players));
        config.InitConfiguration(size, list, protection);
        return config;
    }

    static Place place(int x, int y) {
        Place p = Pa20Factory.eINSTANCE.createPlace();
        p.setX(x);
        p.setY(y);
        return p;
    }

    static Move move(int sx, int sy, int dx, int dy) {
        Move m = Pa20Factory.eINSTANCE.createMove();
        m.setSource(place(sx, sy));
        m.setDestination(place(dx, dy));
        return m;
    }

    static Piece[][] emptyBoard(int size) {
        return new Piece[size][size];
    }

    static Piece[][] copyInitialBoard(Configuration config) {
        int size = config.getSize();
        Piece[][] copy = new Piece[size][size];
        Piece[][] init = config.getInitialBoard();
        if (init != null) {
            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    copy[x][y] = init[x][y];
                }
            }
        }
        return copy;
    }

    static Knight knight(Player owner) {
        Knight k = Pa20Factory.eINSTANCE.createKnight();
        k.setPlayer(owner);
        return k;
    }

    static Archer archer(Player owner) {
        Archer a = Pa20Factory.eINSTANCE.createArcher();
        a.setPlayer(owner);
        return a;
    }

    static void put(Piece[][] board, Piece piece, Player owner, int x, int y) {
        piece.setPlayer(owner);
        board[x][y] = piece;
    }

    static boolean hasMove(EList<Move> moves, int sx, int sy, int dx, int dy) {
        Move probe = move(sx, sy, dx, dy);
        for (Move m : moves) {
            if (m.equal(probe)) {
                return true;
            }
        }
        return false;
    }

    static boolean containsMove(EList<Move> moves, Move probe) {
        for (Move m : moves) {
            if (m.equal(probe)) {
                return true;
            }
        }
        return false;
    }
}
