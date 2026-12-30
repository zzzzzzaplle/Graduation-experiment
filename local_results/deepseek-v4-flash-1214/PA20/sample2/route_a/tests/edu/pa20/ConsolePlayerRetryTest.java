package edu.pa20;

import static edu.pa20.TestModelSupportTest.assertBoardUnchanged;
import static edu.pa20.TestModelSupportTest.containsMove;
import static edu.pa20.TestModelSupportTest.game;
import static edu.pa20.TestModelSupportTest.move;
import static edu.pa20.TestModelSupportTest.moves;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class ConsolePlayerRetryTest {

  private static int countOccurrences(String text, String token) {
    int count = 0;
    int index = 0;
    while ((index = text.indexOf(token, index)) >= 0) {
      count++;
      index += token.length();
    }
    return count;
  }

  @Test
  void test_18_console_player_retry_01() {
    ConsolePlayer p1 = TestModelSupportTest.consolePlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 0, 0, p1, p1, p2);
    EList<Move> available = moves(move(0, 0, 1, 2), move(2, 2, 4, 3));
    InputStream originalIn = System.in;
    PrintStream originalOut = System.out;
    PrintStream originalErr = System.err;
    ByteArrayOutputStream captured = new ByteArrayOutputStream();
    PrintStream captureStream = new PrintStream(captured);
    Move returned;
    try {
      System.setIn(new ByteArrayInputStream("a1->b3\n".getBytes(StandardCharsets.UTF_8)));
      System.setOut(captureStream);
      System.setErr(captureStream);
      Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
      returned = p1.nextMove(game, available);
      assertBoardUnchanged(before, game.getBoard());
    } finally {
      System.setIn(originalIn);
      System.setOut(originalOut);
      System.setErr(originalErr);
    }
    assertTrue(returned.equal(move(0, 0, 1, 2)));
    assertTrue(containsMove(available, returned));
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_18_console_player_retry_02() {
    ConsolePlayer p1 = TestModelSupportTest.consolePlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 0, 0, p1, p1, p2);
    EList<Move> available = moves(move(0, 0, 1, 2), move(2, 2, 4, 3));
    String script = "not-a-move\na1->a9\na1->a2\nc3->e4\n";
    InputStream originalIn = System.in;
    PrintStream originalOut = System.out;
    PrintStream originalErr = System.err;
    ByteArrayOutputStream captured = new ByteArrayOutputStream();
    PrintStream captureStream = new PrintStream(captured);
    Move returned;
    String output;
    try {
      System.setIn(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)));
      System.setOut(captureStream);
      System.setErr(captureStream);
      Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
      returned = p1.nextMove(game, available);
      assertBoardUnchanged(before, game.getBoard());
    } finally {
      System.setOut(originalOut);
      System.setErr(originalErr);
      System.setIn(originalIn);
      output = captured.toString();
    }
    assertTrue(returned.equal(move(2, 2, 4, 3)));
    assertTrue(containsMove(available, returned));
    String lower = output.toLowerCase(Locale.ROOT);
    int errorMentions = countOccurrences(lower, "invalid") + countOccurrences(lower, "error")
        + countOccurrences(lower, "illegal") + countOccurrences(lower, "not available")
        + countOccurrences(lower, "out of");
    assertTrue(errorMentions >= 3);
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

}
