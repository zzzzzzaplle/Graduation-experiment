package edu.pa20;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;

final class TestSupport {

    private TestSupport() {
    }

    static Player newPlayer(String name, Color color, int score) {
        Player player = Pa20Factory.eINSTANCE.createRandomPlayer();
        player.setName(name);
        player.setColor(color);
        player.setScore(score);
        return player;
    }

    static JesonMor newGame(int size, int protection, Player first, Player second) {
        EList<Player> players = new BasicEList<Player>();
        players.add(first);
        players.add(second);
        Configuration configuration = Pa20Factory.eINSTANCE.createConfiguration();
        configuration.InitConfiguration(size, players, protection);
        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(configuration);
        game.setBoard(copyBoard(configuration.getInitialBoard(), size));
        game.setCurrentPlayer(first);
        game.setNumMoves(0);
        return game;
    }

    static Piece[][] copyBoard(Piece[][] source, int size) {
        Piece[][] copy = new Piece[size][size];
        if (source != null) {
            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    copy[x][y] = source[x][y];
                }
            }
        }
        return copy;
    }

    static Place place(int x, int y) {
        Place place = Pa20Factory.eINSTANCE.createPlace();
        place.setX(x);
        place.setY(y);
        return place;
    }

    static Move move(int sx, int sy, int dx, int dy) {
        Move move = Pa20Factory.eINSTANCE.createMove();
        move.setSource(place(sx, sy));
        move.setDestination(place(dx, dy));
        return move;
    }

    static Knight knight(Player player) {
        Knight knight = Pa20Factory.eINSTANCE.createKnight();
        knight.setPlayer(player);
        return knight;
    }

    static Archer archer(Player player) {
        Archer archer = Pa20Factory.eINSTANCE.createArcher();
        archer.setPlayer(player);
        return archer;
    }

    static void put(JesonMor game, int x, int y, Piece piece) {
        game.getBoard()[x][y] = piece;
    }

    static EList<Move> moveList(Move... moves) {
        EList<Move> list = new BasicEList<Move>();
        for (Move move : moves) {
            list.add(move);
        }
        return list;
    }

    static boolean containsMove(EList<Move> list, Move candidate) {
        if (list == null || candidate == null) {
            return false;
        }
        for (Move move : list) {
            if (move.equal(candidate)) {
                return true;
            }
        }
        return false;
    }

    static int pieceCount(Piece[][] board, Player player) {
        int count = 0;
        if (board == null) {
            return 0;
        }
        for (int x = 0; x < board.length; x++) {
            for (int y = 0; y < board[x].length; y++) {
                Piece piece = board[x][y];
                if (piece != null && piece.getPlayer() != null && piece.getPlayer().equal(player)) {
                    count++;
                }
            }
        }
        return count;
    }
}
