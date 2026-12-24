package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class ArcherTest
{
  private Archer newArcher(Player player)
  {
    Archer a = Pa20Factory.eINSTANCE.createArcher();
    a.setPlayer(player);
    return a;
  }

  private Knight newKnight(Player player)
  {
    Knight k = Pa20Factory.eINSTANCE.createKnight();
    k.setPlayer(player);
    return k;
  }

  @Test
  void centerOfEmptyBoardHasEightOrthogonalMoves()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Archer archer = newArcher(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[2][2] = archer;
    board[0][0] = newKnight(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(8, moves.size());
    for (Move m : moves)
    {
      assertEquals(2, m.getSource().getX());
      assertEquals(2, m.getSource().getY());
      int dx = Math.abs(m.getDestination().getX() - 2);
      int dy = Math.abs(m.getDestination().getY() - 2);
      assertEquals(0, dx * dy);
      assertTrue(dx + dy > 0);
    }
    assertTrue(TestSupport.hasMove(moves, 2, 2, 0, 2));
    assertTrue(TestSupport.hasMove(moves, 2, 2, 4, 2));
    assertTrue(TestSupport.hasMove(moves, 2, 2, 2, 0));
    assertTrue(TestSupport.hasMove(moves, 2, 2, 2, 4));
  }

  @Test
  void cornerHasEightOrthogonalMovesOnEmptyBoard()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Archer archer = newArcher(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[0][0] = archer;
    board[4][4] = newKnight(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(0, 0));

    assertEquals(8, moves.size());
    assertTrue(TestSupport.hasMove(moves, 0, 0, 4, 0));
    assertTrue(TestSupport.hasMove(moves, 0, 0, 0, 4));
  }

  @Test
  void pieceBlocksNonCapturingSlide()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Archer archer = newArcher(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[1][1] = archer;
    board[2][1] = newArcher(p2);
    board[4][4] = newKnight(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(1, 1));

    assertEquals(5, moves.size());
    assertFalse(TestSupport.hasMove(moves, 1, 1, 3, 1));
    assertFalse(TestSupport.hasMove(moves, 1, 1, 4, 1));
    assertFalse(TestSupport.hasMove(moves, 1, 1, 2, 1));
    assertTrue(TestSupport.hasMove(moves, 1, 1, 0, 1));
    assertTrue(TestSupport.hasMove(moves, 1, 1, 1, 0));
    assertTrue(TestSupport.hasMove(moves, 1, 1, 1, 4));
  }

  @Test
  void captureRequiresExactlyOneScreen()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Archer archer = newArcher(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[0][0] = archer;
    board[2][0] = newKnight(p2);
    board[4][0] = newKnight(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(0, 0));

    assertEquals(6, moves.size());
    assertTrue(TestSupport.hasMove(moves, 0, 0, 1, 0));
    assertFalse(TestSupport.hasMove(moves, 0, 0, 2, 0));
    assertFalse(TestSupport.hasMove(moves, 0, 0, 3, 0));
    assertTrue(TestSupport.hasMove(moves, 0, 0, 4, 0));
    assertTrue(TestSupport.hasMove(moves, 0, 0, 0, 4));
  }

  @Test
  void captureWithTwoScreensIsIllegal()
  {
    Configuration cfg = TestSupport.config(7, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Archer archer = newArcher(p1);
    Piece[][] board = TestSupport.emptyBoard(7);
    board[0][0] = archer;
    board[1][0] = newKnight(p2);
    board[2][0] = newKnight(p2);
    board[4][0] = newKnight(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(0, 0));

    assertFalse(TestSupport.hasMove(moves, 0, 0, 4, 0));
    assertTrue(TestSupport.hasMove(moves, 0, 0, 2, 0));
    assertFalse(TestSupport.hasMove(moves, 0, 0, 1, 0));
    assertFalse(TestSupport.hasMove(moves, 0, 0, 3, 0));
  }

  @Test
  void friendlyDestinationIsExcludedEvenWithScreen()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Archer archer = newArcher(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[2][2] = archer;
    board[3][2] = newKnight(p2);
    board[4][2] = newArcher(p1);
    JesonMor game = TestSupport.game(cfg, board, p1);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(6, moves.size());
    assertFalse(TestSupport.hasMove(moves, 2, 2, 4, 2));
  }

  @Test
  void capturesDisallowedDuringProtectionAndAllowedAfter()
  {
    Configuration cfg = TestSupport.config(5, 5);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Archer archer = newArcher(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[0][0] = archer;
    board[2][0] = newKnight(p2);
    board[4][0] = newKnight(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);
    game.setNumMoves(0);

    EList<Move> protectedMoves = archer.getAvailableMoves(game, TestSupport.place(0, 0));
    assertEquals(5, protectedMoves.size());
    assertFalse(TestSupport.hasMove(protectedMoves, 0, 0, 4, 0));

    game.setNumMoves(5);
    EList<Move> unprotectedMoves = archer.getAvailableMoves(game, TestSupport.place(0, 0));
    assertEquals(6, unprotectedMoves.size());
    assertTrue(TestSupport.hasMove(unprotectedMoves, 0, 0, 4, 0));
  }
}
