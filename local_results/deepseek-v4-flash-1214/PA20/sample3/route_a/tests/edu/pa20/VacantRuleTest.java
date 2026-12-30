package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class VacantRuleTest {

    private JesonMor game;
    private VacantRule rule;

    private void setUpBoard() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        game = TestSupport.newGame(5, 0, p1, p2);
        TestSupport.put(game, 1, 1, TestSupport.knight(p1));
        TestSupport.put(game, 1, 3, TestSupport.archer(p1));
        TestSupport.put(game, 3, 1, TestSupport.archer(p2));
        rule = Pa20Factory.eINSTANCE.createVacantRule();
    }

    @Test
    void test07_vacant_rule_01_source_empty() {
        setUpBoard();

        assertFalse(rule.validate(game, TestSupport.move(0, 0, 2, 2)), "returned boolean is false");
    }

    @Test
    void test07_vacant_rule_02_friendly_destination() {
        setUpBoard();

        assertFalse(rule.validate(game, TestSupport.move(1, 1, 1, 3)), "returned boolean is false");
    }

    @Test
    void test07_vacant_rule_03_empty_destination() {
        setUpBoard();

        assertTrue(rule.validate(game, TestSupport.move(1, 1, 2, 2)), "returned boolean is true");
    }

    @Test
    void test07_vacant_rule_04_opponent_destination() {
        setUpBoard();

        assertTrue(rule.validate(game, TestSupport.move(1, 1, 3, 1)), "returned boolean is true");
    }
}
