package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class KnightBlockRuleTest {

    @Test
    void unblockedKnightMoveIsValid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(7, 0, p1, p2);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        TestFixtures.put(game.getBoard(), knight, 3, 3);
        KnightBlockRule rule = TestFixtures.F.createKnightBlockRule();

        assertTrue(rule.validate(game, TestFixtures.move(3, 3, 5, 4)));
        assertTrue(rule.validate(game, TestFixtures.move(3, 3, 2, 5)));
    }

    @Test
    void blockingSquareOnHorizontalTwoAxisIsDetected() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(7, 0, p1, p2);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Archer blocker = TestFixtures.owned(TestFixtures.F.createArcher(), p2);
        TestFixtures.put(game.getBoard(), knight, 3, 3);
        TestFixtures.put(game.getBoard(), blocker, 4, 3);
        KnightBlockRule rule = TestFixtures.F.createKnightBlockRule();

        assertFalse(rule.validate(game, TestFixtures.move(3, 3, 5, 4)));
        assertFalse(rule.validate(game, TestFixtures.move(3, 3, 5, 2)));
    }

    @Test
    void blockingSquareOnVerticalTwoAxisIsDetected() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(7, 0, p1, p2);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Archer blocker = TestFixtures.owned(TestFixtures.F.createArcher(), p2);
        TestFixtures.put(game.getBoard(), knight, 3, 3);
        TestFixtures.put(game.getBoard(), blocker, 3, 4);
        KnightBlockRule rule = TestFixtures.F.createKnightBlockRule();

        assertFalse(rule.validate(game, TestFixtures.move(3, 3, 2, 5)));
        assertFalse(rule.validate(game, TestFixtures.move(3, 3, 4, 5)));
        assertTrue(rule.validate(game, TestFixtures.move(3, 3, 5, 4)));
    }
}
