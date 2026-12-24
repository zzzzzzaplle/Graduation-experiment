package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.function.Supplier;

import org.eclipse.emf.common.util.BasicEList;
import org.junit.jupiter.api.Test;

public class TurnFlowAndDeadlockTest {

  private final Pa20Factory factory = Pa20Factory.eINSTANCE;

  private Piece[][] copyBoard(Piece[][] source, int size) {
    Piece[][] copy = new Piece[size][];
    for (int x = 0; x < size; x++) {
      copy[x] = Arrays.copyOf(source[x], size);
    }
    return copy;
  }

  private Configuration configWithPlayers(int size, int protection, Player p1, Player p2) {
    Configuration config = factory.createConfiguration();
    BasicEList<Player> players = new BasicEList<>();
    players.add(p1);
    players.add(p2);
    config.InitConfiguration(size, players, protection);
    return config;
  }

  private <T> T runSilently(Supplier<T> action) {
    PrintStream oldOut = System.out;
    try {
      System.setOut(new PrintStream(new ByteArrayOutputStream()));
      return action.get();
    } finally {
      System.setOut(oldOut);
    }
  }

  @Test
  void startDeadlockReturnsHigherScoringPlayer() {
    RandomPlayer p1 = factory.createRandomPlayer();
    p1.setName("Alice");
    p1.setColor(Color.RED);
    p1.setScore(1);
    RandomPlayer p2 = factory.createRandomPlayer();
    p2.setName("Bob");
    p2.setColor(Color.BLUE);
    p2.setScore(7);

    Configuration config = configWithPlayers(3, 0, p1, p2);
    Knight p2Knight = factory.createKnight();
    p2Knight.setPlayer(p2);
    config.addInitialPiece(p2Knight, 0, 0);

    JesonMor game = factory.createJesonMor();
    game.setConfiguration(config);
    game.setBoard(copyBoard(config.getInitialBoard(), 3));
    game.setCurrentPlayer(p1);

    Player winner = runSilently(() -> game.start());

    assertSame(p2, winner);
  }

  @Test
  void startDeadlockTieReturnsCurrentPlayer() {
    RandomPlayer p1 = factory.createRandomPlayer();
    p1.setName("Alice");
    p1.setColor(Color.RED);
    p1.setScore(3);
    RandomPlayer p2 = factory.createRandomPlayer();
    p2.setName("Bob");
    p2.setColor(Color.BLUE);
    p2.setScore(3);

    Configuration config = configWithPlayers(3, 0, p1, p2);
    Knight p2Knight = factory.createKnight();
    p2Knight.setPlayer(p2);
    config.addInitialPiece(p2Knight, 0, 0);

    JesonMor game = factory.createJesonMor();
    game.setConfiguration(config);
    game.setBoard(copyBoard(config.getInitialBoard(), 3));
    game.setCurrentPlayer(p1);

    Player winner = runSilently(() -> game.start());

    assertSame(p1, winner);
  }

  @Test
  void startWithConsolePlayerExecutesWinningKnightMoveOffCenter() {
    InputStream oldIn = System.in;
    PrintStream oldOut = System.out;
    try {
      System.setIn(new ByteArrayInputStream("c3->e4\n".getBytes()));
      System.setOut(new PrintStream(new ByteArrayOutputStream()));

      ConsolePlayer p1 = factory.createConsolePlayer();
      p1.setName("Alice");
      p1.setColor(Color.RED);
      RandomPlayer p2 = factory.createRandomPlayer();
      p2.setName("Bob");
      p2.setColor(Color.BLUE);

      Configuration config = configWithPlayers(5, 0, p1, p2);
      Knight p1Knight = factory.createKnight();
      p1Knight.setPlayer(p1);
      config.getInitialBoard()[2][2] = p1Knight;
      Knight p2Knight = factory.createKnight();
      p2Knight.setPlayer(p2);
      config.addInitialPiece(p2Knight, 0, 0);

      JesonMor game = factory.createJesonMor();
      game.setConfiguration(config);
      game.setBoard(copyBoard(config.getInitialBoard(), 5));
      game.setCurrentPlayer(p1);

      Player winner = game.start();

      assertSame(p1, winner);
      assertNull(game.getPiece(2, 2));
      assertSame(p1Knight, game.getPiece(4, 3));
      assertEquals(1, game.getNumMoves());
      assertEquals(3, p1.getScore());
    } finally {
      System.setIn(oldIn);
      System.setOut(oldOut);
    }
  }
}
