package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class KnightBlockRuleTest {

    @Test
    void test09_knight_block_rule_01_blocked_leg() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        TestSupport.put(game, 2, 1, TestSupport.archer(p2));
        KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();

        assertFalse(rule.validate(game, TestSupport.move(1, 1, 3, 2)), "returned boolean is false");
    }

    @Test
    void test09_knight_block_rule_02_unblocked_leg() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();

        assertTrue(rule.validate(game, TestSupport.move(1, 1, 3, 2)), "returned boolean is true");
    }

    @Test
    void test09_knight_block_rule_03_non_l_move() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();

        assertFalse(rule.validate(game, TestSupport.move(1, 1, 1, 2)), "returned boolean is false");
    }
}
