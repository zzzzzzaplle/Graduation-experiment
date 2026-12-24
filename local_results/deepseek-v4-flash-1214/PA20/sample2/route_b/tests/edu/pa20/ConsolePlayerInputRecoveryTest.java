package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class ConsolePlayerInputRecoveryTest {

  private final Pa20Factory factory = Pa20Factory.eINSTANCE;

  private Place place(int x, int y) {
    Place p = factory.createPlace();
    p.setX(x);
    p.setY(y);
    return p;
  }

  private Move move(int sx, int sy, int dx, int dy) {
    Move m = factory.createMove();
    m.setSource(place(sx, sy));
    m.setDestination(place(dx, dy));
    return m;
  }

  private JesonMor newEmptyGame(int size) {
    RandomPlayer p1 = factory.createRandomPlayer();
    p1.setName("Alice");
    p1.setColor(Color.RED);
    RandomPlayer p2 = factory.createRandomPlayer();
    p2.setName("Bob");
    p2.setColor(Color.BLUE);
    Configuration config = factory.createConfiguration();
    BasicEList<Player> players = new BasicEList<>();
    players.add(p1);
    players.add(p2);
    config.InitConfiguration(size, players, 0);
    JesonMor game = factory.createJesonMor();
    game.setConfiguration(config);
    game.setBoard(config.getInitialBoard());
    game.setCurrentPlayer(p1);
    return game;
  }

  @Test
  void nextMoveRepromptsAfterMalformedInputAndReturnsLegalMove() {
    InputStream oldIn = System.in;
    PrintStream oldOut = System.out;
    try {
      System.setIn(new ByteArrayInputStream("not-a-move\na1->c2\n".getBytes()));
      System.setOut(new PrintStream(new ByteArrayOutputStream()));

      ConsolePlayer player = factory.createConsolePlayer();
      player.setName("Alice");
      player.setColor(Color.RED);
      JesonMor game = newEmptyGame(5);

      BasicEList<Move> availableMoves = new BasicEList<>();
      availableMoves.add(move(0, 0, 2, 1));
      availableMoves.add(move(0, 0, 1, 2));

      Move chosen = player.nextMove(game, availableMoves);

      assertNotNull(chosen);
      assertEquals(0, chosen.getSource().getX());
      assertEquals(0, chosen.getSource().getY());
      assertEquals(2, chosen.getDestination().getX());
      assertEquals(1, chosen.getDestination().getY());
    } finally {
      System.setIn(oldIn);
      System.setOut(oldOut);
    }
  }

  @Test
  void nextMoveReturnsFirstLegalMoveImmediately() {
    InputStream oldIn = System.in;
    PrintStream oldOut = System.out;
    try {
      System.setIn(new ByteArrayInputStream("a1->b3\n".getBytes()));
      System.setOut(new PrintStream(new ByteArrayOutputStream()));

      ConsolePlayer player = factory.createConsolePlayer();
      player.setName("Alice");
      player.setColor(Color.RED);
      JesonMor game = newEmptyGame(5);

      BasicEList<Move> availableMoves = new BasicEList<>();
      availableMoves.add(move(0, 0, 1, 2));
      availableMoves.add(move(0, 0, 2, 1));

      Move chosen = player.nextMove(game, availableMoves);

      assertEquals(0, chosen.getSource().getX());
      assertEquals(0, chosen.getSource().getY());
      assertEquals(1, chosen.getDestination().getX());
      assertEquals(2, chosen.getDestination().getY());
    } finally {
      System.setIn(oldIn);
      System.setOut(oldOut);
    }
  }
}
