package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class UpdateScoreTest {

    @Test
    void test13_update_score_01_existing_score_distance_two() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 10);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        Knight knight = TestSupport.knight(p1);

        game.updateScore(p1, knight, TestSupport.move(0, 0, 2, 0));

        assertEquals(12, p1.getScore(), "player score is 12 after the update");
    }

    @Test
    void test13_update_score_02_zero_score_distance_three() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        Knight knight = TestSupport.knight(p1);

        game.updateScore(p1, knight, TestSupport.move(0, 0, 3, 0));

        assertEquals(3, p1.getScore(), "player score is 3 after the update");
    }

    @Test
    void test13_update_score_03_both_axes_distance_six() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 5);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        Knight knight = TestSupport.knight(p1);
        int before = p1.getScore();

        game.updateScore(p1, knight, TestSupport.move(0, 0, 4, 2));

        assertEquals(before + 6, p1.getScore(), "player score increased by 6 from its previous value");
    }
}
