package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

public class StartDeadlockTest
{
  private JesonMor setupGame(int p1Score, int p2Score)
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, p1Score);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, p2Score);
    JesonMor game = TestSupport.newGame(5, p1, p2, 1);
    TestSupport.put(game, 4, 4, TestSupport.knight(p2));
    game.setCurrentPlayer(p1);
    game.setNumMoves(0);
    return game;
  }

  @Test
  public void test_18_start_deadlock_01()
  {
    JesonMor game = setupGame(5, 2);
    Player p1 = game.getPlayer().get(0);
    Player winner = game.start();
    assertSame(p1, winner);
    assertEquals(0, game.getNumMoves());
  }

  @Test
  public void test_18_start_deadlock_02()
  {
    JesonMor game = setupGame(2, 5);
    Player p2 = game.getPlayer().get(1);
    Player winner = game.start();
    assertSame(p2, winner);
    assertEquals(0, game.getNumMoves());
  }

  @Test
  public void test_18_start_deadlock_03()
  {
    JesonMor game = setupGame(3, 3);
    Player p1 = game.getPlayer().get(0);
    Player winner = game.start();
    assertSame(p1, winner);
    assertEquals(0, game.getNumMoves());
  }
}
