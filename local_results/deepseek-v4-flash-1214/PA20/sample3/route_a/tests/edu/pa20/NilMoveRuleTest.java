package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class NilMoveRuleTest {

    @Test
    void moveWithDifferentSourceAndDestinationIsValid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        NilMoveRule rule = TestFixtures.F.createNilMoveRule();

        assertTrue(rule.validate(game, TestFixtures.move(0, 0, 1, 0)));
        assertTrue(rule.validate(game, TestFixtures.move(2, 2, 3, 3)));
    }

    @Test
    void moveWithSameSourceAndDestinationIsInvalid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        NilMoveRule rule = TestFixtures.F.createNilMoveRule();

        assertFalse(rule.validate(game, TestFixtures.move(2, 2, 2, 2)));
    }
}
