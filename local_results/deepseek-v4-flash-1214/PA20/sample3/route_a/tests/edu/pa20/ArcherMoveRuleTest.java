package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class ArcherMoveRuleTest {

    @Test
    void clearOrthogonalNonCaptureMoveIsValid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(7, 0, p1, p2);
        Archer archer = TestFixtures.owned(TestFixtures.F.createArcher(), p1);
        TestFixtures.put(game.getBoard(), archer, 1, 1);
        ArcherMoveRule rule = TestFixtures.F.createArcherMoveRule();

        assertTrue(rule.validate(game, TestFixtures.move(1, 1, 5, 1)));
        assertTrue(rule.validate(game, TestFixtures.move(1, 1, 1, 5)));
    }

    @Test
    void nonOrthogonalMoveIsInvalid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(7, 0, p1, p2);
        Archer archer = TestFixtures.owned(TestFixtures.F.createArcher(), p1);
        TestFixtures.put(game.getBoard(), archer, 1, 1);
        ArcherMoveRule rule = TestFixtures.F.createArcherMoveRule();

        assertFalse(rule.validate(game, TestFixtures.move(1, 1, 3, 3)));
        assertFalse(rule.validate(game, TestFixtures.move(1, 1, 2, 3)));
    }

    @Test
    void blockedNonCaptureMoveIsInvalid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(7, 0, p1, p2);
        Archer archer = TestFixtures.owned(TestFixtures.F.createArcher(), p1);
        Knight blocker = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        TestFixtures.put(game.getBoard(), archer, 1, 1);
        TestFixtures.put(game.getBoard(), blocker, 3, 1);
        ArcherMoveRule rule = TestFixtures.F.createArcherMoveRule();

        assertFalse(rule.validate(game, TestFixtures.move(1, 1, 5, 1)));
    }

    @Test
    void captureWithoutScreenIsInvalid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(7, 0, p1, p2);
        Archer archer = TestFixtures.owned(TestFixtures.F.createArcher(), p1);
        Knight enemy = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        TestFixtures.put(game.getBoard(), archer, 1, 1);
        TestFixtures.put(game.getBoard(), enemy, 5, 1);
        ArcherMoveRule rule = TestFixtures.F.createArcherMoveRule();

        assertFalse(rule.validate(game, TestFixtures.move(1, 1, 5, 1)));
    }

    @Test
    void captureWithExactlyOneScreenIsValid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(7, 0, p1, p2);
        Archer archer = TestFixtures.owned(TestFixtures.F.createArcher(), p1);
        Knight screen = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Knight enemy = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        TestFixtures.put(game.getBoard(), archer, 1, 1);
        TestFixtures.put(game.getBoard(), screen, 3, 1);
        TestFixtures.put(game.getBoard(), enemy, 5, 1);
        ArcherMoveRule rule = TestFixtures.F.createArcherMoveRule();

        assertTrue(rule.validate(game, TestFixtures.move(1, 1, 5, 1)));
    }

    @Test
    void captureWithTwoScreensIsInvalid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(7, 0, p1, p2);
        Archer archer = TestFixtures.owned(TestFixtures.F.createArcher(), p1);
        Knight screen1 = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Knight screen2 = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        Knight enemy = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        TestFixtures.put(game.getBoard(), archer, 1, 1);
        TestFixtures.put(game.getBoard(), screen1, 3, 1);
        TestFixtures.put(game.getBoard(), screen2, 4, 1);
        TestFixtures.put(game.getBoard(), enemy, 5, 1);
        ArcherMoveRule rule = TestFixtures.F.createArcherMoveRule();

        assertFalse(rule.validate(game, TestFixtures.move(1, 1, 5, 1)));
    }
}
