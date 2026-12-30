package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.emf.common.util.BasicEList;
import org.junit.jupiter.api.Test;

public class ConsolePlayerNextMoveTest
{
  private JesonMor newGame()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    return TestSupport.newGame(5, p1, p2, 0);
  }

  @Test
  public void test_17_console_player_next_move_01()
  {
    JesonMor game = newGame();
    ConsolePlayer player = TestSupport.consolePlayer("C", Color.RED, 0);
    BasicEList<Move> available = TestSupport.moveList(
        TestSupport.move(0, 0, 1, 0),
        TestSupport.move(2, 2, 3, 2));
    InputStream originalIn = System.in;
    PrintStream originalOut = System.out;
    ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
    try
    {
      System.setIn(new ByteArrayInputStream("not-a-move\na1->z9\na1->c3\na1->b1\n".getBytes(StandardCharsets.UTF_8)));
      System.setOut(new PrintStream(outBytes, true, StandardCharsets.UTF_8));
      Move result = player.nextMove(game, available);
      assertNotNull(result);
      assertTrue(TestSupport.containsMove(available, result));
      assertTrue(result.equal(TestSupport.move(0, 0, 1, 0)));
      assertTrue(outBytes.toString(StandardCharsets.UTF_8).length() > 0);
    }
    finally
    {
      System.setIn(originalIn);
      System.setOut(originalOut);
    }
  }

  @Test
  public void test_17_console_player_next_move_02()
  {
    JesonMor game = newGame();
    ConsolePlayer player = TestSupport.consolePlayer("C", Color.RED, 0);
    BasicEList<Move> available = TestSupport.moveList(
        TestSupport.move(0, 0, 1, 0),
        TestSupport.move(2, 2, 3, 2));
    InputStream originalIn = System.in;
    PrintStream originalOut = System.out;
    ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
    try
    {
      System.setIn(new ByteArrayInputStream("a1->b1\n".getBytes(StandardCharsets.UTF_8)));
      System.setOut(new PrintStream(outBytes, true, StandardCharsets.UTF_8));
      Move result = player.nextMove(game, available);
      assertNotNull(result);
      assertEquals(0, result.getSource().getX());
      assertEquals(0, result.getSource().getY());
      assertEquals(1, result.getDestination().getX());
      assertEquals(0, result.getDestination().getY());
      assertTrue(TestSupport.containsMove(available, result));
    }
    finally
    {
      System.setIn(originalIn);
      System.setOut(originalOut);
    }
  }
}
