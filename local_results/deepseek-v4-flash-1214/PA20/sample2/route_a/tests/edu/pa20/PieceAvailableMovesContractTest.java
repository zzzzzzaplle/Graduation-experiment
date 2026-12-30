package edu.pa20;

import static edu.pa20.TestModelSupportTest.assertBoardUnchanged;
import static edu.pa20.TestModelSupportTest.game;
import static edu.pa20.TestModelSupportTest.place;
import static edu.pa20.TestModelSupportTest.put;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class PieceAvailableMovesContractTest {

  @Test
  void test_11_piece_available_moves_contract_01() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 0, 0, p1, p1, p2);
    Knight knight = TestModelSupportTest.knight(p1);
    put(game, knight, 2, 2);
    Piece piece = knight;
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    EList<Move> available = piece.getAvailableMoves(game, place(2, 2));
    assertTrue(!available.isEmpty());
    for (Move candidate : available) {
      assertEquals(2, candidate.getSource().getX());
      assertEquals(2, candidate.getSource().getY());
      int dx = Math.abs(candidate.getDestination().getX() - 2);
      int dy = Math.abs(candidate.getDestination().getY() - 2);
      assertTrue((dx == 2 && dy == 1) || (dx == 1 && dy == 2));
    }
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_11_piece_available_moves_contract_02() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 0, 0, p1, p1, p2);
    Knight knight = TestModelSupportTest.knight(p1);
    put(game, knight, 2, 2);
    Piece piece = knight;
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    assertTrue(piece.getAvailableMoves(game, place(0, 0)).isEmpty());
    assertTrue(piece.getAvailableMoves(game, place(9, 9)).isEmpty());
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

}
