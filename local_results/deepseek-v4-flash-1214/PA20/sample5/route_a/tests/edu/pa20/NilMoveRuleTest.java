package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NilMoveRuleTest extends BaseTest {

    @Test
    void rejectsMoveWithSameSourceAndDestination() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        JesonMor game = newGame(newConfiguration(5, 0, p1, p2));
        NilMoveRule rule = Pa20Factory.eINSTANCE.createNilMoveRule();

        assertFalse(rule.validate(game, move(1, 1, 1, 1)));
        assertFalse(rule.validate(game, move(0, 0, 0, 0)));
    }

    @Test
    void acceptsMoveWithDistinctSquares() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        JesonMor game = newGame(newConfiguration(5, 0, p1, p2));
        NilMoveRule rule = Pa20Factory.eINSTANCE.createNilMoveRule();

        assertTrue(rule.validate(game, move(1, 1, 2, 1)));
        assertTrue(rule.validate(game, move(0, 0, 0, 1)));
    }
}
