package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class JesonMorTest
{
  private Knight knight(Player p)
  {
    Knight k = Pa20Factory.eINSTANCE.createKnight();
    k.setPlayer(p);
    return k;
  }

  private Archer archer(Player p)
  {
    Archer a = Pa20Factory.eINSTANCE.createArcher();
    a.setPlayer(p);
    return a;
  }

  private PrintStream silenceOutput()
  {
    PrintStream old = System.out;
    System.setOut(new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
    return old;
  }

  @Test
  void updateScoreAddsManhattanDistance()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    JesonMor game = TestSupport.game(cfg, TestSupport.emptyBoard(5), p1);
    p1.setScore(5);

    game.updateScore(p1, knight(p1), TestSupport.move(1, 2, 4, 0));

    assertEquals(10, p1.getScore());
  }

  @Test
  void updateScoreAccumulatesOverMultipleMoves()
  {
    Configuration cfg = TestSupport.config(7, 0);
    Player p1 = cfg.getPlayers().get(0);
    JesonMor game = TestSupport.game(cfg, TestSupport.emptyBoard(7), p1);
    p1.setScore(0);

    game.updateScore(p1, archer(p1), TestSupport.move(0, 0, 3, 4));
    game.updateScore(p1, archer(p1), TestSupport.move(3, 4, 3, 4));

    assertEquals(7, p1.getScore());
  }

  @Test
  void movePieceRelocatesPieceClearsSourceIncrementsNumMovesAndUpdatesScore()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Knight piece = knight(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[1][1] = piece;
    JesonMor game = TestSupport.game(cfg, board, p1);
    p1.setScore(2);
    game.setNumMoves(0);

    PrintStream old = silenceOutput();
    try
    {
      game.movePiece(TestSupport.move(1, 1, 2, 3));
    }
    finally
    {
      System.setOut(old);
    }

    assertSame(piece, board[2][3]);
    assertNull(board[1][1]);
    assertEquals(1, game.getNumMoves());
    assertEquals(5, p1.getScore());
  }

  @Test
  void movePieceReplacesCapturedDestinationPiece()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Archer mover = archer(p1);
    Knight captured = knight(p2);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[0][0] = mover;
    board[2][0] = captured;
    JesonMor game = TestSupport.game(cfg, board, p1);
    p1.setScore(0);

    PrintStream old = silenceOutput();
    try
    {
      game.movePiece(TestSupport.move(0, 0, 2, 0));
    }
    finally
    {
      System.setOut(old);
    }

    assertSame(mover, board[2][0]);
    assertNull(board[0][0]);
    assertEquals(1, game.getNumMoves());
    assertEquals(2, p1.getScore());
  }

  @Test
  void getAvailableMovesAggregatesMovesOfAllPlayerPieces()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[0][0] = knight(p1);
    board[4][4] = archer(p1);
    board[2][0] = archer(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);

    EList<Move> moves = game.getAvailableMoves(p1);

    assertEquals(10, moves.size());
    int fromKnight = 0;
    int fromArcher = 0;
    for (Move m : moves)
    {
      if (TestSupport.sameMove(m, 0, 0, m.getDestination().getX(), m.getDestination().getY()))
      {
        fromKnight++;
      }
      if (TestSupport.sameMove(m, 4, 4, m.getDestination().getX(), m.getDestination().getY()))
      {
        fromArcher++;
      }
    }
    assertEquals(2, fromKnight);
    assertEquals(8, fromArcher);
  }

  @Test
  void getAvailableMovesIsEmptyWhenPlayerHasNoPieces()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[2][2] = archer(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);

    EList<Move> moves = game.getAvailableMoves(p1);

    assertEquals(0, moves.size());
  }

  @Test
  void getWinnerReturnsNullDuringProtectionForCentralKnightDeparture()
  {
    Configuration cfg = TestSupport.config(5, 3);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Knight mover = knight(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[0][1] = mover;
    board[4][4] = archer(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);
    game.setNumMoves(2);

    Player winner = game.getWinner(p1, mover, TestSupport.move(2, 2, 0, 1));

    assertNull(winner);
  }

  @Test
  void getWinnerReturnsNullDuringProtectionWhenOpponentEliminated()
  {
    Configuration cfg = TestSupport.config(5, 3);
    Player p1 = cfg.getPlayers().get(0);
    Archer mover = archer(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[0][1] = mover;
    JesonMor game = TestSupport.game(cfg, board, p1);
    game.setNumMoves(0);

    Player winner = game.getWinner(p1, mover, TestSupport.move(0, 0, 0, 1));

    assertNull(winner);
  }

  @Test
  void getWinnerReturnsMoverWhenKnightLeavesCentralSquareAfterProtection()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Knight mover = knight(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[0][1] = mover;
    board[4][4] = archer(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);
    game.setNumMoves(1);

    Player winner = game.getWinner(p1, mover, TestSupport.move(2, 2, 0, 1));

    assertSame(p1, winner);
  }

  @Test
  void getWinnerTriggersAtProtectionBoundary()
  {
    Configuration cfg = TestSupport.config(5, 2);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Knight mover = knight(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[0][1] = mover;
    board[4][4] = archer(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);
    game.setNumMoves(2);

    Player winner = game.getWinner(p1, mover, TestSupport.move(2, 2, 0, 1));

    assertSame(p1, winner);
  }

  @Test
  void getWinnerReturnsNullWhenKnightMovesBetweenNonCentralSquares()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Knight mover = knight(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[3][2] = mover;
    board[4][4] = archer(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);
    game.setNumMoves(1);

    assertNull(game.getWinner(p1, mover, TestSupport.move(1, 1, 3, 2)));
  }

  @Test
  void getWinnerReturnsNullWhenKnightMovesOntoCentralSquare()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Knight mover = knight(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[2][2] = mover;
    board[4][4] = archer(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);
    game.setNumMoves(1);

    assertNull(game.getWinner(p1, mover, TestSupport.move(0, 1, 2, 2)));
  }

  @Test
  void getWinnerReturnsNullWhenArcherLeavesCentralSquare()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Archer mover = archer(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[2][4] = mover;
    board[4][4] = knight(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);
    game.setNumMoves(1);

    assertNull(game.getWinner(p1, mover, TestSupport.move(2, 2, 2, 4)));
  }

  @Test
  void getWinnerReturnsMoverWhenOpponentHasNoPieces()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Archer mover = archer(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[2][2] = mover;
    JesonMor game = TestSupport.game(cfg, board, p1);
    game.setNumMoves(1);

    Player winner = game.getWinner(p1, mover, TestSupport.move(0, 2, 2, 2));

    assertSame(p1, winner);
  }

  @Test
  void getWinnerReturnsNullWhenOpponentStillHasPieces()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Archer mover = archer(p1);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[2][2] = mover;
    board[4][4] = knight(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);
    game.setNumMoves(1);

    assertNull(game.getWinner(p1, mover, TestSupport.move(0, 2, 2, 2)));
  }

  @Test
  void startReturnsCurrentPlayerOnDeadlockTieEvenDuringProtection()
  {
    Configuration cfg = TestSupport.config(5, 10);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    p1.setScore(0);
    p2.setScore(0);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[4][4] = archer(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);

    PrintStream old = silenceOutput();
    try
    {
      Player winner = game.start();
      assertSame(p1, winner);
    }
    finally
    {
      System.setOut(old);
    }
  }

  @Test
  void startReturnsHigherScoringPlayerOnDeadlock()
  {
    Configuration cfg = TestSupport.config(5, 10);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    p1.setScore(1);
    p2.setScore(5);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[4][4] = archer(p2);
    JesonMor game = TestSupport.game(cfg, board, p1);

    PrintStream old = silenceOutput();
    try
    {
      Player winner = game.start();
      assertSame(p2, winner);
    }
    finally
    {
      System.setOut(old);
    }
  }

  @Test
  void startRunsUntilKnightLeavesCentralSquare()
  {
    ScriptedPlayer p1 = new ScriptedPlayer("p1", Color.RED, 2, 2, 0, 1);
    ScriptedPlayer p2 = new ScriptedPlayer("p2", Color.BLACK, 4, 4, 4, 3);
    Configuration cfg = TestSupport.config(5, 0, p1, p2);
    Piece[][] board = TestSupport.emptyBoard(5);
    board[2][2] = knight(p1);
    board[4][4] = archer(p2);
    cfg.setInitialBoard(board);
    JesonMor game = TestSupport.game(cfg, board, p1);

    PrintStream old = silenceOutput();
    try
    {
      Player winner = game.start();
      assertSame(p1, winner);
    }
    finally
    {
      System.setOut(old);
    }
  }

  private static final class ScriptedPlayer extends Player
  {
    private final int sx;
    private final int sy;
    private final int dx;
    private final int dy;

    ScriptedPlayer(String name, Color color, int sx, int sy, int dx, int dy)
    {
      setName(name);
      setColor(color);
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
        if (TestSupport.sameMove(m, sx, sy, dx, dy))
        {
          return m;
        }
      }
      throw new IllegalStateException("scripted move not in available moves");
    }
  }
}
