package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class MovePieceTest {

    @Test
    void test12_move_piece_01_destination_empty() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        Knight knight = TestSupport.knight(p1);
        TestSupport.put(game, 1, 1, knight);
        Piece[][] snapshot = TestSupport.copyBoard(game.getBoard(), 5);

        game.movePiece(TestSupport.move(1, 1, 2, 2));

        assertNull(game.getPiece(1, 1), "source square is empty after the move");
        assertSame(knight, game.getPiece(2, 2), "destination square contains the moved piece");
        assertEquals(1, game.getNumMoves(), "numMoves increased by exactly one");
        for (int x = 0; x < 5; x++) {
            for (int y = 0; y < 5; y++) {
                if ((x == 1 && y == 1) || (x == 2 && y == 2)) {
                    continue;
                }
                assertSame(snapshot[x][y], game.getPiece(x, y), "all other board squares are unchanged");
            }
        }
    }

    @Test
    void test12_move_piece_02_capture_on_destination() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        Knight knight = TestSupport.knight(p1);
        Archer captured = TestSupport.archer(p2);
        TestSupport.put(game, 1, 1, knight);
        TestSupport.put(game, 2, 2, captured);

        game.movePiece(TestSupport.move(1, 1, 2, 2));

        assertNull(game.getPiece(1, 1), "source square is empty after the move");
        assertSame(knight, game.getPiece(2, 2), "destination square contains the moved piece");
        for (int x = 0; x < 5; x++) {
            for (int y = 0; y < 5; y++) {
                assertSame(true, game.getPiece(x, y) != captured,
                        "the captured opponent piece is no longer on the board");
            }
        }
        assertEquals(1, game.getNumMoves(), "numMoves increased by exactly one");
    }
}
