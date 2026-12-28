package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class KnightBlockRuleTest extends BaseTest {

    @Test
    void allowsLShapedMoveWhenHorizontalLegIsVacant() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(7, 0, p1, p2);
        c.addInitialPiece(newKnight(p1), 2, 2);
        JesonMor game = newGame(c);
        KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();

        assertTrue(rule.validate(game, move(2, 2, 4, 3)));
        assertTrue(rule.validate(game, move(2, 2, 4, 1)));
    }

    @Test
    void rejectsLShapedMoveWhenTwoSquareAxisLegIsOccupied() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(7, 0, p1, p2);
        c.addInitialPiece(newKnight(p1), 2, 2);
        c.addInitialPiece(newKnight(p2), 3, 2);
        JesonMor game = newGame(c);
        KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();

        assertFalse(rule.validate(game, move(2, 2, 4, 3)));
        assertFalse(rule.validate(game, move(2, 2, 4, 1)));
    }

    @Test
    void allowsVerticalLShapeWhenVerticalLegIsVacantEvenIfHorizontalSquareOccupied() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(7, 0, p1, p2);
        c.addInitialPiece(newKnight(p1), 2, 2);
        c.addInitialPiece(newKnight(p2), 3, 2);
        JesonMor game = newGame(c);
        KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();

        assertTrue(rule.validate(game, move(2, 2, 3, 4)));
        assertTrue(rule.validate(game, move(2, 2, 1, 4)));
    }

    @Test
    void rejectsVerticalLShapeWhenVerticalLegIsOccupied() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(7, 0, p1, p2);
        c.addInitialPiece(newKnight(p1), 2, 2);
        c.addInitialPiece(newKnight(p2), 2, 3);
        JesonMor game = newGame(c);
        KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();

        assertFalse(rule.validate(game, move(2, 2, 3, 4)));
        assertFalse(rule.validate(game, move(2, 2, 1, 4)));
    }

    @Test
    void handlesNegativeDisplacementsWithCorrectLeg() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(7, 0, p1, p2);
        c.addInitialPiece(newKnight(p1), 4, 4);
        c.addInitialPiece(newKnight(p2), 3, 4);
        JesonMor game = newGame(c);
        KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();

        assertFalse(rule.validate(game, move(4, 4, 2, 3)));
        assertFalse(rule.validate(game, move(4, 4, 2, 5)));
        assertTrue(rule.validate(game, move(4, 4, 3, 2)));
        assertTrue(rule.validate(game, move(4, 4, 5, 2)));
    }

    @Test
    void rejectsNonLShapedMove() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(7, 0, p1, p2);
        c.addInitialPiece(newKnight(p1), 2, 2);
        JesonMor game = newGame(c);
        KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();

        assertFalse(rule.validate(game, move(2, 2, 2, 3)));
        assertFalse(rule.validate(game, move(2, 2, 3, 3)));
        assertFalse(rule.validate(game, move(2, 2, 2, 2)));
    }
}
