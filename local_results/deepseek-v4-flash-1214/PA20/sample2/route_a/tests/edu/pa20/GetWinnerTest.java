package edu.pa20;

import static edu.pa20.TestModelSupportTest.assertBoardUnchanged;
import static edu.pa20.TestModelSupportTest.game;
import static edu.pa20.TestModelSupportTest.move;
import static edu.pa20.TestModelSupportTest.put;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

public class GetWinnerTest {

  @Test
  void test_15_get_winner_01() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 2, 2, p1, p1, p2);
    Knight knight = TestModelSupportTest.knight(p1);
    put(game, knight, 3, 2);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    Player winner = game.getWinner(p1, knight, move(1, 1, 3, 2));
    assertSame(p1, winner);
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(2, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_15_get_winner_02() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 2, 2, p1, p1, p2);
    Knight knight = TestModelSupportTest.knight(p1);
    Knight opponent = TestModelSupportTest.knight(p2);
    put(game, knight, 3, 2);
    put(game, opponent, 4, 4);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    Player winner = game.getWinner(p1, knight, move(1, 1, 3, 2));
    assertNull(winner);
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(2, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_15_get_winner_03() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 2, 1, p1, p1, p2);
    Knight knight = TestModelSupportTest.knight(p1);
    put(game, knight, 4, 3);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    Player winner = game.getWinner(p1, knight, move(2, 2, 4, 3));
    assertNull(winner);
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(1, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_15_get_winner_04() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 2, 2, p1, p1, p2);
    Knight knight = TestModelSupportTest.knight(p1);
    Knight opponent = TestModelSupportTest.knight(p2);
    put(game, knight, 4, 3);
    put(game, opponent, 0, 0);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    Player winner = game.getWinner(p1, knight, move(2, 2, 4, 3));
    assertSame(p1, winner);
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(2, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

}
