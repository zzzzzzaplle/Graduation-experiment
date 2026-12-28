package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class DeadlockImmediateTerminationTest
{
  private EList<Player> twoPlayers(Player p1, Player p2)
  {
    EList<Player> players = new BasicEList<Player>();
    players.add(p1);
    players.add(p2);
    return players;
  }

  private Piece[][] copyBoard(Configuration config)
  {
    int size = config.getSize();
    Piece[][] copy = new Piece[size][size];
    Piece[][] source = config.getInitialBoard();
    for (int x = 0; x < size; x++)
    {
      System.arraycopy(source[x], 0, copy[x], 0, size);
    }
    return copy;
  }

  @Test
  void deadlockOnFirstTurnEndsImmediatelyAndCurrentPlayerWinsTie()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");

    Configuration config = Pa20Factory.eINSTANCE.createConfiguration();
    config.InitConfiguration(3, twoPlayers(p1, p2), 2);
    Knight p2Knight = Pa20Factory.eINSTANCE.createKnight();
    p2Knight.setPlayer(p2);
    config.addInitialPiece(p2Knight, 0, 0);

    JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
    game.setConfiguration(config);
    game.setCurrentPlayer(p1);
    game.setBoard(copyBoard(config));
    game.setNumMoves(0);

    Player winner = game.start();

    assertNotNull(winner);
    assertEquals("P1", winner.getName());
    assertEquals(0, game.getNumMoves());
  }

  @Test
  void deadlockAfterScoringMoveDuringProtectionAwardsHigherScore()
  {
    InputStream originalIn = System.in;
    PrintStream originalOut = System.out;
    try
    {
      System.setIn(new ByteArrayInputStream("a1->c2\n".getBytes(StandardCharsets.UTF_8)));
      System.setOut(new PrintStream(new ByteArrayOutputStream()));

      ConsolePlayer p1 = Pa20Factory.eINSTANCE.createConsolePlayer();
      p1.setName("C1");
      p1.setColor(Color.RED);
      RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
      p2.setName("C2");
      p2.setColor(Color.BLUE);

      Configuration config = Pa20Factory.eINSTANCE.createConfiguration();
      config.InitConfiguration(5, twoPlayers(p1, p2), 5);
      Knight p1Knight = Pa20Factory.eINSTANCE.createKnight();
      p1Knight.setPlayer(p1);
      config.addInitialPiece(p1Knight, 0, 0);

      JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
      game.setConfiguration(config);
      game.setCurrentPlayer(p1);
      game.setBoard(copyBoard(config));
      game.setNumMoves(0);

      Player winner = game.start();

      assertNotNull(winner);
      assertEquals("C1", winner.getName());
      assertEquals(3, p1.getScore());
      assertEquals(0, p2.getScore());
      assertEquals(1, game.getNumMoves());
      assertNull(game.getPiece(0, 0));
      assertSame(p1Knight, game.getPiece(2, 1));
    }
    finally
    {
      System.setIn(originalIn);
      System.setOut(originalOut);
    }
  }
}
