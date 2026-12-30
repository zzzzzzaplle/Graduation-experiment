package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class OccupiedRuleTest {

    @Test
    void emptyDestinationIsValid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        TestFixtures.put(game.getBoard(), knight, 0, 0);
        OccupiedRule rule = TestFixtures.F.createOccupiedRule();

        assertTrue(rule.validate(game, TestFixtures.move(0, 0, 1, 2)));
    }

    @Test
    void opponentDestinationIsValid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Knight mine = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Archer opponent = TestFixtures.owned(TestFixtures.F.createArcher(), p2);
        TestFixtures.put(game.getBoard(), mine, 0, 0);
        TestFixtures.put(game.getBoard(), opponent, 1, 2);
        OccupiedRule rule = TestFixtures.F.createOccupiedRule();

        assertTrue(rule.validate(game, TestFixtures.move(0, 0, 1, 2)));
    }

    @Test
    void friendlyDestinationIsInvalid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Knight mine = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Archer friendly = TestFixtures.owned(TestFixtures.F.createArcher(), p1);
        TestFixtures.put(game.getBoard(), mine, 0, 0);
        TestFixtures.put(game.getBoard(), friendly, 1, 2);
        OccupiedRule rule = TestFixtures.F.createOccupiedRule();

        assertFalse(rule.validate(game, TestFixtures.move(0, 0, 1, 2)));
    }
}
