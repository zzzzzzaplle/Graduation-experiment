package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class PieceTest
{
  @Test
  void knightGetLabelReturnsK()
  {
    Piece piece = Pa20Factory.eINSTANCE.createKnight();
    assertEquals('K', piece.getLabel());
  }

  @Test
  void archerGetLabelReturnsA()
  {
    Piece piece = Pa20Factory.eINSTANCE.createArcher();
    assertEquals('A', piece.getLabel());
  }

  @Test
  void abstractGetAvailableMovesDispatchesToConcretePiece()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Piece[][] board = TestSupport.emptyBoard(5);
    Knight knight = Pa20Factory.eINSTANCE.createKnight();
    knight.setPlayer(p1);
    Archer enemy = Pa20Factory.eINSTANCE.createArcher();
    enemy.setPlayer(p2);
    board[0][0] = knight;
    board[4][4] = enemy;
    JesonMor game = TestSupport.game(cfg, board, p1);

    Piece asPiece = knight;
    EList<Move> moves = asPiece.getAvailableMoves(game, TestSupport.place(0, 0));

    assertNotNull(moves);
    assertEquals(2, moves.size());
    assertTrue(TestSupport.hasMove(moves, 0, 0, 1, 2));
    assertTrue(TestSupport.hasMove(moves, 0, 0, 2, 1));
    assertFalse(TestSupport.hasMove(moves, 0, 0, 0, 1));
  }
}
