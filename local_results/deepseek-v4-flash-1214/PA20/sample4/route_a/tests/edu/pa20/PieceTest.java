package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class PieceTest
{
  @Test
  void concretePieceLabels()
  {
    ConsolePlayer p = TestSupport.player("Alice", Color.BLACK);
    Piece knight = TestSupport.knight(p);
    Piece archer = TestSupport.archer(p);

    assertEquals('K', knight.getLabel());
    assertEquals('A', archer.getLabel());
  }

  @Test
  void abstractGetAvailableMovesReturnsMovesFromSourceWithoutMutation()
  {
    ConsolePlayer p1 = TestSupport.player("Alice", Color.BLACK);
    ConsolePlayer p2 = TestSupport.player("Bob", Color.RED);
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Piece knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 2, 2);

    Piece[][] before = TestSupport.copyBoard(game.getBoard(), 5);
    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));

    assertNotNull(moves);
    assertEquals(8, moves.size());
    for (Move m : moves)
    {
      assertEquals(2, m.getSource().getX());
      assertEquals(2, m.getSource().getY());
    }
    for (int x = 0; x < 5; x++)
    {
      for (int y = 0; y < 5; y++)
      {
        assertEquals(before[x][y], game.getPiece(x, y));
      }
    }
  }
}
