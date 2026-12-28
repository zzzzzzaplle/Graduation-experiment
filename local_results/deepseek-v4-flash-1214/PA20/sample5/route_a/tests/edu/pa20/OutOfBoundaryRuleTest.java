package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OutOfBoundaryRuleTest extends BaseTest {

    @Test
    void acceptsSourceAndDestinationInsideBoard() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        JesonMor game = newGame(newConfiguration(5, 0, p1, p2));
        OutOfBoundaryRule rule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();

        assertTrue(rule.validate(game, move(0, 0, 4, 4)));
        assertTrue(rule.validate(game, move(4, 4, 0, 0)));
        assertTrue(rule.validate(game, move(2, 3, 2, 1)));
    }

    @Test
    void rejectsDestinationOutsideBoard() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        JesonMor game = newGame(newConfiguration(5, 0, p1, p2));
        OutOfBoundaryRule rule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();

        assertFalse(rule.validate(game, move(1, 1, -1, 2)));
        assertFalse(rule.validate(game, move(1, 1, 5, 2)));
        assertFalse(rule.validate(game, move(1, 1, 2, -1)));
        assertFalse(rule.validate(game, move(1, 1, 2, 5)));
    }

    @Test
    void rejectsSourceOutsideBoard() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        JesonMor game = newGame(newConfiguration(5, 0, p1, p2));
        OutOfBoundaryRule rule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();

        assertFalse(rule.validate(game, move(-1, 0, 2, 2)));
        assertFalse(rule.validate(game, move(5, 0, 2, 2)));
        assertFalse(rule.validate(game, move(0, -1, 2, 2)));
        assertFalse(rule.validate(game, move(0, 5, 2, 2)));
    }
}
