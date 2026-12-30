package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OutOfBoundaryRuleTest {

    @Test
    void test06_out_of_boundary_rule_01_destination_out_of_bounds() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        OutOfBoundaryRule rule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();

        assertFalse(rule.validate(game, TestSupport.move(0, 0, 5, 0)), "returned boolean is false");
    }

    @Test
    void test06_out_of_boundary_rule_02_both_in_bounds() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        OutOfBoundaryRule rule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();

        assertTrue(rule.validate(game, TestSupport.move(0, 0, 4, 4)), "returned boolean is true");
    }

    @Test
    void test06_out_of_boundary_rule_03_source_out_of_bounds() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        OutOfBoundaryRule rule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();

        assertFalse(rule.validate(game, TestSupport.move(-1, 0, 1, 1)), "returned boolean is false");
    }
}
