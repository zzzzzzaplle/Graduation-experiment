package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.BasicEList;
import org.junit.jupiter.api.Test;

public class RandomPlayerNextMoveTest
{
  @Test
  public void test_16_random_player_next_move_01()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    RandomPlayer player = TestSupport.randomPlayer("R", Color.RED, 0);
    BasicEList<Move> available = TestSupport.moveList(
        TestSupport.move(0, 0, 1, 0),
        TestSupport.move(0, 0, 2, 0),
        TestSupport.move(3, 3, 3, 4));
    Move chosen = player.nextMove(game, available);
    assertNotNull(chosen);
    assertTrue(TestSupport.containsMove(available, chosen));
  }

  @Test
  public void test_16_random_player_next_move_02()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    RandomPlayer player = TestSupport.randomPlayer("R", Color.RED, 0);
    Move only = TestSupport.move(0, 0, 1, 0);
    BasicEList<Move> available = TestSupport.moveList(only);
    Move chosen = player.nextMove(game, available);
    assertNotNull(chosen);
    assertTrue(only.equal(chosen));
  }
}
