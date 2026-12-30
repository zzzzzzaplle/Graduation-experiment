package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FirstNMovesProtectionRuleTest {

    @Test
    void test10_protection_rule_01_active_capture_rejected() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 3, p1, p2);
        game.setNumMoves(1);
        TestSupport.put(game, 2, 2, TestSupport.archer(p2));
        FirstNMovesProtectionRule rule = Pa20Factory.eINSTANCE.createFirstNMovesProtectionRule();
        rule.setNumProtectedMoves(3);

        assertFalse(rule.validate(game, TestSupport.move(0, 0, 2, 2)), "returned boolean is false");
    }

    @Test
    void test10_protection_rule_02_active_non_capture_allowed() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 3, p1, p2);
        game.setNumMoves(1);
        FirstNMovesProtectionRule rule = Pa20Factory.eINSTANCE.createFirstNMovesProtectionRule();
        rule.setNumProtectedMoves(3);

        assertTrue(rule.validate(game, TestSupport.move(0, 0, 2, 2)), "returned boolean is true");
    }

    @Test
    void test10_protection_rule_03_inactive_capture_allowed() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 3, p1, p2);
        game.setNumMoves(3);
        TestSupport.put(game, 2, 2, TestSupport.archer(p2));
        FirstNMovesProtectionRule rule = Pa20Factory.eINSTANCE.createFirstNMovesProtectionRule();
        rule.setNumProtectedMoves(3);

        assertTrue(rule.validate(game, TestSupport.move(0, 0, 2, 2)), "returned boolean is true");
    }
}
