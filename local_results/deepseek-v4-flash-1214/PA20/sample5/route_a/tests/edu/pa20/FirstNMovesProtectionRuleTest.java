package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FirstNMovesProtectionRuleTest extends BaseTest {

    @Test
    void rejectsOpponentCaptureWhileProtectionIsActive() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 3, p1, p2);
        c.addInitialPiece(newKnight(p1), 0, 0);
        c.addInitialPiece(newKnight(p2), 1, 0);
        JesonMor game = newGame(c);
        game.setCurrentPlayer(p1);
        game.setNumMoves(0);
        FirstNMovesProtectionRule rule = Pa20Factory.eINSTANCE.createFirstNMovesProtectionRule();
        rule.setNumProtectedMoves(3);

        assertFalse(rule.validate(game, move(0, 0, 1, 0)));
        game.setNumMoves(2);
        assertFalse(rule.validate(game, move(0, 0, 1, 0)));
    }

    @Test
    void allowsNonCaptureMoveWhileProtectionIsActive() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 3, p1, p2);
        c.addInitialPiece(newKnight(p1), 0, 0);
        c.addInitialPiece(newKnight(p1), 0, 1);
        JesonMor game = newGame(c);
        game.setCurrentPlayer(p1);
        game.setNumMoves(0);
        FirstNMovesProtectionRule rule = Pa20Factory.eINSTANCE.createFirstNMovesProtectionRule();
        rule.setNumProtectedMoves(3);

        assertTrue(rule.validate(game, move(0, 0, 1, 1)));
        assertTrue(rule.validate(game, move(0, 0, 0, 1)));
    }

    @Test
    void allowsCapturesOnceProtectionIsInactive() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 3, p1, p2);
        c.addInitialPiece(newKnight(p1), 0, 0);
        c.addInitialPiece(newKnight(p2), 1, 0);
        JesonMor game = newGame(c);
        game.setCurrentPlayer(p1);
        game.setNumMoves(3);
        FirstNMovesProtectionRule rule = Pa20Factory.eINSTANCE.createFirstNMovesProtectionRule();
        rule.setNumProtectedMoves(3);

        assertTrue(rule.validate(game, move(0, 0, 1, 0)));
        game.setNumMoves(4);
        assertTrue(rule.validate(game, move(0, 0, 1, 0)));
    }

    @Test
    void zeroProtectionNeverBlocksCaptures() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 0, p1, p2);
        c.addInitialPiece(newKnight(p1), 0, 0);
        c.addInitialPiece(newKnight(p2), 1, 0);
        JesonMor game = newGame(c);
        game.setCurrentPlayer(p1);
        FirstNMovesProtectionRule rule = Pa20Factory.eINSTANCE.createFirstNMovesProtectionRule();
        rule.setNumProtectedMoves(0);

        assertTrue(rule.validate(game, move(0, 0, 1, 0)));
    }
}
