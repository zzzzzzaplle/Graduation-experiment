package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class RandomPlayerTest
{
  @Test
  void nextMoveReturnsOnlyAvailableMoveForSingletonList()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    RandomPlayer player = Pa20Factory.eINSTANCE.createRandomPlayer();
    Move only = TestSupport.move(0, 0, 1, 2);
    EList<Move> available = TestSupport.moveList(only);

    Move chosen = player.nextMove(game, available);

    assertNotNull(chosen);
    assertTrue(only.equal(chosen));
    assertEquals(1, available.size());
  }

  @Test
  void nextMoveAlwaysReturnsElementOfAvailableMovesAndLeavesListUnchanged()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    RandomPlayer player = Pa20Factory.eINSTANCE.createRandomPlayer();
    Move m1 = TestSupport.move(0, 0, 1, 2);
    Move m2 = TestSupport.move(0, 0, 2, 1);
    Move m3 = TestSupport.move(0, 0, 2, 3);
    EList<Move> available = TestSupport.moveList(m1, m2, m3);

    for (int i = 0; i < 50; i++)
    {
      Move chosen = player.nextMove(game, available);
      assertNotNull(chosen);
      assertTrue(TestSupport.containsMove(available, chosen));
    }
    assertEquals(3, available.size());
  }
}
