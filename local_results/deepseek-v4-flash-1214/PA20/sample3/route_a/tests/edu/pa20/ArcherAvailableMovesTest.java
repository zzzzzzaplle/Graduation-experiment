package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class ArcherAvailableMovesTest {

    private static void assertArcherMovesValid(JesonMor game, Archer archer, Place source, EList<Move> moves) {
        for (Move move : moves) {
            assertEquals(source.getX(), move.getSource().getX());
            assertEquals(source.getY(), move.getSource().getY());
            int dx = move.getDestination().getX() - source.getX();
            int dy = move.getDestination().getY() - source.getY();
            assertTrue(dx == 0 || dy == 0, "every returned move is orthogonal from source with positive distance");
            assertTrue(dx != 0 || dy != 0, "every returned move has positive distance");

            int stepX = Integer.signum(dx);
            int stepY = Integer.signum(dy);
            int x = source.getX() + stepX;
            int y = source.getY() + stepY;
            int between = 0;
            while (x != move.getDestination().getX() || y != move.getDestination().getY()) {
                if (game.getPiece(x, y) != null) {
                    between++;
                }
                x += stepX;
                y += stepY;
            }

            Piece destinationPiece = game.getPiece(move.getDestination());
            if (destinationPiece == null) {
                assertEquals(0, between, "empty destination requires a clear path");
            } else {
                assertEquals(1, between, "occupied destination requires exactly one screen");
                assertTrue(!destinationPiece.getPlayer().equal(archer.getPlayer()),
                        "no returned destination holds a friendly piece");
            }
        }
    }

    @Test
    void test03_archer_available_moves_01_invalid_source() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        Archer archer = TestSupport.archer(p1);
        TestSupport.put(game, 2, 2, archer);

        EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(0, 0));

        assertTrue(moves.isEmpty(), "returned list is empty");
    }

    @Test
    void test03_archer_available_moves_02_legal_moves_exist() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        Archer archer = TestSupport.archer(p1);
        TestSupport.put(game, 0, 0, archer);

        Place source = TestSupport.place(0, 0);
        EList<Move> moves = archer.getAvailableMoves(game, source);

        assertTrue(!moves.isEmpty(), "returned list is non-empty");
        assertArcherMovesValid(game, archer, source, moves);
    }

    @Test
    void test03_archer_available_moves_03_enclosed() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        Archer archer = TestSupport.archer(p1);
        TestSupport.put(game, 0, 0, archer);
        TestSupport.put(game, 1, 0, TestSupport.archer(p2));
        TestSupport.put(game, 0, 1, TestSupport.archer(p2));

        EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(0, 0));

        assertTrue(moves.isEmpty(), "returned list is empty");
    }
}
