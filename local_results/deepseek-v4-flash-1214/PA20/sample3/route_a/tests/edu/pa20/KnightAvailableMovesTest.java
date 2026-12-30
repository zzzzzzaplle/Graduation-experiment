package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class KnightAvailableMovesTest {

    private static void assertKnightMovesValid(JesonMor game, Knight knight, Place source, EList<Move> moves) {
        for (Move move : moves) {
            assertEquals(source.getX(), move.getSource().getX());
            assertEquals(source.getY(), move.getSource().getY());
            int dx = Math.abs(move.getDestination().getX() - source.getX());
            int dy = Math.abs(move.getDestination().getY() - source.getY());
            assertTrue((dx == 2 && dy == 1) || (dx == 1 && dy == 2),
                    "every returned destination is an L-shaped displacement from source");

            int legX = source.getX();
            int legY = source.getY();
            if (dx == 2) {
                legX += Integer.signum(move.getDestination().getX() - source.getX());
            } else {
                legY += Integer.signum(move.getDestination().getY() - source.getY());
            }
            assertNull(game.getPiece(legX, legY), "no returned move is blocked by a piece on its leg square");

            Piece target = game.getPiece(move.getDestination());
            assertTrue(target == null || !target.getPlayer().equal(knight.getPlayer()),
                    "no returned destination holds a friendly piece");
        }
    }

    @Test
    void test02_knight_available_moves_01_invalid_source() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        Knight knight = TestSupport.knight(p1);
        TestSupport.put(game, 2, 2, knight);

        Place source = TestSupport.place(0, 0);
        EList<Move> moves = knight.getAvailableMoves(game, source);

        assertTrue(moves.isEmpty(), "returned list is empty");
    }

    @Test
    void test02_knight_available_moves_02_unblocked() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        Knight knight = TestSupport.knight(p1);
        TestSupport.put(game, 2, 2, knight);

        Place source = TestSupport.place(2, 2);
        EList<Move> moves = knight.getAvailableMoves(game, source);

        assertTrue(!moves.isEmpty(), "returned list is non-empty");
        assertKnightMovesValid(game, knight, source, moves);
    }

    @Test
    void test02_knight_available_moves_03_all_legs_blocked() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        Knight knight = TestSupport.knight(p1);
        TestSupport.put(game, 2, 2, knight);
        TestSupport.put(game, 1, 2, TestSupport.archer(p2));
        TestSupport.put(game, 3, 2, TestSupport.archer(p2));
        TestSupport.put(game, 2, 1, TestSupport.archer(p2));
        TestSupport.put(game, 2, 3, TestSupport.archer(p2));

        EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));

        assertTrue(moves.isEmpty(), "returned list is empty");
    }
}
