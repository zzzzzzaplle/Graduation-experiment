package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class GetAvailableMovesPlayerTest {

    @Test
    void test15_get_available_moves_player_01_has_legal_moves() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        Knight knight = TestSupport.knight(p1);
        TestSupport.put(game, 1, 1, knight);
        TestSupport.put(game, 4, 4, TestSupport.archer(p2));

        EList<Move> actual = game.getAvailableMoves(p1);
        EList<Move> expected = knight.getAvailableMoves(game, TestSupport.place(1, 1));

        assertFalse(actual.isEmpty(), "returned list is non-empty");
        assertEquals(expected.size(), actual.size(),
                "returned list contains the union of legal moves of all pieces owned by player");
        for (Move move : expected) {
            assertTrue(TestSupport.containsMove(actual, move),
                    "returned list contains the union of legal moves of all pieces owned by player");
        }
        for (Move move : actual) {
            Piece origin = game.getPiece(move.getSource());
            assertTrue(origin != null && origin.getPlayer().equal(p1),
                    "every returned move originates from a square occupied by a piece owned by player");
            assertFalse(move.getSource().getX() == 4 && move.getSource().getY() == 4,
                    "no move belonging solely to the opponent is included");
        }
    }

    @Test
    void test15_get_available_moves_player_02_no_owned_pieces() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        TestSupport.put(game, 4, 4, TestSupport.archer(p2));

        EList<Move> actual = game.getAvailableMoves(p1);

        assertTrue(actual.isEmpty(), "returned list is empty");
    }
}
