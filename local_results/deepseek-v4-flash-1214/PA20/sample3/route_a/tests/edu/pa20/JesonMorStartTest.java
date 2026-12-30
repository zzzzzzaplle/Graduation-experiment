package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class JesonMorStartTest {

    static class ScriptedPlayer extends Player {
        private final Move preferred;

        ScriptedPlayer(Move preferred) {
            super();
            this.preferred = preferred;
        }

        @Override
        public Move nextMove(Game game, EList<Move> availableMoves) {
            if (preferred != null && availableMoves != null) {
                for (Move move : availableMoves) {
                    if (move.equal(preferred)) {
                        return move;
                    }
                }
            }
            if (availableMoves != null && !availableMoves.isEmpty()) {
                return availableMoves.get(0);
            }
            return null;
        }
    }

    private static JesonMor buildGame(int size, int protection, Player p1, Player p2) {
        EList<Player> players = new org.eclipse.emf.common.util.BasicEList<Player>();
        players.add(p1);
        players.add(p2);
        Configuration configuration = Pa20Factory.eINSTANCE.createConfiguration();
        configuration.InitConfiguration(size, players, protection);
        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(configuration);
        game.setCurrentPlayer(p1);
        game.setNumMoves(0);
        return game;
    }

    private static void syncBoard(JesonMor game, int size) {
        Piece[][] copy = new Piece[size][size];
        Piece[][] initial = game.getConfiguration().getInitialBoard();
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                copy[x][y] = initial[x][y];
            }
        }
        game.setBoard(copy);
    }

    @Test
    void test18_jeson_mor_start_01_deadlock_opponent_higher_score() {
        ScriptedPlayer p1 = new ScriptedPlayer(null);
        p1.setName("p1");
        p1.setColor(Color.BLACK);
        p1.setScore(0);
        ScriptedPlayer p2 = new ScriptedPlayer(null);
        p2.setName("p2");
        p2.setColor(Color.WHITE);
        p2.setScore(5);

        JesonMor game = buildGame(5, 0, p1, p2);
        game.getConfiguration().addInitialPiece(TestSupport.archer(p2), 0, 0);
        syncBoard(game, 5);

        Player winner = game.start();

        assertTrue(winner != null && winner.equal(p2), "returned winner is the player with the higher score");
        assertTrue(game.getNumMoves() == 0, "numMoves remains 0");
    }

    @Test
    void test18_jeson_mor_start_02_deadlock_tied_current_player_wins() {
        ScriptedPlayer p1 = new ScriptedPlayer(null);
        p1.setName("p1");
        p1.setColor(Color.BLACK);
        p1.setScore(0);
        ScriptedPlayer p2 = new ScriptedPlayer(null);
        p2.setName("p2");
        p2.setColor(Color.WHITE);
        p2.setScore(0);

        JesonMor game = buildGame(5, 0, p1, p2);
        game.getConfiguration().addInitialPiece(TestSupport.archer(p2), 0, 0);
        syncBoard(game, 5);

        Player winner = game.start();

        assertTrue(winner != null && winner.equal(p1), "returned winner is the current player");
        assertTrue(game.getNumMoves() == 0, "numMoves remains 0");
    }

    @Test
    void test18_jeson_mor_start_03_winning_move_after_protection() {
        Move winningMove = TestSupport.move(2, 2, 4, 3);
        ScriptedPlayer p1 = new ScriptedPlayer(winningMove);
        p1.setName("p1");
        p1.setColor(Color.BLACK);
        p1.setScore(0);
        ScriptedPlayer p2 = new ScriptedPlayer(null);
        p2.setName("p2");
        p2.setColor(Color.WHITE);
        p2.setScore(0);

        JesonMor game = buildGame(5, 0, p1, p2);
        game.getConfiguration().addInitialPiece(TestSupport.archer(p2), 0, 0);
        game.getConfiguration().getInitialBoard()[2][2] = TestSupport.knight(p1);
        syncBoard(game, 5);

        Player winner = game.start();

        assertTrue(winner != null && winner.equal(p1),
                "returned winner is the player who executed the winning move");
        assertTrue(game.getNumMoves() >= 1, "numMoves is at least 1");
        assertTrue(p1.getScore() == 3,
                "the executing player's score increased by the move Manhattan distance");
    }
}
