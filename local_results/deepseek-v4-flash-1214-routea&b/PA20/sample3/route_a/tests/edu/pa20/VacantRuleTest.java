package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class VacantRuleTest {

    @Test
    void sourceWithPieceAndEmptyDestinationIsValid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        TestFixtures.put(game.getBoard(), knight, 0, 0);
        VacantRule rule = TestFixtures.F.createVacantRule();

        assertTrue(rule.validate(game, TestFixtures.move(0, 0, 1, 2)));
    }

    @Test
    void sourceWithoutPieceIsInvalid() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Archer enemy = TestFixtures.owned(TestFixtures.F.createArcher(), p2);
        TestFixtures.put(game.getBoard(), enemy, 1, 2);
        VacantRule rule = TestFixtures.F.createVacantRule();

        assertFalse(rule.validate(game, TestFixtures.move(0, 0, 1, 2)));
    }
}
