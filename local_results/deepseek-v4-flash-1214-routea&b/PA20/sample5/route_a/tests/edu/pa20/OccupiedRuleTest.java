package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OccupiedRuleTest extends BaseTest {

    @Test
    void acceptsOccupiedSourceSquare() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 0, p1, p2);
        c.addInitialPiece(newKnight(p1), 1, 1);
        JesonMor game = newGame(c);
        OccupiedRule rule = Pa20Factory.eINSTANCE.createOccupiedRule();

        assertTrue(rule.validate(game, move(1, 1, 0, 0)));
    }

    @Test
    void rejectsEmptySourceSquare() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        JesonMor game = newGame(newConfiguration(5, 0, p1, p2));
        OccupiedRule rule = Pa20Factory.eINSTANCE.createOccupiedRule();

        assertFalse(rule.validate(game, move(3, 3, 0, 0)));
    }
}
