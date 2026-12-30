package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class OutOfBoundaryRuleTest {

    @Test
    void moveInsideBoardIsValid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        OutOfBoundaryRule rule = TestFixtures.F.createOutOfBoundaryRule();

        assertTrue(rule.validate(game, TestFixtures.move(0, 0, 4, 4)));
        assertTrue(rule.validate(game, TestFixtures.move(2, 2, 0, 4)));
    }

    @Test
    void destinationOutsideBoardIsInvalid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        OutOfBoundaryRule rule = TestFixtures.F.createOutOfBoundaryRule();

        assertFalse(rule.validate(game, TestFixtures.move(0, 0, 5, 1)));
        assertFalse(rule.validate(game, TestFixtures.move(0, 0, 1, -1)));
    }

    @Test
    void sourceOutsideBoardIsInvalid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        OutOfBoundaryRule rule = TestFixtures.F.createOutOfBoundaryRule();

        assertFalse(rule.validate(game, TestFixtures.move(-1, 0, 2, 2)));
        assertFalse(rule.validate(game, TestFixtures.move(5, 0, 2, 2)));
    }
}
