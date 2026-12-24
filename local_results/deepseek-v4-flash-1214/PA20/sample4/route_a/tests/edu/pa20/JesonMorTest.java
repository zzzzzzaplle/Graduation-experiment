package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayDeque;
import java.util.Deque;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JesonMorTest
{
  private ConsolePlayer p1;
  private ConsolePlayer p2;

  @BeforeEach
  void setUp()
  {
    p1 = TestSupport.player("Alice", Color.BLACK);
    p2 = TestSupport.player("Bob", Color.RED);
  }

  private static class ScriptedPlayer extends ConsolePlayer
  {
    private final Deque<Move> script = new ArrayDeque<Move>();

    public ScriptedPlayer()
    {
      super();
    }

    void enqueue(Move move)
    {
      script.addLast(move);
    }

    @Override
    public Move nextMove(Game game, EList<Move> availableMoves)
    {
      Move wanted = script.pollFirst();
      if (wanted == null)
      {
        throw new IllegalStateException("No scripted move available");
      }
      for (Move candidate : availableMoves)
      {
        if (candidate.getSource() != null && candidate.getDestination() != null
            && candidate.getSource().getX() == wanted.getSource().getX()
            && candidate.getSource().getY() == wanted.getSource().getY()
            && candidate.getDestination().getX() == wanted.getDestination().getX()
            && candidate.getDestination().getY() == wanted.getDestination().getY())
        {
          return candidate;
        }
      }
      throw new IllegalStateException("Scripted move is not among available moves");
    }
  }

  @Test
  void updateScoreAddsManhattanDistance()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    p1.setScore(10);
    p2.setScore(7);
    Knight piece = TestSupport.knight(p1);

    game.updateScore(p1, piece, TestSupport.move(0, 0, 3, 4));

    assertEquals(17, p1.getScore());
    assertEquals(7, p2.getScore());
    assertEquals(0, game.getNumMoves());
  }

  @Test
  void updateScoreAddsZeroForNilDistance()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    p1.setScore(5);
    Archer piece = TestSupport.archer(p1);

    game.updateScore(p1, piece, TestSupport.move(2, 2, 2, 2));

    assertEquals(5, p1.getScore());
  }

  @Test
  void updateScoreAccumulatesAcrossMultipleMoves()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    p1.setScore(0);
    Archer piece = TestSupport.archer(p1);

    game.updateScore(p1, piece, TestSupport.move(1, 2, 4, 2));
    assertEquals(3, p1.getScore());
    game.updateScore(p1, piece, TestSupport.move(1, 2, 1, 5));
    assertEquals(6, p1.getScore());
  }

  @Test
  void movePieceMovesPieceUpdatesCountAndScoreAndRefreshesOutput()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    game.setCurrentPlayer(p1);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 1, 1);
    p1.setScore(0);

    PrintStream originalOut = System.out;
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    System.setOut(new PrintStream(output));
    try
    {
      game.movePiece(TestSupport.move(1, 1, 3, 2));
    }
    finally
    {
      System.setOut(originalOut);
    }

    assertNull(game.getPiece(1, 1));
    assertSame(knight, game.getPiece(3, 2));
    assertEquals(1, game.getNumMoves());
    assertEquals(3, p1.getScore());
    assertEquals(0, p2.getScore());
    assertTrue(output.size() > 0);
  }

  @Test
  void movePieceCapturesOccupantOnDestination()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    game.setCurrentPlayer(p1);
    Knight knight = TestSupport.knight(p1);
    Archer victim = TestSupport.archer(p2);
    TestSupport.put(game, knight, 1, 1);
    TestSupport.put(game, victim, 3, 2);
    p1.setScore(0);
    p2.setScore(4);

    PrintStream originalOut = System.out;
    System.setOut(new PrintStream(new ByteArrayOutputStream()));
    try
    {
      game.movePiece(TestSupport.move(1, 1, 3, 2));
    }
    finally
    {
      System.setOut(originalOut);
    }

    assertNull(game.getPiece(1, 1));
    assertSame(knight, game.getPiece(3, 2));
    assertEquals(1, game.getNumMoves());
    assertEquals(3, p1.getScore());
    assertEquals(4, p2.getScore());
  }

  @Test
  void getWinnerReturnsNullDuringProtection()
  {
    JesonMor game = TestSupport.game(5, 5, p1, p2);
    game.setNumMoves(4);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 3, 4);

    Player winner = game.getWinner(p1, knight, TestSupport.move(2, 2, 3, 4));

    assertNull(winner);
  }

  @Test
  void getWinnerReturnsLastPlayerWhenKnightLeavesCentralSquare()
  {
    JesonMor game = TestSupport.game(5, 5, p1, p2);
    game.setNumMoves(5);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 3, 4);
    TestSupport.put(game, TestSupport.knight(p2), 0, 0);

    Player winner = game.getWinner(p1, knight, TestSupport.move(2, 2, 3, 4));

    assertSame(p1, winner);
  }

  @Test
  void getWinnerDoesNotTriggerWhenArcherLeavesCentralSquare()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    game.setNumMoves(1);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 2, 4);
    TestSupport.put(game, TestSupport.knight(p2), 0, 0);

    Player winner = game.getWinner(p1, archer, TestSupport.move(2, 2, 2, 4));

    assertNull(winner);
  }

  @Test
  void getWinnerDoesNotTriggerForNonCentralKnightMove()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    game.setNumMoves(1);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 2, 3);
    TestSupport.put(game, TestSupport.knight(p2), 0, 0);

    Player winner = game.getWinner(p1, knight, TestSupport.move(1, 1, 2, 3));

    assertNull(winner);
  }

  @Test
  void getWinnerReturnsLastPlayerWhenOpponentHasNoPieces()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    game.setNumMoves(1);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 1, 1);

    Player winner = game.getWinner(p1, archer, TestSupport.move(0, 0, 1, 1));

    assertSame(p1, winner);
  }

  @Test
  void getWinnerReturnsNullWhenBothHavePiecesAndNoCentralKnight()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    game.setNumMoves(1);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 1, 1);
    TestSupport.put(game, TestSupport.knight(p2), 4, 4);

    Player winner = game.getWinner(p1, archer, TestSupport.move(0, 0, 1, 1));

    assertNull(winner);
  }

  @Test
  void getWinnerDoesNotMutateState()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    game.setNumMoves(1);
    p1.setScore(3);
    p2.setScore(2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 3, 4);
    TestSupport.put(game, TestSupport.knight(p2), 0, 0);
    Piece[][] before = TestSupport.copyBoard(game.getBoard(), 5);

    Player winner = game.getWinner(p1, knight, TestSupport.move(2, 2, 3, 4));

    assertSame(p1, winner);
    assertEquals(1, game.getNumMoves());
    assertEquals(3, p1.getScore());
    assertEquals(2, p2.getScore());
    for (int x = 0; x < 5; x++)
    {
      for (int y = 0; y < 5; y++)
      {
        assertTrue(before[x][y] == game.getPiece(x, y));
      }
    }
  }

  @Test
  void getAvailableMovesAggregatesSinglePlayerPieces()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 2, 2);
    TestSupport.put(game, TestSupport.knight(p2), 4, 0);

    EList<Move> moves = game.getAvailableMoves(p1);

    assertNotNull(moves);
    assertEquals(8, moves.size());
    int[][] expected = {
        {4, 1}, {4, 3}, {0, 1}, {0, 3},
        {3, 0}, {3, 4}, {1, 0}, {1, 4}
    };
    for (int[] d : expected)
    {
      assertTrue(TestSupport.hasMove(moves, 2, 2, d[0], d[1]));
    }
  }

  @Test
  void getAvailableMovesReturnsEmptyWhenPlayerHasNoPieces()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    TestSupport.put(game, TestSupport.knight(p2), 2, 2);

    EList<Move> moves = game.getAvailableMoves(p1);

    assertNotNull(moves);
    assertTrue(moves.isEmpty());
  }

  @Test
  void getAvailableMovesAggregatesAllOwnPiecesWithoutExtraFiltering()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    Archer archer = TestSupport.archer(p1);
    Knight opponent = TestSupport.knight(p2);
    TestSupport.put(game, knight, 0, 0);
    TestSupport.put(game, archer, 4, 4);
    TestSupport.put(game, opponent, 2, 2);

    EList<Move> moves = game.getAvailableMoves(p1);

    assertEquals(10, moves.size());
    assertTrue(TestSupport.hasMove(moves, 0, 0, 1, 2));
    assertTrue(TestSupport.hasMove(moves, 0, 0, 2, 1));
    assertTrue(TestSupport.hasMove(moves, 4, 4, 3, 4));
    assertTrue(TestSupport.hasMove(moves, 4, 4, 0, 4));
    assertTrue(TestSupport.hasMove(moves, 4, 4, 4, 3));
    assertTrue(TestSupport.hasMove(moves, 4, 4, 4, 0));
    for (Move m : moves)
    {
      assertNotNull(m.getSource());
      assertTrue(game.getPiece(m.getSource()).getPlayer().equal(p1));
    }
  }

  @Test
  void startReturnsHigherScorePlayerOnImmediateDeadlock()
  {
    ScriptedPlayer s1 = new ScriptedPlayer();
    s1.setName("Alice");
    s1.setColor(Color.BLACK);
    s1.setScore(10);
    ScriptedPlayer s2 = new ScriptedPlayer();
    s2.setName("Bob");
    s2.setColor(Color.RED);
    s2.setScore(5);
    Configuration config = TestSupport.configuration(5, 5, s1, s2);
    config.addInitialPiece(TestSupport.knight(s2), 0, 0);
    JesonMor game = TestSupport.gameOf(config, 5);

    Player winner = game.start();

    assertSame(s1, winner);
  }

  @Test
  void startReturnsSecondPlayerOnImmediateDeadlockWhenHigherScored()
  {
    ScriptedPlayer s1 = new ScriptedPlayer();
    s1.setName("Alice");
    s1.setColor(Color.BLACK);
    s1.setScore(2);
    ScriptedPlayer s2 = new ScriptedPlayer();
    s2.setName("Bob");
    s2.setColor(Color.RED);
    s2.setScore(9);
    Configuration config = TestSupport.configuration(5, 10, s1, s2);
    config.addInitialPiece(TestSupport.knight(s2), 0, 0);
    JesonMor game = TestSupport.gameOf(config, 5);

    Player winner = game.start();

    assertSame(s2, winner);
  }

  @Test
  void startAwardsDeadlockTieToCurrentPlayer()
  {
    ScriptedPlayer s1 = new ScriptedPlayer();
    s1.setName("Alice");
    s1.setColor(Color.BLACK);
    s1.setScore(5);
    ScriptedPlayer s2 = new ScriptedPlayer();
    s2.setName("Bob");
    s2.setColor(Color.RED);
    s2.setScore(5);
    Configuration config = TestSupport.configuration(5, 5, s1, s2);
    config.addInitialPiece(TestSupport.knight(s2), 0, 0);
    JesonMor game = TestSupport.gameOf(config, 5);

    Player winner = game.start();

    assertSame(s1, winner);
  }

  @Test
  void startEndsWhenFirstPlayerCapturesOpponentsLastPiece()
  {
    ScriptedPlayer s1 = new ScriptedPlayer();
    s1.setName("Alice");
    s1.setColor(Color.BLACK);
    s1.setScore(0);
    ScriptedPlayer s2 = new ScriptedPlayer();
    s2.setName("Bob");
    s2.setColor(Color.RED);
    s2.setScore(0);
    s1.enqueue(TestSupport.move(0, 0, 0, 3));

    Configuration config = TestSupport.configuration(5, 0, s1, s2);
    config.addInitialPiece(TestSupport.archer(s1), 0, 0);
    config.addInitialPiece(TestSupport.knight(s1), 0, 1);
    config.addInitialPiece(TestSupport.knight(s2), 0, 3);
    JesonMor game = TestSupport.gameOf(config, 5);

    PrintStream originalOut = System.out;
    System.setOut(new PrintStream(new ByteArrayOutputStream()));
    Player winner;
    try
    {
      winner = game.start();
    }
    finally
    {
      System.setOut(originalOut);
    }

    assertSame(s1, winner);
    assertEquals(1, game.getNumMoves());
    assertEquals(3, s1.getScore());
    assertEquals(0, s2.getScore());
  }

  @Test
  void startAlternatesTurnsUntilSecondPlayerWins()
  {
    ScriptedPlayer s1 = new ScriptedPlayer();
    s1.setName("Alice");
    s1.setColor(Color.BLACK);
    s1.setScore(0);
    ScriptedPlayer s2 = new ScriptedPlayer();
    s2.setName("Bob");
    s2.setColor(Color.RED);
    s2.setScore(0);
    s1.enqueue(TestSupport.move(0, 3, 0, 4));
    s2.enqueue(TestSupport.move(0, 0, 0, 4));

    Configuration config = TestSupport.configuration(5, 0, s1, s2);
    config.addInitialPiece(TestSupport.archer(s1), 0, 3);
    config.addInitialPiece(TestSupport.archer(s2), 0, 0);
    config.addInitialPiece(TestSupport.knight(s2), 0, 1);
    JesonMor game = TestSupport.gameOf(config, 5);

    PrintStream originalOut = System.out;
    System.setOut(new PrintStream(new ByteArrayOutputStream()));
    Player winner;
    try
    {
      winner = game.start();
    }
    finally
    {
      System.setOut(originalOut);
    }

    assertSame(s2, winner);
    assertEquals(2, game.getNumMoves());
    assertEquals(1, s1.getScore());
    assertEquals(4, s2.getScore());
  }
}
