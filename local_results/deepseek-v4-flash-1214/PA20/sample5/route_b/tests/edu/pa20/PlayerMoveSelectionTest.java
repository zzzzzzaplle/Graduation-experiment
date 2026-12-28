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

public class PlayerMoveSelectionTest
{
  private Place place(int x, int y)
  {
    Place place = Pa20Factory.eINSTANCE.createPlace();
    place.setX(x);
    place.setY(y);
    return place;
  }

  private Move move(int sx, int sy, int dx, int dy)
  {
    Move move = Pa20Factory.eINSTANCE.createMove();
    move.setSource(place(sx, sy));
    move.setDestination(place(dx, dy));
    return move;
  }

  private JesonMor newGame(Player p1, Player p2)
  {
    EList<Player> players = new BasicEList<Player>();
    players.add(p1);
    players.add(p2);
    Configuration config = Pa20Factory.eINSTANCE.createConfiguration();
    config.InitConfiguration(5, players, 0);
    JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
    game.setConfiguration(config);
    game.setCurrentPlayer(p1);
    return game;
  }

  private boolean sameCoordinates(Move a, Move b)
  {
    return a != null && b != null
        && a.getSource() != null && b.getSource() != null
        && a.getDestination() != null && b.getDestination() != null
        && a.getSource().getX() == b.getSource().getX()
        && a.getSource().getY() == b.getSource().getY()
        && a.getDestination().getX() == b.getDestination().getX()
        && a.getDestination().getY() == b.getDestination().getY();
  }

  @Test
  void consolePlayerRetriesUntilValidAvailableMove()
  {
    InputStream originalIn = System.in;
    PrintStream originalOut = System.out;
    try
    {
      System.setIn(new ByteArrayInputStream("bogus\na1->a1\na1->z9\na1->c2\n"
          .getBytes(StandardCharsets.UTF_8)));
      System.setOut(new PrintStream(new ByteArrayOutputStream()));

      ConsolePlayer console = Pa20Factory.eINSTANCE.createConsolePlayer();
      console.setName("Console");
      RandomPlayer opponent = Pa20Factory.eINSTANCE.createRandomPlayer();
      opponent.setName("Opponent");
      JesonMor game = newGame(console, opponent);

      EList<Move> availableMoves = new BasicEList<Move>();
      Move first = move(0, 0, 2, 1);
      Move second = move(0, 0, 1, 2);
      availableMoves.add(first);
      availableMoves.add(second);

      Move chosen = console.nextMove(game, availableMoves);

      assertNotNull(chosen);
      assertTrue(sameCoordinates(first, chosen));
      assertEquals(0, game.getNumMoves());
    }
    finally
    {
      System.setIn(originalIn);
      System.setOut(originalOut);
    }
  }

  @Test
  void randomPlayerReturnsElementOfAvailableMoves()
  {
    RandomPlayer random = Pa20Factory.eINSTANCE.createRandomPlayer();
    random.setName("Random");
    ConsolePlayer opponent = Pa20Factory.eINSTANCE.createConsolePlayer();
    opponent.setName("Opponent");
    JesonMor game = newGame(random, opponent);

    EList<Move> availableMoves = new BasicEList<Move>();
    Move m1 = move(0, 0, 2, 1);
    Move m2 = move(0, 0, 1, 2);
    Move m3 = move(0, 0, 2, 0);
    availableMoves.add(m1);
    availableMoves.add(m2);
    availableMoves.add(m3);

    for (int i = 0; i < 50; i++)
    {
      Move picked = random.nextMove(game, availableMoves);
      assertNotNull(picked);
      boolean contained = sameCoordinates(picked, m1)
          || sameCoordinates(picked, m2)
          || sameCoordinates(picked, m3);
      assertTrue(contained);
      assertEquals(0, game.getNumMoves());
    }
  }
}
