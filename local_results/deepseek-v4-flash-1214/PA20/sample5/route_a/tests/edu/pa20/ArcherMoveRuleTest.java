package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ArcherMoveRuleTest extends BaseTest {

    private JesonMor gameWith(Player p1, Player p2, int[][] pieces) {
        Configuration c = newConfiguration(7, 0, p1, p2);
        for (int i = 0; i < pieces.length; i++) {
            int[] spec = pieces[i];
            Player owner = spec[2] == 1 ? p1 : p2;
            Piece piece = spec[3] == 1 ? newArcher(owner) : newKnight(owner);
            c.addInitialPiece(piece, spec[0], spec[1]);
        }
        return newGame(c);
    }

    @Test
    void rejectsNilAndNonOrthogonalMoves() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        JesonMor game = gameWith(p1, p2, new int[][] {{2, 2, 1, 1}});
        ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

        assertFalse(rule.validate(game, move(2, 2, 2, 2)));
        assertFalse(rule.validate(game, move(2, 2, 3, 3)));
        assertFalse(rule.validate(game, move(2, 2, 4, 1)));
    }

    @Test
    void acceptsVacantDestinationWithClearPath() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        JesonMor game = gameWith(p1, p2, new int[][] {{2, 2, 1, 1}});
        ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

        assertTrue(rule.validate(game, move(2, 2, 5, 2)));
        assertTrue(rule.validate(game, move(2, 2, 0, 2)));
        assertTrue(rule.validate(game, move(2, 2, 2, 0)));
        assertTrue(rule.validate(game, move(2, 2, 2, 6)));
    }

    @Test
    void rejectsVacantDestinationWithBlockedPath() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        JesonMor game = gameWith(p1, p2, new int[][] {{2, 2, 1, 1}, {3, 2, 2, 0}});
        ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

        assertFalse(rule.validate(game, move(2, 2, 4, 2)));
        assertFalse(rule.validate(game, move(2, 2, 6, 2)));
    }

    @Test
    void acceptsOccupiedDestinationWithExactlyOneScreen() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        JesonMor game = gameWith(p1, p2,
                new int[][] {{2, 2, 1, 1}, {3, 2, 2, 0}, {5, 2, 2, 0}});
        ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

        assertTrue(rule.validate(game, move(2, 2, 5, 2)));
    }

    @Test
    void rejectsOccupiedDestinationWithZeroScreens() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        JesonMor game = gameWith(p1, p2, new int[][] {{2, 2, 1, 1}, {4, 2, 2, 0}});
        ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

        assertFalse(rule.validate(game, move(2, 2, 4, 2)));
    }

    @Test
    void rejectsOccupiedDestinationWithTwoScreens() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        JesonMor game = gameWith(p1, p2,
                new int[][] {{2, 2, 1, 1}, {3, 2, 2, 0}, {4, 2, 2, 0}, {5, 2, 2, 0}});
        ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

        assertFalse(rule.validate(game, move(2, 2, 5, 2)));
    }

    @Test
    void ignoresOwnershipOfDestinationWhenOneScreenPresent() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        JesonMor game = gameWith(p1, p2,
                new int[][] {{2, 2, 1, 1}, {3, 2, 2, 0}, {5, 2, 1, 0}});
        ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

        assertTrue(rule.validate(game, move(2, 2, 5, 2)));
    }

    @Test
    void supportsVerticalCaptureWithScreen() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        JesonMor game = gameWith(p1, p2,
                new int[][] {{2, 2, 1, 1}, {2, 4, 2, 0}, {2, 6, 2, 0}});
        ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

        assertTrue(rule.validate(game, move(2, 2, 2, 6)));
    }
}
