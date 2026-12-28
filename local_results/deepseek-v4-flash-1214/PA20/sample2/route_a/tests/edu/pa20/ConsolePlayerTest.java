package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class ConsolePlayerTest
{
  private String runWithInput(String input, EList<Move> availableMoves)
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(3, 0, p1, p2);
    ConsolePlayer player = Pa20Factory.eINSTANCE.createConsolePlayer();
    player.setName("P1");

    InputStream oldIn = System.in;
    PrintStream oldOut = System.out;
    ByteArrayOutputStream sink = new ByteArrayOutputStream();
    try
    {
      System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
      System.setOut(new PrintStream(sink, true, StandardCharsets.UTF_8));
      Move chosen = player.nextMove(game, availableMoves);
      assertNotNull(chosen);
      assertTrue(TestSupport.containsMove(availableMoves, chosen));
      assertEquals(1, availableMoves.size());
      return chosen.getSource().getX() + "," + chosen.getSource().getY() + "->"
          + chosen.getDestination().getX() + "," + chosen.getDestination().getY();
    }
    finally
    {
      System.setIn(oldIn);
      System.setOut(oldOut);
    }
  }

  @Test
  void nextMoveParsesValidCoordinateInput()
  {
    EList<Move> available = TestSupport.moveList(TestSupport.move(0, 0, 1, 2));
    String chosen = runWithInput("a1->b3\n", available);
    assertEquals("0,0->1,2", chosen);
  }

  @Test
  void nextMoveSkipsMalformedOutOfBoundsAndUnavailableInput()
  {
    Move only = TestSupport.move(0, 0, 1, 2);
    EList<Move> available = TestSupport.moveList(only);
    String chosen = runWithInput("zzz\nd1->a1\na1->a2\na1->b3\n", available);
    assertEquals("0,0->1,2", chosen);
  }
}
