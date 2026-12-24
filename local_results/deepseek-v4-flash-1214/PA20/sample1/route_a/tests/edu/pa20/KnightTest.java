package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class KnightTest
{
  private Knight newKnight(Player player)
  {
    Knight k = Pa20Factory.eINSTANCE.createKnight();
    k.setPlayer(player);
    return k;
  }

  private Archer newArcher(Player player)
  {
    Archer a = Pa20Factory.eINSTANCE.createArcher();
    a.setPlayer(player);
    return a;
  }

  @Test
  void centerOfEmptyBoardHasEightLShapeMoves()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Knight knight = newKnight(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[2][2] = knight;
    board[4][0] = newArcher(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(8, moves.size());
    for (Move m : moves)
    {
      assertNotNull(m);
      assertEquals(2, m.getSource().getX());
      assertEquals(2, m.getSource().getY());
      int dx = Math.abs(m.getDestination().getX() - 2);
      int dy = Math.abs(m.getDestination().getY() - 2);
      assertTrue((dx == 1 && dy == 2) || (dx == 2 && dy == 1));
      assertTrue(m.getDestination().getX() >= 0 && m.getDestination().getX() < 5);
      assertTrue(m.getDestination().getY() >= 0 && m.getDestination().getY() < 5);
    }
    assertTrue(TestSupport.hasMove(moves, 2, 2, 0, 1));
    assertTrue(TestSupport.hasMove(moves, 2, 2, 4, 3));
  }

  @Test
  void cornerHasOnlyTwoMoves()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Knight knight = newKnight(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[0][0] = knight;
    board[4][4] = newArcher(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(0, 0));

    assertEquals(2, moves.size());
    assertTrue(TestSupport.hasMove(moves, 0, 0, 1, 2));
    assertTrue(TestSupport.hasMove(moves, 0, 0, 2, 1));
  }

  @Test
  void blockingPieceOnLegSquareRemovesBlockedMoves()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Knight knight = newKnight(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[2][2] = knight;
    board[3][2] = newArcher(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(6, moves.size());
    assertFalse(TestSupport.hasMove(moves, 2, 2, 4, 3));
    assertFalse(TestSupport.hasMove(moves, 2, 2, 4, 1));
    assertTrue(TestSupport.hasMove(moves, 2, 2, 0, 1));
  }

  @Test
  void friendlyDestinationExcludedButEnemyDestinationIncluded()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Knight knight = newKnight(p1);
    Archer friendly = newArcher(p1);
    Archer enemy = newArcher(p2);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[2][2] = knight;
    board[4][3] = friendly;
    board[4][1] = enemy;
    JesonMor game = TestSupport.game(cfg, board, p1);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(7, moves.size());
    assertFalse(TestSupport.hasMove(moves, 2, 2, 4, 3));
    assertTrue(TestSupport.hasMove(moves, 2, 2, 4, 1));
  }

  @Test
  void capturesDisallowedDuringProtectionAndAllowedAfter()
  {
    Configuration cfg = TestSupport.config(5, 3);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Knight knight = newKnight(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[2][2] = knight;
    board[4][1] = newArcher(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);
    game.setNumMoves(0);

    EList<Move> protectedMoves = knight.getAvailableMoves(game, TestSupport.place(2, 2));
    assertEquals(7, protectedMoves.size());
    assertFalse(TestSupport.hasMove(protectedMoves, 2, 2, 4, 1));

    game.setNumMoves(3);
    EList<Move> unprotectedMoves = knight.getAvailableMoves(game, TestSupport.place(2, 2));
    assertEquals(8, unprotectedMoves.size());
    assertTrue(TestSupport.hasMove(unprotectedMoves, 2, 2, 4, 1));
  }
}
