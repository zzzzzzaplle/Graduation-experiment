package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NilMoveRuleTest {

    @Test
    void test04_nil_move_rule_01_same_square() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        NilMoveRule rule = Pa20Factory.eINSTANCE.createNilMoveRule();
        Move move = TestSupport.move(1, 1, 1, 1);

        assertFalse(rule.validate(game, move), "returned boolean is false");
    }

    @Test
    void test04_nil_move_rule_02_distinct_squares() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        NilMoveRule rule = Pa20Factory.eINSTANCE.createNilMoveRule();
        Move move = TestSupport.move(0, 0, 1, 0);

        assertTrue(rule.validate(game, move), "returned boolean is true");
    }

    @Test
    void test04_nil_move_rule_03_null_endpoint() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        NilMoveRule rule = Pa20Factory.eINSTANCE.createNilMoveRule();
        Move move = Pa20Factory.eINSTANCE.createMove();
        move.setSource(TestSupport.place(0, 0));
        move.setDestination(null);

        assertFalse(rule.validate(game, move), "returned boolean is false");
    }
}
