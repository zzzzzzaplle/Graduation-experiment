package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class StartGameLoopTest
{
  @Test
  public void test_19_start_game_loop_01()
  {
    Player p1 = TestSupport.randomPlayer("R1", Color.RED, 0);
    Player p2 = TestSupport.randomPlayer("R2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 5);
    TestSupport.put(game, 0, 0, TestSupport.knight(p1));
    game.setCurrentPlayer(p1);
    game.setNumMoves(0);
    Player winner = game.start();
    assertTrue(game.getNumMoves() > 0);
    assertTrue(p1.getScore() > p2.getScore());
    assertSame(p1, winner);
  }

  @Test
  public void test_19_start_game_loop_02()
  {
    Player p1 = TestSupport.randomPlayer("R1", Color.RED, 0);
    Player p2 = TestSupport.randomPlayer("R2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    TestSupport.put(game, 2, 2, TestSupport.knight(p1));
    TestSupport.put(game, 4, 4, TestSupport.archer(p2));
    game.setCurrentPlayer(p1);
    game.setNumMoves(0);
    Player winner = game.start();
    assertTrue(winner == p1 || winner == p2);
    assertSame(p1, winner);
    assertEquals(1, game.getNumMoves());
    assertTrue(game.getNumMoves() >= game.getConfiguration().getNumMovesProtection());
    assertEquals(3, p1.getScore() + p2.getScore());
  }
}
