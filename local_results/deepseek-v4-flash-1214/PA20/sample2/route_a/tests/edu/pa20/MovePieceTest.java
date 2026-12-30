package edu.pa20;

import static edu.pa20.TestModelSupportTest.game;
import static edu.pa20.TestModelSupportTest.move;
import static edu.pa20.TestModelSupportTest.put;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.Test;

public class MovePieceTest {

  @Test
  void test_14_move_piece_01() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 0, 0, p1, p1, p2);
    Knight knight = TestModelSupportTest.knight(p1);
    Knight opponentPiece = TestModelSupportTest.knight(p2);
    put(game, knight, 1, 1);
    put(game, opponentPiece, 4, 4);
    Move move = move(1, 1, 3, 2);
    PrintStream originalOut = System.out;
    ByteArrayOutputStream captured = new ByteArrayOutputStream();
    String output;
    try {
      System.setOut(new PrintStream(captured));
      game.movePiece(move);
    } finally {
      System.setOut(originalOut);
      output = captured.toString();
    }
    assertSame(knight, game.getPiece(3, 2));
    assertNull(game.getPiece(1, 1));
    assertEquals(1, game.getNumMoves());
    assertEquals(3, p1.getScore());
    assertSame(p1, game.getCurrentPlayer());
    assertTrue(output.contains("Total Moves: 1"));
    assertTrue(output.contains("K"));
  }

  @Test
  void test_14_move_piece_02() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 0, 0, p1, p1, p2);
    Archer archer = TestModelSupportTest.archer(p1);
    Knight screen = TestModelSupportTest.knight(p1);
    Archer captured = TestModelSupportTest.archer(p2);
    put(game, archer, 1, 1);
    put(game, screen, 2, 1);
    put(game, captured, 3, 1);
    Move move = move(1, 1, 3, 1);
    PrintStream originalOut = System.out;
    ByteArrayOutputStream capturedOutput = new ByteArrayOutputStream();
    try {
      System.setOut(new PrintStream(capturedOutput));
      game.movePiece(move);
    } finally {
      System.setOut(originalOut);
    }
    assertSame(archer, game.getPiece(3, 1));
    assertNotSame(captured, game.getPiece(3, 1));
    assertSame(screen, game.getPiece(2, 1));
    assertNull(game.getPiece(1, 1));
    assertEquals(1, game.getNumMoves());
    assertEquals(2, p1.getScore());
    assertSame(p1, game.getCurrentPlayer());
    for (int x = 0; x < 5; x++) {
      for (int y = 0; y < 5; y++) {
        assertNotSame(captured, game.getPiece(x, y));
      }
    }
  }

}
