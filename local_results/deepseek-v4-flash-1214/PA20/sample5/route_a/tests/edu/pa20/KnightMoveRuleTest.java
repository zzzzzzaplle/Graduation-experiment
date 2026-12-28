package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class KnightMoveRuleTest extends BaseTest {

    @Test
    void acceptsAllKNightLShapes() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        JesonMor game = newGame(newConfiguration(7, 0, p1, p2));
        KnightMoveRule rule = Pa20Factory.eINSTANCE.createKnightMoveRule();

        assertTrue(rule.validate(game, move(2, 2, 4, 3)));
        assertTrue(rule.validate(game, move(2, 2, 4, 1)));
        assertTrue(rule.validate(game, move(2, 2, 0, 3)));
        assertTrue(rule.validate(game, move(2, 2, 0, 1)));
        assertTrue(rule.validate(game, move(2, 2, 3, 4)));
        assertTrue(rule.validate(game, move(2, 2, 1, 4)));
        assertTrue(rule.validate(game, move(2, 2, 3, 0)));
        assertTrue(rule.validate(game, move(2, 2, 1, 0)));
    }

    @Test
    void rejectsNonLShapedMoves() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        JesonMor game = newGame(newConfiguration(7, 0, p1, p2));
        KnightMoveRule rule = Pa20Factory.eINSTANCE.createKnightMoveRule();

        assertFalse(rule.validate(game, move(2, 2, 2, 3)));
        assertFalse(rule.validate(game, move(2, 2, 3, 2)));
        assertFalse(rule.validate(game, move(2, 2, 3, 3)));
        assertFalse(rule.validate(game, move(2, 2, 4, 4)));
        assertFalse(rule.validate(game, move(2, 2, 2, 2)));
        assertFalse(rule.validate(game, move(2, 2, 4, 2)));
        assertFalse(rule.validate(game, move(2, 2, 2, 4)));
    }
}
