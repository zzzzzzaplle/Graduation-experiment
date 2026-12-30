package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class RandomPlayerTest
{
  @Test
  void nextMoveAlwaysReturnsAnAvailableMove()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    RandomPlayer player = Pa20Factory.eINSTANCE.createRandomPlayer();
    player.setName("random");
    player.setColor(Color.GREEN);
    JesonMor game = TestSupport.game(cfg, TestSupport.emptyBoard(5), p1);

    EList<Move> moves = new BasicEList<>();
    moves.add(TestSupport.move(0, 0, 1, 2));
    moves.add(TestSupport.move(0, 0, 2, 1));
    moves.add(TestSupport.move(2, 2, 2, 3));

    for (int i = 0; i < 50; i++)
    {
      Move chosen = player.nextMove(game, moves);
      assertNotNull(chosen);
      boolean matches = TestSupport.sameMove(chosen, 0, 0, 1, 2)
          || TestSupport.sameMove(chosen, 0, 0, 2, 1)
          || TestSupport.sameMove(chosen, 2, 2, 2, 3);
      assertTrue(matches, "returned move must be one of the available moves");
    }
  }

  @Test
  void nextMoveWithSingleAvailableMoveReturnsThatMove()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    RandomPlayer player = Pa20Factory.eINSTANCE.createRandomPlayer();
    JesonMor game = TestSupport.game(cfg, TestSupport.emptyBoard(5), p1);

    EList<Move> moves = new BasicEList<>();
    moves.add(TestSupport.move(3, 1, 3, 4));

    Move chosen = player.nextMove(game, moves);

    assertNotNull(chosen);
    assertTrue(TestSupport.sameMove(chosen, 3, 1, 3, 4));
  }
}
