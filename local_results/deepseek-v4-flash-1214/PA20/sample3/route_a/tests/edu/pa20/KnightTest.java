package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class KnightTest {

    @Test
    void knightAtCenterOnEmptyBoardHasEightMoves() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        TestFixtures.put(game.getBoard(), knight, 2, 2);

        EList<Move> moves = knight.getAvailableMoves(game, TestFixtures.place(2, 2));

        assertNotNull(moves);
        assertEquals(8, moves.size());
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 0, 1));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 0, 3));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 1, 0));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 1, 4));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 3, 0));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 3, 4));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 4, 1));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 4, 3));
    }

    @Test
    void knightAtCornerHasTwoMoves() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        TestFixtures.put(game.getBoard(), knight, 0, 0);

        EList<Move> moves = knight.getAvailableMoves(game, TestFixtures.place(0, 0));

        assertNotNull(moves);
        assertEquals(2, moves.size());
        assertTrue(TestFixtures.containsMove(moves, 0, 0, 1, 2));
        assertTrue(TestFixtures.containsMove(moves, 0, 0, 2, 1));
    }

    @Test
    void blockingPieceRemovesBlockedKnightMoves() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Archer blocker = TestFixtures.owned(TestFixtures.F.createArcher(), p2);
        TestFixtures.put(game.getBoard(), knight, 2, 2);
        TestFixtures.put(game.getBoard(), blocker, 2, 3);

        EList<Move> moves = knight.getAvailableMoves(game, TestFixtures.place(2, 2));

        assertNotNull(moves);
        assertEquals(6, moves.size());
        assertFalse(TestFixtures.containsMove(moves, 2, 2, 1, 4));
        assertFalse(TestFixtures.containsMove(moves, 2, 2, 3, 4));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 0, 1));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 0, 3));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 1, 0));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 3, 0));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 4, 1));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 4, 3));
    }

    @Test
    void friendlyDestinationIsExcludedFromKnightMoves() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Archer friendly = TestFixtures.owned(TestFixtures.F.createArcher(), p1);
        TestFixtures.put(game.getBoard(), knight, 2, 2);
        TestFixtures.put(game.getBoard(), friendly, 1, 4);

        EList<Move> moves = knight.getAvailableMoves(game, TestFixtures.place(2, 2));

        assertNotNull(moves);
        assertFalse(TestFixtures.containsMove(moves, 2, 2, 1, 4));
        assertEquals(7, moves.size());
    }

    @Test
    void enemyDestinationIsAllowedWhenProtectionOver() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Archer enemy = TestFixtures.owned(TestFixtures.F.createArcher(), p2);
        TestFixtures.put(game.getBoard(), knight, 2, 2);
        TestFixtures.put(game.getBoard(), enemy, 1, 4);

        EList<Move> moves = knight.getAvailableMoves(game, TestFixtures.place(2, 2));

        assertNotNull(moves);
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 1, 4));
        assertEquals(8, moves.size());
    }

    @Test
    void enemyDestinationIsExcludedDuringProtection() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 2, p1, p2);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Archer enemy = TestFixtures.owned(TestFixtures.F.createArcher(), p2);
        TestFixtures.put(game.getBoard(), knight, 2, 2);
        TestFixtures.put(game.getBoard(), enemy, 1, 4);

        EList<Move> moves = knight.getAvailableMoves(game, TestFixtures.place(2, 2));

        assertNotNull(moves);
        assertFalse(TestFixtures.containsMove(moves, 2, 2, 1, 4));
        assertEquals(7, moves.size());
    }
}
