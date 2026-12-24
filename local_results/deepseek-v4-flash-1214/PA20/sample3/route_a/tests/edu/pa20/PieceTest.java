package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class PieceTest {

    @Test
    void knightLabelIsK() {
        Piece piece = TestFixtures.F.createKnight();
        assertEquals('K', piece.getLabel());
    }

    @Test
    void archerLabelIsA() {
        Piece piece = TestFixtures.F.createArcher();
        assertEquals('A', piece.getLabel());
    }

    @Test
    void getAvailableMovesDispatchesToConcreteKnight() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Knight knight = TestFixtures.owned(TestFixtures.F.createKnight(), p1);
        TestFixtures.put(game.getBoard(), knight, 2, 2);

        Piece piece = knight;
        EList<Move> moves = piece.getAvailableMoves(game, TestFixtures.place(2, 2));

        assertNotNull(moves);
        assertEquals(8, moves.size());
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 1, 4));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 4, 1));
    }

    @Test
    void getAvailableMovesDispatchesToConcreteArcher() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        Archer archer = TestFixtures.owned(TestFixtures.F.createArcher(), p1);
        TestFixtures.put(game.getBoard(), archer, 2, 2);

        Piece piece = archer;
        EList<Move> moves = piece.getAvailableMoves(game, TestFixtures.place(2, 2));

        assertNotNull(moves);
        assertEquals(8, moves.size());
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 0, 2));
        assertTrue(TestFixtures.containsMove(moves, 2, 2, 2, 4));
    }
}
