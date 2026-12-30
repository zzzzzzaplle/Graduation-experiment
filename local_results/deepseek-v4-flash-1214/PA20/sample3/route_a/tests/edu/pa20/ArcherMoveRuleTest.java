package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ArcherMoveRuleTest {

    private JesonMor baseGame() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        return game;
    }

    @Test
    void test11_archer_move_rule_01_clear_path_to_empty() {
        JesonMor game = baseGame();
        ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

        assertTrue(rule.validate(game, TestSupport.move(0, 2, 3, 2)), "returned boolean is true");
    }

    @Test
    void test11_archer_move_rule_02_blocked_path_to_empty() {
        JesonMor game = baseGame();
        Player p1 = game.getConfiguration().getPlayers().get(0);
        TestSupport.put(game, 1, 2, TestSupport.knight(p1));
        ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

        assertFalse(rule.validate(game, TestSupport.move(0, 2, 3, 2)), "returned boolean is false");
    }

    @Test
    void test11_archer_move_rule_03_same_square() {
        JesonMor game = baseGame();
        ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

        assertFalse(rule.validate(game, TestSupport.move(1, 1, 1, 1)), "returned boolean is false");
    }

    @Test
    void test11_archer_move_rule_04_diagonal() {
        JesonMor game = baseGame();
        ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

        assertFalse(rule.validate(game, TestSupport.move(1, 1, 2, 2)), "returned boolean is false");
    }

    @Test
    void test11_archer_move_rule_05_capture_without_screen() {
        JesonMor game = baseGame();
        Player p2 = game.getConfiguration().getPlayers().get(1);
        TestSupport.put(game, 2, 2, TestSupport.archer(p2));
        ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

        assertFalse(rule.validate(game, TestSupport.move(0, 2, 2, 2)), "returned boolean is false");
    }

    @Test
    void test11_archer_move_rule_06_capture_with_single_screen() {
        JesonMor game = baseGame();
        Player p1 = game.getConfiguration().getPlayers().get(0);
        Player p2 = game.getConfiguration().getPlayers().get(1);
        TestSupport.put(game, 1, 2, TestSupport.knight(p1));
        TestSupport.put(game, 3, 2, TestSupport.archer(p2));
        ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

        assertTrue(rule.validate(game, TestSupport.move(0, 2, 3, 2)), "returned boolean is true");
    }
}
