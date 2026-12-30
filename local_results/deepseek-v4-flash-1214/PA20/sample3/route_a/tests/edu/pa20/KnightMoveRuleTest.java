package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class KnightMoveRuleTest {

    @Test
    void test08_knight_move_rule_01_l_shape() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        KnightMoveRule rule = Pa20Factory.eINSTANCE.createKnightMoveRule();

        assertTrue(rule.validate(game, TestSupport.move(1, 1, 3, 2)), "returned boolean is true");
    }

    @Test
    void test08_knight_move_rule_02_non_l_shape() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        KnightMoveRule rule = Pa20Factory.eINSTANCE.createKnightMoveRule();

        assertFalse(rule.validate(game, TestSupport.move(1, 1, 1, 2)), "returned boolean is false");
    }
}
