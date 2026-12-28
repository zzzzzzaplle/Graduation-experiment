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

public class SetupAndGameLoopVictoryTest
{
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
  void firstPlayerCapturesLastOpponentPieceAndWins()
  {
    InputStream originalIn = System.in;
    PrintStream originalOut = System.out;
    try
    {
      System.setIn(new ByteArrayInputStream("a1->c2\n".getBytes(StandardCharsets.UTF_8)));
      System.setOut(new PrintStream(new ByteArrayOutputStream()));

      ConsolePlayer p1 = Pa20Factory.eINSTANCE.createConsolePlayer();
      p1.setName("Alice");
      p1.setColor(Color.RED);
      ConsolePlayer p2 = Pa20Factory.eINSTANCE.createConsolePlayer();
      p2.setName("Bob");
      p2.setColor(Color.BLUE);

      EList<Player> players = new BasicEList<Player>();
      players.add(p1);
      players.add(p2);

      Configuration config = Pa20Factory.eINSTANCE.createConfiguration();
      config.InitConfiguration(3, players, 0);

      Knight knight = Pa20Factory.eINSTANCE.createKnight();
      knight.setPlayer(p1);
      Archer archer = Pa20Factory.eINSTANCE.createArcher();
      archer.setPlayer(p2);
      config.addInitialPiece(knight, 0, 0);
      config.addInitialPiece(archer, 2, 1);

      JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
      game.setConfiguration(config);
      game.setCurrentPlayer(p1);
      game.setBoard(copyBoard(config));
      game.setNumMoves(0);

      Player winner = game.start();

      assertNotNull(winner);
      assertEquals("Alice", winner.getName());
      assertEquals(1, game.getNumMoves());
      assertNull(game.getPiece(0, 0));
      assertSame(knight, game.getPiece(2, 1));
      assertEquals(3, p1.getScore());
      assertEquals(0, p2.getScore());
    }
    finally
    {
      System.setIn(originalIn);
      System.setOut(originalOut);
    }
  }
}
