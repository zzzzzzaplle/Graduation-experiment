package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class PlayerAvailableMovesAggregationTest
{
  @Test
  public void test_12_player_available_moves_aggregation_01()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    TestSupport.put(game, 2, 2, TestSupport.knight(p2));
    EList<Move> moves = game.getAvailableMoves(p1);
    assertTrue(moves.isEmpty());
  }

  @Test
  public void test_12_player_available_moves_aggregation_02()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, 2, 2, knight);
    EList<Move> moves = game.getAvailableMoves(p1);
    assertTrue(!moves.isEmpty());
    for (Move m : moves)
    {
      Piece piece = game.getPiece(m.getSource().getX(), m.getSource().getY());
      assertTrue(piece != null);
      assertSame(p1, piece.getPlayer());
    }
    EList<Move> pieceMoves = knight.getAvailableMoves(game, TestSupport.place(2, 2));
    for (Move expected : pieceMoves)
    {
      assertTrue(TestSupport.containsMove(moves, expected));
    }
  }
}
