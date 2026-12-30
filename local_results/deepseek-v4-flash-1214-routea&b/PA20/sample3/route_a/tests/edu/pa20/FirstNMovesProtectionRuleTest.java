package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class FirstNMovesProtectionRuleTest {

    @Test
    void captureDuringProtectionIsInvalid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 3, p1, p2);
        game.setNumMoves(1);
        Knight mine = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Archer enemy = TestFixtures.owned(TestFixtures.F.createArcher(), p2);
        TestFixtures.put(game.getBoard(), mine, 0, 0);
        TestFixtures.put(game.getBoard(), enemy, 1, 2);
        FirstNMovesProtectionRule rule = TestFixtures.F.createFirstNMovesProtectionRule();
        rule.setNumProtectedMoves(3);

        assertFalse(rule.validate(game, TestFixtures.move(0, 0, 1, 2)));
    }

    @Test
    void nonCapturingMoveDuringProtectionIsValid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 3, p1, p2);
        game.setNumMoves(1);
        Knight mine = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        TestFixtures.put(game.getBoard(), mine, 0, 0);
        FirstNMovesProtectionRule rule = TestFixtures.F.createFirstNMovesProtectionRule();
        rule.setNumProtectedMoves(3);

        assertTrue(rule.validate(game, TestFixtures.move(0, 0, 1, 2)));
    }

    @Test
    void captureAfterProtectionIsValid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 3, p1, p2);
        game.setNumMoves(3);
        Knight mine = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Archer enemy = TestFixtures.owned(TestFixtures.F.createArcher(), p2);
        TestFixtures.put(game.getBoard(), mine, 0, 0);
        TestFixtures.put(game.getBoard(), enemy, 1, 2);
        FirstNMovesProtectionRule rule = TestFixtures.F.createFirstNMovesProtectionRule();
        rule.setNumProtectedMoves(3);

        assertTrue(rule.validate(game, TestFixtures.move(0, 0, 1, 2)));
    }

    @Test
    void protectionBoundaryIsStrict() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 3, p1, p2);
        game.setNumMoves(2);
        Knight mine = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Archer enemy = TestFixtures.owned(TestFixtures.F.createArcher(), p2);
        TestFixtures.put(game.getBoard(), mine, 0, 0);
        TestFixtures.put(game.getBoard(), enemy, 1, 2);
        FirstNMovesProtectionRule rule = TestFixtures.F.createFirstNMovesProtectionRule();
        rule.setNumProtectedMoves(3);

        assertFalse(rule.validate(game, TestFixtures.move(0, 0, 1, 2)));
    }
}
