package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class KnightAvailableMovesTest
{
  @Test
  public void test_10_knight_available_moves_01()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, 0, 0, knight);
    TestSupport.put(game, 1, 0, TestSupport.archer(p1));
    TestSupport.put(game, 0, 1, TestSupport.archer(p1));
    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(0, 0));
    assertTrue(moves.isEmpty());
  }

  @Test
  public void test_10_knight_available_moves_02()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, 2, 2, knight);
    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));
    assertTrue(!moves.isEmpty());
    for (Move m : moves)
    {
      assertTrue(m.getSource().getX() == 2 && m.getSource().getY() == 2);
      int dx = m.getDestination().getX() - 2;
      int dy = m.getDestination().getY() - 2;
      int adx = Math.abs(dx);
      int ady = Math.abs(dy);
      assertTrue((adx == 2 && ady == 1) || (adx == 1 && ady == 2));
      int destX = m.getDestination().getX();
      int destY = m.getDestination().getY();
      assertTrue(destX >= 0 && destX < 5 && destY >= 0 && destY < 5);
      Piece dest = game.getPiece(destX, destY);
      assertTrue(dest == null || dest.getPlayer() != p1);
      int legX = 2;
      int legY = 2;
      if (adx == 2)
      {
        legX = 2 + (dx > 0 ? 1 : -1);
      }
      else
      {
        legY = 2 + (dy > 0 ? 1 : -1);
      }
      assertNull(game.getPiece(legX, legY));
      if (game.getNumMoves() < game.getConfiguration().getNumMovesProtection())
      {
        assertNull(dest);
      }
    }
  }
}
