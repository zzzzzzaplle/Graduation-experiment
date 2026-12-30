package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class ArcherAvailableMovesTest
{
  @Test
  public void test_11_archer_available_moves_01()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, 0, 0, archer);
    TestSupport.put(game, 1, 0, TestSupport.archer(p1));
    TestSupport.put(game, 0, 1, TestSupport.archer(p1));
    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(0, 0));
    assertTrue(moves.isEmpty());
  }

  @Test
  public void test_11_archer_available_moves_02()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(7, p1, p2, 1);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, 3, 3, archer);
    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(3, 3));
    assertTrue(!moves.isEmpty());
    for (Move m : moves)
    {
      assertTrue(m.getSource().getX() == 3 && m.getSource().getY() == 3);
      int dx = m.getDestination().getX();
      int dy = m.getDestination().getY();
      assertTrue(dx >= 0 && dx < 7 && dy >= 0 && dy < 7);
      assertTrue(dx == 3 || dy == 3);
      Piece dest = game.getPiece(dx, dy);
      assertTrue(dest == null || dest.getPlayer() != p1);
      int stepX = Integer.compare(dx, 3);
      int stepY = Integer.compare(dy, 3);
      int cx = 3 + stepX;
      int cy = 3 + stepY;
      int screens = 0;
      while (cx != dx || cy != dy)
      {
        if (game.getPiece(cx, cy) != null)
        {
          screens++;
        }
        cx += stepX;
        cy += stepY;
      }
      if (dest == null)
      {
        assertTrue(screens == 0);
      }
      else
      {
        assertTrue(screens == 1);
      }
      if (game.getNumMoves() < game.getConfiguration().getNumMovesProtection())
      {
        assertNull(dest);
      }
    }
  }
}
