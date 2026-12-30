package edu.pa20;

import static edu.pa20.TestModelSupportTest.assertBoardUnchanged;
import static edu.pa20.TestModelSupportTest.game;
import static edu.pa20.TestModelSupportTest.move;
import static edu.pa20.TestModelSupportTest.put;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

public class UpdateScoreTest {

  @Test
  void test_13_update_score_01() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    p1.setScore(5);
    JesonMor game = game(5, 0, 2, p1, p1, p2);
    Knight knight = TestModelSupportTest.knight(p1);
    put(game, knight, 1, 1);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    Move move = move(1, 1, 4, 3);
    game.updateScore(p1, knight, move);
    assertEquals(10, p1.getScore());
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(2, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_13_update_score_02() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    p1.setScore(5);
    JesonMor game = game(5, 0, 2, p1, p1, p2);
    Knight knight = TestModelSupportTest.knight(p1);
    put(game, knight, 2, 2);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    Move move = move(2, 2, 2, 2);
    game.updateScore(p1, knight, move);
    assertEquals(5, p1.getScore());
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(2, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

}
