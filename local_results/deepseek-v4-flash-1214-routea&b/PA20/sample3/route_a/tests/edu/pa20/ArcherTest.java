package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class ArcherTest {

    @Test
    void archerAtCenterOnEmptyBoardHasOrthogonalMoves() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Archer archer = TestFixtures.owned(TestFixtures.F.createArcher(), p1);
        TestFixtures.put(game.getBoard(), archer, 2, 2);

        EList<Move> moves = archer.getAvailableMoves(game, TestFixtures.place(2, 2));

        assertNotNull(moves);
        assertEquals(8, moves.size());
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 0, 2));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 1, 2));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 3, 2));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 4, 2));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 2, 0));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 2, 1));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 2, 3));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 2, 4));
    }

    @Test
    void archerCannotCaptureWithoutScreenOrCaptureFriendly() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Archer archer = TestFixtures.owned(TestFixtures.F.createArcher(), p1);
        Knight enemy = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        Knight friendly = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        TestFixtures.put(game.getBoard(), archer, 2, 2);
        TestFixtures.put(game.getBoard(), enemy, 0, 2);
        TestFixtures.put(game.getBoard(), friendly, 4, 2);

        EList<Move> moves = archer.getAvailableMoves(game, TestFixtures.place(2, 2));

        assertNotNull(moves);
        assertFalse(TestFixtures.containsMove(moves, 2, 2, 0, 2));
        assertFalse(TestFixtures.containsMove(moves, 2, 2, 4, 2));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 1, 2));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 3, 2));
        assertEquals(6, moves.size());
    }

    @Test
    void archerCanCaptureEnemyWithExactlyOneScreen() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Archer archer = TestFixtures.owned(TestFixtures.F.createArcher(), p1);
        Knight enemy = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        Knight screen = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        TestFixtures.put(game.getBoard(), archer, 2, 2);
        TestFixtures.put(game.getBoard(), screen, 1, 2);
        TestFixtures.put(game.getBoard(), enemy, 0, 2);

        EList<Move> moves = archer.getAvailableMoves(game, TestFixtures.place(2, 2));

        assertNotNull(moves);
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 0, 2));
        assertFalse(TestFixtures.containsMove(moves, 2, 2, 1, 2));
    }

    @Test
    void archerCannotCaptureWithTwoScreens() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(7, 0, p1, p2);
        Archer archer = TestFixtures.owned(TestFixtures.F.createArcher(), p1);
        Knight screen1 = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        Knight screen2 = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        Knight enemy = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        TestFixtures.put(game.getBoard(), archer, 0, 0);
        TestFixtures.put(game.getBoard(), screen1, 1, 0);
        TestFixtures.put(game.getBoard(), screen2, 2, 0);
        TestFixtures.put(game.getBoard(), enemy, 3, 0);

        EList<Move> moves = archer.getAvailableMoves(game, TestFixtures.place(0, 0));

        assertNotNull(moves);
        assertFalse(TestFixtures.containsMove(moves, 0, 0, 3, 0));
    }

    @Test
    void archerCaptureIsExcludedDuringProtection() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 2, p1, p2);
        Archer archer = TestFixtures.owned(TestFixtures.F.createArcher(), p1);
        Knight enemy = TestFixtures.owned(TestFixtures.F.createKnight(), p2);
        Knight screen = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        TestFixtures.put(game.getBoard(), archer, 2, 2);
        TestFixtures.put(game.getBoard(), screen, 1, 2);
        TestFixtures.put(game.getBoard(), enemy, 0, 2);

        EList<Move> moves = archer.getAvailableMoves(game, TestFixtures.place(2, 2));

        assertNotNull(moves);
        assertFalse(TestFixtures.containsMove(moves, 2, 2, 0, 2));
    }
}
