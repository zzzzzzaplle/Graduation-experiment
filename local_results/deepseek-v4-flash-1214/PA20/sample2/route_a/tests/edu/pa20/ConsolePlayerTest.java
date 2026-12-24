package edu.pa20;

import static edu.pa20.TestSupportTest.consolePlayer;
import static edu.pa20.TestSupportTest.hasMove;
import static edu.pa20.TestSupportTest.move;
import static edu.pa20.TestSupportTest.moves;
import static edu.pa20.TestSupportTest.newGame;
import static edu.pa20.TestSupportTest.randomPlayer;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ConsolePlayerTest
{
  private InputStream originalIn;

  @BeforeEach
  void saveStdin()
  {
    originalIn = System.in;
  }

  @AfterEach
  void restoreStdin()
  {
    System.setIn(originalIn);
  }

  private void scriptInput(String text)
  {
    System.setIn(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
  }

  @Test
  void validInputReturnsMatchingAvailableMove()
  {
    ConsolePlayer p1 = consolePlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 0, p1, p2);
    EList<Move> available = moves(move(0, 0, 2, 1), move(2, 2, 3, 3));
    scriptInput("a1->c2\n");

    Move chosen = p1.nextMove(game, available);

    assertNotNull(chosen);
    assertTrue(TestSupportTest.sameMove(chosen, 0, 0, 2, 1));
    assertTrue(hasMove(available, chosen.getSource().getX(), chosen.getSource().getY(),
        chosen.getDestination().getX(), chosen.getDestination().getY()));
  }

  @Test
  void repromptsAfterMalformedAndIllegalInput()
  {
    ConsolePlayer p1 = consolePlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 0, p1, p2);
    EList<Move> available = moves(move(0, 0, 2, 1), move(2, 2, 3, 4));
    scriptInput("not a move\na1->z9\nc3->d5\n");

    Move chosen = p1.nextMove(game, available);

    assertNotNull(chosen);
    assertTrue(TestSupportTest.sameMove(chosen, 2, 2, 3, 4));
  }
}
