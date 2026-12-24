package edu.pa20;

import static edu.pa20.TestSupportTest.hasMove;
import static edu.pa20.TestSupportTest.move;
import static edu.pa20.TestSupportTest.moves;
import static edu.pa20.TestSupportTest.newGame;
import static edu.pa20.TestSupportTest.randomPlayer;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class RandomPlayerTest
{
  @Test
  void returnsTheOnlyAvailableMove()
  {
    RandomPlayer p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 0, p1, p2);
    EList<Move> available = moves(move(0, 0, 2, 1));

    Move chosen = p1.nextMove(game, available);

    assertNotNull(chosen);
    assertTrue(TestSupportTest.sameMove(chosen, 0, 0, 2, 1));
  }

  @Test
  void alwaysReturnsOneOfAvailableMoves()
  {
    RandomPlayer p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 0, p1, p2);
    EList<Move> available = moves(
        move(0, 0, 2, 1),
        move(0, 0, 1, 2),
        move(4, 4, 4, 0));
    for (int i = 0; i < 100; i++)
    {
      Move chosen = p1.nextMove(game, available);
      assertNotNull(chosen);
      assertTrue(hasMove(available, chosen.getSource().getX(), chosen.getSource().getY(),
          chosen.getDestination().getX(), chosen.getDestination().getY()));
    }
  }
}
