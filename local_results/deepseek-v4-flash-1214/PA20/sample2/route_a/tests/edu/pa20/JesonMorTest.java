package edu.pa20;

import static edu.pa20.TestSupportTest.archer;
import static edu.pa20.TestSupportTest.hasMove;
import static edu.pa20.TestSupportTest.knight;
import static edu.pa20.TestSupportTest.move;
import static edu.pa20.TestSupportTest.newGame;
import static edu.pa20.TestSupportTest.randomPlayer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class JesonMorTest
{
  static class ScriptedPlayer extends Player
  {
    private final int sx;
    private final int sy;
    private final int dx;
    private final int dy;

    ScriptedPlayer(String name, int sx, int sy, int dx, int dy)
    {
      super();
      setName(name);
      setColor(Color.RED);
      this.sx = sx;
      this.sy = sy;
      this.dx = dx;
      this.dy = dy;
    }

    @Override
    public Move nextMove(Game game, EList<Move> availableMoves)
    {
      for (Move m : availableMoves)
      {
        if (TestSupportTest.sameMove(m, sx, sy, dx, dy))
        {
          return m;
        }
      }
      throw new AssertionError("Requested move is not among available moves");
    }
  }

  @Test
  void updateScoreAddsManhattanDistance()
  {
    Player p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 0, p1, p2);
    p1.setScore(3);
    game.updateScore(p1, knight(p1), move(0, 0, 2, 1));
    assertEquals(6, p1.getScore());
  }

  @Test
  void updateScoreHandlesNegativeOffsets()
  {
    Player p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 0, p1, p2);
    p1.setScore(0);
    game.updateScore(p1, archer(p1), move(4, 4, 2, 1));
    assertEquals(5, p1.getScore());
  }

  @Test
  void movePieceRelocatesPieceClearsSourceAndUpdatesState()
  {
    Player p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 0, p1, p2);
    Knight k = knight(p1);
    game.getBoard()[0][0] = k;
    game.setCurrentPlayer(p1);
    game.setNumMoves(0);
    p1.setScore(0);

    game.movePiece(move(0, 0, 2, 1));

    assertNull(game.getBoard()[0][0]);
    assertSame(k, game.getBoard()[2][1]);
    assertEquals(1, game.getNumMoves());
    assertEquals(3, p1.getScore());
  }

  @Test
  void movePieceCapturesPieceOnDestination()
  {
    Player p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 0, p1, p2);
    Knight k = knight(p1);
    Archer enemy = archer(p2);
    game.getBoard()[0][0] = k;
    game.getBoard()[2][1] = enemy;
    game.setCurrentPlayer(p1);
    game.setNumMoves(0);
    p1.setScore(0);

    game.movePiece(move(0, 0, 2, 1));

    assertNull(game.getBoard()[0][0]);
    assertSame(k, game.getBoard()[2][1]);
    assertEquals(1, game.getNumMoves());
    assertEquals(3, p1.getScore());
  }

  @Test
  void getWinnerReturnsNullWhileProtectionActive()
  {
    Player p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 2, p1, p2);
    Knight k = knight(p1);
    game.getBoard()[4][3] = k;
    game.getBoard()[0][0] = archer(p2);
    game.setNumMoves(0);

    Player winner = game.getWinner(p1, k, move(2, 2, 4, 3));
    assertNull(winner);
  }

  @Test
  void getWinnerReturnsMoverWhenKnightLeavesCenterAfterProtection()
  {
    Player p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 2, p1, p2);
    Knight k = knight(p1);
    game.getBoard()[4][3] = k;
    game.getBoard()[0][0] = archer(p2);
    game.setNumMoves(2);

    Player winner = game.getWinner(p1, k, move(2, 2, 4, 3));
    assertSame(p1, winner);
  }

  @Test
  void getWinnerReturnsMoverWhenOpponentHasNoPieces()
  {
    Player p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 0, p1, p2);
    Archer a = archer(p1);
    game.getBoard()[1][0] = a;
    game.setNumMoves(1);

    Player winner = game.getWinner(p1, a, move(0, 0, 1, 0));
    assertSame(p1, winner);
  }

  @Test
  void getWinnerReturnsNullWhenNoWinConditionHolds()
  {
    Player p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 0, p1, p2);
    Archer a = archer(p1);
    game.getBoard()[1][0] = a;
    game.getBoard()[4][4] = archer(p2);
    game.setNumMoves(1);

    Player winner = game.getWinner(p1, a, move(0, 0, 1, 0));
    assertNull(winner);
  }

  @Test
  void startReturnsWinnerAfterKnightMovesOffCenter()
  {
    ScriptedPlayer p1 = new ScriptedPlayer("P1", 2, 2, 0, 1);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 0, p1, p2);
    Knight k = knight(p1);
    game.getBoard()[2][2] = k;
    game.getBoard()[4][4] = archer(p2);
    p1.setScore(0);

    Player winner = game.start();

    assertSame(p1, winner);
    assertNull(game.getBoard()[2][2]);
    assertSame(k, game.getBoard()[0][1]);
    assertEquals(1, game.getNumMoves());
    assertEquals(3, p1.getScore());
  }

  @Test
  void startDeadlockAwardsHigherScorePlayer()
  {
    Player p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 0, p1, p2);
    game.getBoard()[4][4] = archer(p2);
    p1.setScore(0);
    p2.setScore(5);

    Player winner = game.start();

    assertSame(p2, winner);
  }

  @Test
  void startDeadlockTieAwardsCurrentPlayer()
  {
    Player p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 0, p1, p2);
    game.getBoard()[4][4] = archer(p2);
    p1.setScore(4);
    p2.setScore(4);

    Player winner = game.start();

    assertSame(p1, winner);
  }

  @Test
  void getAvailableMovesAggregatesMovesOfAllPlayerPieces()
  {
    Player p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 0, p1, p2);
    Knight k = knight(p1);
    Archer a = archer(p1);
    game.getBoard()[0][0] = k;
    game.getBoard()[4][4] = a;
    game.getBoard()[2][2] = archer(p2);

    List<Move> list = game.getAvailableMoves(p1);

    assertEquals(10, list.size());
    assertTrue(hasMove(list, 0, 0, 2, 1));
    assertTrue(hasMove(list, 0, 0, 1, 2));
    assertTrue(hasMove(list, 4, 4, 0, 4));
    assertTrue(hasMove(list, 4, 4, 4, 0));
    for (Move m : list)
    {
      assertFalse(m.getSource().getX() == 2 && m.getSource().getY() == 2);
    }
    assertSame(k, game.getBoard()[0][0]);
    assertSame(a, game.getBoard()[4][4]);
  }

  @Test
  void getAvailableMovesIsEmptyWhenPlayerHasNoPieces()
  {
    Player p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 0, p1, p2);
    game.getBoard()[2][2] = archer(p2);

    EList<Move> available = game.getAvailableMoves(p1);
    assertTrue(available.isEmpty());
  }
}
