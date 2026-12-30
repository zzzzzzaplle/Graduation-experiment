package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OccupiedRuleTest {

    @Test
    void test05_occupied_rule_01_source_occupied() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        TestSupport.put(game, 1, 1, TestSupport.knight(p1));
        OccupiedRule rule = Pa20Factory.eINSTANCE.createOccupiedRule();

        assertTrue(rule.validate(game, TestSupport.move(1, 1, 2, 2)), "returned boolean is true");
    }

    @Test
    void test05_occupied_rule_02_source_empty() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        OccupiedRule rule = Pa20Factory.eINSTANCE.createOccupiedRule();

        assertFalse(rule.validate(game, TestSupport.move(0, 0, 1, 1)), "returned boolean is false");
    }
}
