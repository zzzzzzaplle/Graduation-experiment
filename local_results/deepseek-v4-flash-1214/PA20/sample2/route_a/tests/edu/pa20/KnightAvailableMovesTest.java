package edu.pa20;

import static edu.pa20.TestModelSupportTest.assertBoardUnchanged;
import static edu.pa20.TestModelSupportTest.containsMove;
import static edu.pa20.TestModelSupportTest.game;
import static edu.pa20.TestModelSupportTest.move;
import static edu.pa20.TestModelSupportTest.place;
import static edu.pa20.TestModelSupportTest.put;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class KnightAvailableMovesTest {

  @Test
  void test_03_knight_available_moves_01() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 0, 0, p1, p1, p2);
    Knight knight = TestModelSupportTest.knight(p1);
    Archer friendly = TestModelSupportTest.archer(p1);
    put(game, knight, 2, 2);
    put(game, friendly, 4, 3);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    Place source = place(2, 2);
    EList<Move> available = knight.getAvailableMoves(game, source);
    assertEquals(7, available.size());
    for (Move candidate : available) {
      assertEquals(2, candidate.getSource().getX());
      assertEquals(2, candidate.getSource().getY());
      int dx = Math.abs(candidate.getDestination().getX() - 2);
      int dy = Math.abs(candidate.getDestination().getY() - 2);
      assertTrue((dx == 2 && dy == 1) || (dx == 1 && dy == 2));
      assertTrue(candidate.getDestination().getX() >= 0 && candidate.getDestination().getX() < 5);
      assertTrue(candidate.getDestination().getY() >= 0 && candidate.getDestination().getY() < 5);
      int legX = dx == 2 ? candidate.getSource().getX() + (candidate.getDestination().getX() - 2) / 2
          : candidate.getSource().getX();
      int legY = dy == 2 ? candidate.getSource().getY() + (candidate.getDestination().getY() - 2) / 2
          : candidate.getSource().getY();
      assertEquals(null, game.getPiece(legX, legY));
      assertSame(friendly, friendly);
      assertFalse(candidate.getDestination().getX() == 4 && candidate.getDestination().getY() == 3);
      assertTrue(game.getPiece(candidate.getDestination().getX(),
          candidate.getDestination().getY()) == null);
    }
    assertFalse(containsMove(available, move(2, 2, 4, 3)));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_03_knight_available_moves_02() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 0, 0, p1, p1, p2);
    Knight knight = TestModelSupportTest.knight(p1);
    put(game, knight, 2, 2);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    EList<Move> emptySourceResult = knight.getAvailableMoves(game, place(0, 0));
    assertTrue(emptySourceResult.isEmpty());
    EList<Move> outsideResult = knight.getAvailableMoves(game, place(9, 9));
    assertTrue(outsideResult.isEmpty());
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

}
