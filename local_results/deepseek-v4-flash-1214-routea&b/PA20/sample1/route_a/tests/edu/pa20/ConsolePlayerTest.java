package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class ConsolePlayerTest
{
  private EList<Move> availableMoves()
  {
    EList<Move> moves = new BasicEList<>();
    moves.add(TestSupport.move(0, 0, 1, 1));
    moves.add(TestSupport.move(2, 2, 2, 3));
    return moves;
  }

  @Test
  void validMoveIsParsedAndReturned() throws Exception
  {
    InputStream oldIn = System.in;
    PrintStream oldOut = System.out;
    try
    {
      System.setIn(new ByteArrayInputStream("a1->b2\n".getBytes(StandardCharsets.UTF_8)));
      System.setOut(new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
      ConsolePlayer player = Pa20Factory.eINSTANCE.createConsolePlayer();
      player.setName("console");
      player.setColor(Color.BLUE);
      Configuration cfg = TestSupport.config(5, 0);
      JesonMor game = TestSupport.game(cfg, TestSupport.emptyBoard(5), cfg.getPlayers().get(0));

      Move chosen = player.nextMove(game, availableMoves());

      assertNotNull(chosen);
      assertTrue(TestSupport.sameMove(chosen, 0, 0, 1, 1));
    }
    finally
    {
      System.setIn(oldIn);
      System.setOut(oldOut);
    }
  }

  @Test
  void secondAvailableMoveCoordinatesAreAccepted() throws Exception
  {
    InputStream oldIn = System.in;
    PrintStream oldOut = System.out;
    try
    {
      System.setIn(new ByteArrayInputStream("c3->c4\n".getBytes(StandardCharsets.UTF_8)));
      System.setOut(new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
      ConsolePlayer player = Pa20Factory.eINSTANCE.createConsolePlayer();
      player.setName("console");
      player.setColor(Color.BLUE);
      Configuration cfg = TestSupport.config(5, 0);
      JesonMor game = TestSupport.game(cfg, TestSupport.emptyBoard(5), cfg.getPlayers().get(0));

      Move chosen = player.nextMove(game, availableMoves());

      assertNotNull(chosen);
      assertTrue(TestSupport.sameMove(chosen, 2, 2, 2, 3));
    }
    finally
    {
      System.setIn(oldIn);
      System.setOut(oldOut);
    }
  }

  @Test
  void malformedAndIllegalInputsRepromptUntilValidMove() throws Exception
  {
    InputStream oldIn = System.in;
    PrintStream oldOut = System.out;
    try
    {
      System.setIn(new ByteArrayInputStream("garbage\nc3->d4\na1->b2\n".getBytes(StandardCharsets.UTF_8)));
      System.setOut(new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
      ConsolePlayer player = Pa20Factory.eINSTANCE.createConsolePlayer();
      player.setName("console");
      player.setColor(Color.BLUE);
      Configuration cfg = TestSupport.config(5, 0);
      JesonMor game = TestSupport.game(cfg, TestSupport.emptyBoard(5), cfg.getPlayers().get(0));

      Move chosen = player.nextMove(game, availableMoves());

      assertNotNull(chosen);
      assertTrue(TestSupport.sameMove(chosen, 0, 0, 1, 1));
    }
    finally
    {
      System.setIn(oldIn);
      System.setOut(oldOut);
    }
  }

  @Test
  void outOfBoundsInputRepromptsUntilValidMove() throws Exception
  {
    InputStream oldIn = System.in;
    PrintStream oldOut = System.out;
    try
    {
      System.setIn(new ByteArrayInputStream("z9->a1\na1->b2\n".getBytes(StandardCharsets.UTF_8)));
      System.setOut(new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
      ConsolePlayer player = Pa20Factory.eINSTANCE.createConsolePlayer();
      player.setName("console");
      player.setColor(Color.BLUE);
      Configuration cfg = TestSupport.config(5, 0);
      JesonMor game = TestSupport.game(cfg, TestSupport.emptyBoard(5), cfg.getPlayers().get(0));

      Move chosen = player.nextMove(game, availableMoves());

      assertNotNull(chosen);
      assertTrue(TestSupport.sameMove(chosen, 0, 0, 1, 1));
    }
    finally
    {
      System.setIn(oldIn);
      System.setOut(oldOut);
    }
  }
}
