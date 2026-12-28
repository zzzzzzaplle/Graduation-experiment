package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class VacantRuleTest extends BaseTest {

    @Test
    void acceptsVacantAndOpponentOccupiedDestinations() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 0, p1, p2);
        c.addInitialPiece(newKnight(p1), 0, 0);
        c.addInitialPiece(newKnight(p2), 0, 1);
        JesonMor game = newGame(c);
        VacantRule rule = Pa20Factory.eINSTANCE.createVacantRule();

        assertTrue(rule.validate(game, move(0, 0, 1, 1)));
        assertTrue(rule.validate(game, move(0, 0, 0, 1)));
    }

    @Test
    void rejectsFriendlyOccupiedDestination() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 0, p1, p2);
        c.addInitialPiece(newKnight(p1), 0, 0);
        c.addInitialPiece(newKnight(p1), 1, 0);
        JesonMor game = newGame(c);
        VacantRule rule = Pa20Factory.eINSTANCE.createVacantRule();

        assertFalse(rule.validate(game, move(0, 0, 1, 0)));
    }
}
