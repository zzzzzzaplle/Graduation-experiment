package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class KnightMoveRuleTest {

    @Test
    void lShapedMovesAreValid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(7, 0, p1, p2);
        KnightMoveRule rule = TestFixtures.F.createKnightMoveRule();

        assertTrue(rule.validate(game, TestFixtures.move(0, 0, 1, 2)));
        assertTrue(rule.validate(game, TestFixtures.move(0, 0, 2, 1)));
        assertTrue(rule.validate(game, TestFixtures.move(3, 3, 1, 2)));
        assertTrue(rule.validate(game, TestFixtures.move(3, 3, 5, 4)));
        assertTrue(rule.validate(game, TestFixtures.move(3, 3, 4, 5)));
    }

    @Test
    void nonLShapedMovesAreInvalid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(7, 0, p1, p2);
        KnightMoveRule rule = TestFixtures.F.createKnightMoveRule();

        assertFalse(rule.validate(game, TestFixtures.move(0, 0, 0, 1)));
        assertFalse(rule.validate(game, TestFixtures.move(0, 0, 1, 1)));
        assertFalse(rule.validate(game, TestFixtures.move(0, 0, 3, 1)));
        assertFalse(rule.validate(game, TestFixtures.move(0, 0, 2, 2)));
    }
}
