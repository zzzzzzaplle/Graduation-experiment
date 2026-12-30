package edu.pa20;

import static edu.pa20.TestModelSupportTest.assertBoardUnchanged;
import static edu.pa20.TestModelSupportTest.containsMove;
import static edu.pa20.TestModelSupportTest.game;
import static edu.pa20.TestModelSupportTest.move;
import static edu.pa20.TestModelSupportTest.place;
import static edu.pa20.TestModelSupportTest.put;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class ArcherAvailableMovesTest {

  private JesonMor setupGame(int protection, int numMoves) {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, protection, numMoves, p1, p1, p2);
    Archer archer = TestModelSupportTest.archer(p1);
    Archer screen = TestModelSupportTest.archer(p2);
    Archer enemy = TestModelSupportTest.archer(p2);
    put(game, archer, 1, 1);
    put(game, screen, 3, 1);
    put(game, enemy, 4, 1);
    return game;
  }

  private Archer archerOf(JesonMor game, RandomPlayer p1) {
    return (Archer) game.getPiece(1, 1);
  }

  @Test
  void test_05_archer_available_moves_01() {
    JesonMor game = setupGame(2, 0);
    RandomPlayer p1 = (RandomPlayer) game.getConfiguration().getPlayers().get(0);
    Archer archer = archerOf(game, p1);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    EList<Move> available = archer.getAvailableMoves(game, place(1, 1));
    assertEquals(6, available.size());
    for (Move candidate : available) {
      assertTrue(game.getPiece(candidate.getDestination().getX(),
          candidate.getDestination().getY()) == null);
      assertEquals(1, candidate.getSource().getX());
      assertEquals(1, candidate.getSource().getY());
    }
    assertTrue(containsMove(available, move(1, 1, 2, 1)));
    assertTrue(containsMove(available, move(1, 1, 0, 1)));
    assertTrue(containsMove(available, move(1, 1, 1, 0)));
    assertTrue(containsMove(available, move(1, 1, 1, 2)));
    assertTrue(containsMove(available, move(1, 1, 1, 3)));
    assertTrue(containsMove(available, move(1, 1, 1, 4)));
    assertFalse(containsMove(available, move(1, 1, 4, 1)));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_05_archer_available_moves_02() {
    JesonMor game = setupGame(0, 0);
    RandomPlayer p1 = (RandomPlayer) game.getConfiguration().getPlayers().get(0);
    Archer archer = archerOf(game, p1);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    EList<Move> available = archer.getAvailableMoves(game, place(1, 1));
    assertEquals(7, available.size());
    Set<String> seen = new HashSet<String>();
    for (Move candidate : available) {
      assertEquals(1, candidate.getSource().getX());
      assertEquals(1, candidate.getSource().getY());
      int dx = candidate.getDestination().getX() - 1;
      int dy = candidate.getDestination().getY() - 1;
      assertTrue(dx == 0 || dy == 0);
      assertTrue(dx != 0 || dy != 0);
      assertTrue(seen.add(candidate.getDestination().getX() + "," + candidate.getDestination().getY()));
      Piece destinationPiece = game.getPiece(candidate.getDestination().getX(),
          candidate.getDestination().getY());
      if (destinationPiece == null) {
        int stepX = Integer.compare(dx, 0);
        int stepY = Integer.compare(dy, 0);
        int x = candidate.getSource().getX() + stepX;
        int y = candidate.getSource().getY() + stepY;
        while (x != candidate.getDestination().getX() || y != candidate.getDestination().getY()) {
          assertTrue(game.getPiece(x, y) == null);
          x += stepX;
          y += stepY;
        }
      } else {
        int screens = 0;
        int stepX = Integer.compare(dx, 0);
        int stepY = Integer.compare(dy, 0);
        int x = candidate.getSource().getX() + stepX;
        int y = candidate.getSource().getY() + stepY;
        while (x != candidate.getDestination().getX() || y != candidate.getDestination().getY()) {
          if (game.getPiece(x, y) != null) {
            screens++;
          }
          x += stepX;
          y += stepY;
        }
        assertEquals(1, screens);
      }
    }
    assertTrue(containsMove(available, move(1, 1, 4, 1)));
    assertFalse(containsMove(available, move(1, 1, 3, 1)));
    assertNotNull(game.getPiece(4, 1));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_05_archer_available_moves_03() {
    JesonMor game = setupGame(0, 0);
    RandomPlayer p1 = (RandomPlayer) game.getConfiguration().getPlayers().get(0);
    Archer archer = archerOf(game, p1);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    EList<Move> emptySourceResult = archer.getAvailableMoves(game, place(0, 0));
    assertTrue(emptySourceResult.isEmpty());
    EList<Move> outsideResult = archer.getAvailableMoves(game, place(7, 7));
    assertTrue(outsideResult.isEmpty());
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

}
