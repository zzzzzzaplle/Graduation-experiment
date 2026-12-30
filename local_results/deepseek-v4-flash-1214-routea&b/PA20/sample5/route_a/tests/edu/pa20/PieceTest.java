package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class PieceTest extends BaseTest {

    @Test
    void knightLabelIsK() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Piece piece = newKnight(p1);
        assertEquals('K', piece.getLabel());
    }

    @Test
    void archerLabelIsA() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Piece piece = newArcher(p1);
        assertEquals('A', piece.getLabel());
    }

    @Test
    void getAvailableMovesDispatchesToKnightBehavior() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 0, p1, p2);
        Piece knight = newKnight(p1);
        c.addInitialPiece(knight, 0, 0);
        JesonMor game = newGame(c);

        EList<Move> moves = knight.getAvailableMoves(game, place(0, 0));

        assertNotNull(moves);
        assertEquals(2, moves.size());
        assertHasMove(moves, 0, 0, 2, 1);
        assertHasMove(moves, 0, 0, 1, 2);
    }

    @Test
    void getAvailableMovesDispatchesToArcherBehavior() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 0, p1, p2);
        Piece archer = newArcher(p1);
        c.addInitialPiece(archer, 0, 0);
        JesonMor game = newGame(c);

        EList<Move> moves = archer.getAvailableMoves(game, place(0, 0));

        assertNotNull(moves);
        assertEquals(8, moves.size());
        assertHasMove(moves, 0, 0, 4, 0);
        assertHasMove(moves, 0, 0, 0, 4);
        assertFalse(hasMove(moves, 0, 0, 1, 1));
    }
}
