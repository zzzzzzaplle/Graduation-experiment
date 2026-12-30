package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

public class WinnerEvaluationTest
{
  @Test
  public void test_15_winner_evaluation_01()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 3);
    Piece knight = TestSupport.knight(p1);
    TestSupport.put(game, 0, 1, knight);
    TestSupport.put(game, 4, 4, TestSupport.archer(p2));
    game.setNumMoves(0);
    Move move = TestSupport.move(2, 2, 0, 1);
    assertNull(game.getWinner(p1, knight, move));
  }

  @Test
  public void test_15_winner_evaluation_02()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 2);
    Piece knight = TestSupport.knight(p1);
    TestSupport.put(game, 0, 1, knight);
    TestSupport.put(game, 4, 4, TestSupport.archer(p2));
    game.setNumMoves(2);
    Move move = TestSupport.move(2, 2, 0, 1);
    assertSame(p1, game.getWinner(p1, knight, move));
  }

  @Test
  public void test_15_winner_evaluation_03()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 2);
    Piece knight = TestSupport.knight(p1);
    TestSupport.put(game, 2, 1, knight);
    TestSupport.put(game, 4, 4, TestSupport.archer(p2));
    game.setNumMoves(2);
    Move move = TestSupport.move(0, 0, 2, 1);
    assertNull(game.getWinner(p1, knight, move));
  }

  @Test
  public void test_15_winner_evaluation_04()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 2);
    Piece knight = TestSupport.knight(p1);
    TestSupport.put(game, 2, 1, knight);
    game.setNumMoves(2);
    Move move = TestSupport.move(0, 0, 2, 1);
    assertSame(p1, game.getWinner(p1, knight, move));
  }
}
