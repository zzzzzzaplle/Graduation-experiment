package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class UpdateScoreTest
{
  @Test
  public void test_13_update_score_01()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(7, p1, p2, 0);
    Piece piece = TestSupport.archer(p1);
    game.updateScore(p1, piece, TestSupport.move(0, 0, 4, 0));
    assertEquals(4, p1.getScore());
    assertEquals(0, p2.getScore());
  }

  @Test
  public void test_13_update_score_02()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    Piece piece = TestSupport.knight(p1);
    game.updateScore(p1, piece, TestSupport.move(0, 0, 2, 1));
    assertEquals(3, p1.getScore());
    assertEquals(0, p2.getScore());
  }
}
