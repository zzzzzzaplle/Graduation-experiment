package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

public class JesonMorTest
{
  @Test
  void startDeadlockOnTieReturnsCurrentPlayerEvenDuringProtection()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 10, p1, p2);
    p1.setScore(0);
    p2.setScore(0);
    game.setCurrentPlayer(p1);

    Player winner = game.start();
    assertSame(p1, winner);
  }

  @Test
  void startDeadlockReturnsHigherScoringPlayer()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    p1.setScore(2);
    p2.setScore(7);
    game.setCurrentPlayer(p1);

    Player winner = game.start();
    assertSame(p2, winner);
  }

  @Test
  void getWinnerReturnsNullDuringProtectionEvenForCentralKnightMove()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 5, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 4, 3);
    game.setNumMoves(1);

    Move move = TestSupport.move(2, 2, 4, 3);
    assertNull(game.getWinner(p1, knight, move));
  }

  @Test
  void getWinnerKnightMovingOffCentralWinsWhenProtectionOver()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 1, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 4, 3);
    TestSupport.put(game, TestSupport.knight(p2), 0, 0);
    game.setNumMoves(1);

    Move move = TestSupport.move(2, 2, 4, 3);
    assertSame(p1, game.getWinner(p1, knight, move));
  }

  @Test
  void getWinnerKnightMovingOntoCentralDoesNotWin()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 2, 2);
    TestSupport.put(game, TestSupport.knight(p2), 0, 0);
    game.setNumMoves(3);

    Move move = TestSupport.move(4, 3, 2, 2);
    assertNull(game.getWinner(p1, knight, move));
  }

  @Test
  void getWinnerArcherMovingOffCentralDoesNotTriggerCentralCondition()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 4, 2);
    TestSupport.put(game, TestSupport.knight(p2), 0, 0);
    game.setNumMoves(3);

    Move move = TestSupport.move(2, 2, 4, 2);
    assertNull(game.getWinner(p1, archer, move));
  }

  @Test
  void getWinnerWinsWhenOpponentHasNoPiecesLeft()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 1, 0);
    game.setNumMoves(2);

    Move move = TestSupport.move(0, 0, 1, 0);
    assertSame(p1, game.getWinner(p1, archer, move));
  }

  @Test
  void updateScoreAddsManhattanDistance()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(9, 0, p1, p2);
    p1.setScore(5);
    p2.setScore(3);

    Knight knight = TestSupport.knight(p1);
    game.updateScore(p1, knight, TestSupport.move(1, 1, 3, 4));

    assertEquals(10, p1.getScore());
    assertEquals(3, p2.getScore());
  }

  @Test
  void updateScoreUsesAbsoluteDifferences()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(9, 0, p1, p2);
    p1.setScore(0);

    game.updateScore(p1, TestSupport.archer(p1), TestSupport.move(4, 5, 1, 2));
    assertEquals(6, p1.getScore());
  }

  @Test
  void movePieceMovesSourceToDestinationAndIncrementsNumMoves()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    Piece bystander = TestSupport.archer(p1);
    TestSupport.put(game, knight, 0, 0);
    TestSupport.put(game, bystander, 4, 4);
    game.setNumMoves(3);
    p1.setScore(0);

    game.movePiece(TestSupport.move(0, 0, 2, 1));

    assertNull(game.getPiece(0, 0));
    assertSame(knight, game.getPiece(2, 1));
    assertSame(bystander, game.getPiece(4, 4));
    assertEquals(4, game.getNumMoves());
    assertEquals(0, p1.getScore());
  }

  @Test
  void movePieceRemovesCapturedDestinationOccupant()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    Archer victim = TestSupport.archer(p2);
    TestSupport.put(game, knight, 0, 0);
    TestSupport.put(game, victim, 2, 1);
    game.setNumMoves(0);

    game.movePiece(TestSupport.move(0, 0, 2, 1));

    assertNull(game.getPiece(0, 0));
    assertSame(knight, game.getPiece(2, 1));
    assertEquals(1, game.getNumMoves());
  }

  @Test
  void getAvailableMovesAggregatesOnlyMovesOfOwnPieces()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(3, 0, p1, p2);
    Knight own = TestSupport.knight(p1);
    Knight enemy = TestSupport.knight(p2);
    TestSupport.put(game, own, 0, 0);
    TestSupport.put(game, enemy, 2, 0);

    org.eclipse.emf.common.util.EList<Move> moves = game.getAvailableMoves(p1);

    assertEquals(2, moves.size());
    for (Move m : moves)
    {
      assertEquals(0, m.getSource().getX());
      assertEquals(0, m.getSource().getY());
    }
  }

  @Test
  void getAvailableMovesEmptyWhenPlayerHasNoPieces()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(3, 0, p1, p2);
    TestSupport.put(game, TestSupport.knight(p2), 2, 0);

    org.eclipse.emf.common.util.EList<Move> moves = game.getAvailableMoves(p1);
    assertEquals(0, moves.size());
  }
}
