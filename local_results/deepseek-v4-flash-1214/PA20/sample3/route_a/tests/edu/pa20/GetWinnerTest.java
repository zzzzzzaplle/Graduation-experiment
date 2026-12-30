package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GetWinnerTest {

    @Test
    void test14_get_winner_01_opponent_eliminated() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        game.setNumMoves(1);
        Archer archer = TestSupport.archer(p1);
        TestSupport.put(game, 1, 0, archer);

        Player winner = game.getWinner(p1, archer, TestSupport.move(0, 0, 1, 0));

        assertTrue(winner != null && winner.equal(p1), "returned winner is the lastPlayer");
    }

    @Test
    void test14_get_winner_02_no_win_condition() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        game.setNumMoves(1);
        Archer archer = TestSupport.archer(p1);
        TestSupport.put(game, 1, 0, archer);
        TestSupport.put(game, 4, 4, TestSupport.archer(p2));

        Player winner = game.getWinner(p1, archer, TestSupport.move(0, 0, 1, 0));

        assertNull(winner, "returned winner is null");
    }

    @Test
    void test14_get_winner_03_protection_suppresses_knight_win() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 3, p1, p2);
        game.setNumMoves(1);
        Knight knight = TestSupport.knight(p1);
        TestSupport.put(game, 4, 3, knight);
        TestSupport.put(game, 0, 0, TestSupport.archer(p2));

        Player winner = game.getWinner(p1, knight, TestSupport.move(2, 2, 4, 3));

        assertNull(winner, "returned winner is null");
    }

    @Test
    void test14_get_winner_04_knight_leaves_center() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        game.setNumMoves(1);
        Knight knight = TestSupport.knight(p1);
        TestSupport.put(game, 4, 3, knight);
        TestSupport.put(game, 0, 0, TestSupport.archer(p2));

        Player winner = game.getWinner(p1, knight, TestSupport.move(2, 2, 4, 3));

        assertTrue(winner != null && winner.equal(p1), "returned winner is the lastPlayer");
    }
}
