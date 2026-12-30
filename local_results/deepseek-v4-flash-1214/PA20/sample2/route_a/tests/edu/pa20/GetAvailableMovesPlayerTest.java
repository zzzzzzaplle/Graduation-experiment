package edu.pa20;

import static edu.pa20.TestModelSupportTest.assertBoardUnchanged;
import static edu.pa20.TestModelSupportTest.containsMove;
import static edu.pa20.TestModelSupportTest.game;
import static edu.pa20.TestModelSupportTest.put;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class GetAvailableMovesPlayerTest {

  @Test
  void test_16_get_available_moves_player_01() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(3, 0, 0, p1, p1, p2);
    put(game, TestModelSupportTest.knight(p1), 0, 0);
    put(game, TestModelSupportTest.archer(p2), 1, 0);
    put(game, TestModelSupportTest.archer(p2), 0, 1);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 3);
    EList<Move> available = game.getAvailableMoves(p1);
    assertTrue(available.isEmpty());
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_16_get_available_moves_player_02() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 0, 0, p1, p1, p2);
    Knight knight = TestModelSupportTest.knight(p1);
    Archer archer = TestModelSupportTest.archer(p1);
    put(game, knight, 1, 1);
    put(game, archer, 4, 4);
    put(game, TestModelSupportTest.knight(p2), 0, 4);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    EList<Move> available = game.getAvailableMoves(p1);
    assertTrue(!available.isEmpty());
    boolean fromKnight = false;
    boolean fromArcher = false;
    for (Move candidate : available) {
      Piece sourcePiece = game.getPiece(candidate.getSource().getX(), candidate.getSource().getY());
      assertNotNull(sourcePiece);
      assertSame(p1, sourcePiece.getPlayer());
      EList<Move> pieceMoves = sourcePiece.getAvailableMoves(game, candidate.getSource());
      assertTrue(containsMove(pieceMoves, candidate));
      if (candidate.getSource().getX() == 1 && candidate.getSource().getY() == 1) {
        fromKnight = true;
      }
      if (candidate.getSource().getX() == 4 && candidate.getSource().getY() == 4) {
        fromArcher = true;
      }
    }
    assertTrue(fromKnight);
    assertTrue(fromArcher);
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_16_get_available_moves_player_03() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 0, 0, p1, p1, p2);
    put(game, TestModelSupportTest.knight(p2), 1, 1);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    EList<Move> available = game.getAvailableMoves(p1);
    assertTrue(available.isEmpty());
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

}
