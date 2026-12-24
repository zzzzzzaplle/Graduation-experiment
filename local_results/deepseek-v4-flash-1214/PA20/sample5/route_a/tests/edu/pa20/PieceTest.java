package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class PieceTest
{
  @Test
  void knightLabelIsK()
  {
    Player p1 = TestSupport.player("P1");
    assertEquals('K', TestSupport.knight(p1).getLabel());
  }

  @Test
  void archerLabelIsA()
  {
    Player p1 = TestSupport.player("P1");
    assertEquals('A', TestSupport.archer(p1).getLabel());
  }

  @Test
  void piecePolymorphicGetAvailableMovesDelegatesToKnight()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(3, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 0, 0);

    Piece piece = knight;
    EList<Move> moves = piece.getAvailableMoves(game, TestSupport.place(0, 0));
    assertEquals(2, moves.size());
  }

  @Test
  void piecePolymorphicGetAvailableMovesDelegatesToArcher()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(3, 0, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 1, 1);

    Piece piece = archer;
    EList<Move> moves = piece.getAvailableMoves(game, TestSupport.place(1, 1));
    assertEquals(4, moves.size());
  }
}
