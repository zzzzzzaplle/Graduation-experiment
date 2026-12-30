package edu.pa20;

import static edu.pa20.TestModelSupportTest.assertBoardUnchanged;
import static edu.pa20.TestModelSupportTest.game;
import static edu.pa20.TestModelSupportTest.move;
import static edu.pa20.TestModelSupportTest.putInitial;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayDeque;
import java.util.Deque;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class StartTest {

  private static class ScriptedPlayer extends Player {
    private final Deque<Move> scriptedMoves = new ArrayDeque<Move>();
    private int calls = 0;

    ScriptedPlayer(String name, Color color, Move... moves) {
      setName(name);
      setColor(color);
      for (Move move : moves) {
        scriptedMoves.add(move);
      }
    }

    @Override
    public Move nextMove(Game game, EList<Move> availableMoves) {
      calls++;
      if (scriptedMoves.isEmpty()) {
        throw new AssertionError("Unexpected nextMove call");
      }
      return scriptedMoves.poll();
    }

    int getCalls() {
      return calls;
    }
  }

  @Test
  void test_17_start_01() {
    ScriptedPlayer p1 = new ScriptedPlayer("P1", Color.BLACK, move(2, 2, 4, 3));
    ScriptedPlayer p2 = new ScriptedPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 0, 0, p1, p1, p2);
    Knight centralKnight = TestModelSupportTest.knight(p1);
    Knight opponentPiece = TestModelSupportTest.knight(p2);
    putInitial(game, centralKnight, 2, 2);
    putInitial(game, opponentPiece, 0, 0);
    Player winner = game.start();
    assertSame(p1, winner);
    assertEquals(1, game.getNumMoves());
    assertEquals(1, p1.getCalls());
    assertEquals(0, p2.getCalls());
    assertSame(centralKnight, game.getPiece(4, 3));
    assertNull(game.getPiece(2, 2));
    assertEquals(3, p1.getScore());
    assertSame(opponentPiece, game.getPiece(0, 0));
  }

  @Test
  void test_17_start_02() {
    ScriptedPlayer p1 = new ScriptedPlayer("P1", Color.BLACK,
        move(0, 0, 2, 1), move(2, 2, 4, 3));
    ScriptedPlayer p2 = new ScriptedPlayer("P2", Color.WHITE, move(4, 4, 2, 3));
    JesonMor game = game(5, 2, 0, p1, p1, p2);
    Knight p1Knight1 = TestModelSupportTest.knight(p1);
    Knight p1Knight2 = TestModelSupportTest.knight(p1);
    Knight p2Knight = TestModelSupportTest.knight(p2);
    putInitial(game, p1Knight1, 0, 0);
    putInitial(game, p1Knight2, 2, 2);
    putInitial(game, p2Knight, 4, 4);
    Player winner = game.start();
    assertSame(p1, winner);
    assertEquals(3, game.getNumMoves());
    assertEquals(2, p1.getCalls());
    assertEquals(1, p2.getCalls());
    assertEquals(6, p1.getScore());
    assertEquals(3, p2.getScore());
    assertSame(p1Knight1, game.getPiece(2, 1));
    assertSame(p1Knight2, game.getPiece(4, 3));
    assertSame(p2Knight, game.getPiece(2, 3));
    assertNull(game.getPiece(0, 0));
    assertNull(game.getPiece(2, 2));
    assertNull(game.getPiece(4, 4));
  }

  @Test
  void test_17_start_03() {
    ScriptedPlayer p1 = new ScriptedPlayer("P1", Color.BLACK);
    ScriptedPlayer p2 = new ScriptedPlayer("P2", Color.WHITE);
    JesonMor game = game(3, 2, 0, p1, p1, p2);
    putInitial(game, TestModelSupportTest.knight(p1), 0, 0);
    putInitial(game, TestModelSupportTest.archer(p2), 1, 0);
    putInitial(game, TestModelSupportTest.archer(p2), 0, 1);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 3);
    Player winner = game.start();
    assertSame(p1, winner);
    assertSame(p1, game.getCurrentPlayer());
    assertEquals(0, game.getNumMoves());
    assertEquals(0, p1.getCalls());
    assertEquals(0, p2.getCalls());
    assertEquals(0, p1.getScore());
    assertEquals(0, p2.getScore());
    assertBoardUnchanged(before, game.getBoard());
  }

  @Test
  void test_17_start_04() {
    ScriptedPlayer p1 = new ScriptedPlayer("P1", Color.BLACK);
    ScriptedPlayer p2 = new ScriptedPlayer("P2", Color.WHITE);
    p1.setScore(0);
    p2.setScore(10);
    JesonMor game = game(3, 2, 0, p1, p1, p2);
    putInitial(game, TestModelSupportTest.knight(p1), 0, 0);
    putInitial(game, TestModelSupportTest.archer(p2), 1, 0);
    putInitial(game, TestModelSupportTest.archer(p2), 0, 1);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 3);
    Player winner = game.start();
    assertSame(p2, winner);
    assertEquals(0, game.getNumMoves());
    assertEquals(0, p1.getCalls());
    assertEquals(0, p2.getCalls());
    assertEquals(0, p1.getScore());
    assertEquals(10, p2.getScore());
    assertBoardUnchanged(before, game.getBoard());
  }

}
