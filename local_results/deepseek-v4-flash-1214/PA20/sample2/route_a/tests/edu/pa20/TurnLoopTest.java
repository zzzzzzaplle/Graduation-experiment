package edu.pa20;

import static edu.pa20.TestModelSupportTest.containsMove;
import static edu.pa20.TestModelSupportTest.game;
import static edu.pa20.TestModelSupportTest.manhattan;
import static edu.pa20.TestModelSupportTest.putInitial;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class TurnLoopTest {

  @Test
  void test_20_turn_loop_01() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 2, 0, p1, p1, p2);
    Knight p1Knight = TestModelSupportTest.knight(p1);
    Knight p2Knight = TestModelSupportTest.knight(p2);
    putInitial(game, p1Knight, 1, 1);
    putInitial(game, p2Knight, 4, 4);
    assertEquals(0, game.getNumMoves());
    assertEquals(0, p1.getScore());
    assertEquals(0, p2.getScore());
    assertSame(p1, game.getCurrentPlayer());
    assertSame(p1Knight, game.getPiece(1, 1));
    assertSame(p2Knight, game.getPiece(4, 4));
  }

  @Test
  void test_20_turn_loop_02() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 2, 0, p1, p1, p2);
    Knight p1Knight = TestModelSupportTest.knight(p1);
    Knight p2Knight = TestModelSupportTest.knight(p2);
    putInitial(game, p1Knight, 1, 1);
    putInitial(game, p2Knight, 4, 4);
    EList<Move> availableMoves = game.getAvailableMoves(p1);
    assertTrue(!availableMoves.isEmpty());
    for (Move candidate : availableMoves) {
      Piece sourcePiece = game.getPiece(candidate.getSource().getX(), candidate.getSource().getY());
      assertNotNull(sourcePiece);
      assertSame(p1, sourcePiece.getPlayer());
    }
    Move selected = p1.nextMove(game, availableMoves);
    assertTrue(containsMove(availableMoves, selected));
    Piece movingPiece = game.getPiece(selected.getSource().getX(), selected.getSource().getY());
    int previousScore = p1.getScore();
    int previousMoves = game.getNumMoves();
    PrintStream originalOut = System.out;
    try {
      System.setOut(new PrintStream(new ByteArrayOutputStream()));
      game.movePiece(selected);
    } finally {
      System.setOut(originalOut);
    }
    assertEquals(previousMoves + 1, game.getNumMoves());
    assertEquals(previousScore + manhattan(selected), p1.getScore());
    Player winner = game.getWinner(p1, movingPiece, selected);
    assertNull(winner);
  }

}
