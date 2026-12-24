package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class RandomPlayerTurnTest {

  private Pa20Factory factory;
  private RandomPlayer p1;
  private RandomPlayer p2;
  private Configuration configuration;
  private JesonMor game;

  @BeforeEach
  void setUp() {
    factory = Pa20Factory.eINSTANCE;
    p1 = factory.createRandomPlayer();
    p1.setName("Alice");
    p1.setColor(Color.RED);
    p2 = factory.createRandomPlayer();
    p2.setName("Bob");
    p2.setColor(Color.BLUE);

    configuration = factory.createConfiguration();
    BasicEList<Player> players = new BasicEList<>();
    players.add(p1);
    players.add(p2);
    configuration.InitConfiguration(5, players, 0);

    Knight p1Knight = factory.createKnight();
    p1Knight.setPlayer(p1);
    configuration.addInitialPiece(p1Knight, 1, 1);
    Archer p2Archer = factory.createArcher();
    p2Archer.setPlayer(p2);
    configuration.addInitialPiece(p2Archer, 4, 4);

    game = factory.createJesonMor();
    game.setConfiguration(configuration);
    game.setBoard(copyBoard(configuration.getInitialBoard(), 5));
    game.setCurrentPlayer(p1);
  }

  private Piece[][] copyBoard(Piece[][] source, int size) {
    Piece[][] copy = new Piece[size][];
    for (int x = 0; x < size; x++) {
      copy[x] = Arrays.copyOf(source[x], size);
    }
    return copy;
  }

  private boolean containsMove(EList<Move> moves, Move candidate) {
    for (Move m : moves) {
      if (m.getSource().getX() == candidate.getSource().getX()
          && m.getSource().getY() == candidate.getSource().getY()
          && m.getDestination().getX() == candidate.getDestination().getX()
          && m.getDestination().getY() == candidate.getDestination().getY()) {
        return true;
      }
    }
    return false;
  }

  private void runSilently(Runnable action) {
    PrintStream oldOut = System.out;
    try {
      System.setOut(new PrintStream(new ByteArrayOutputStream()));
      action.run();
    } finally {
      System.setOut(oldOut);
    }
  }

  @Test
  void nextMoveAlwaysReturnsOneOfAvailableMoves() {
    EList<Move> availableMoves = game.getAvailableMoves(p1);
    assertEquals(4, availableMoves.size());

    for (int i = 0; i < 25; i++) {
      Move chosen = p1.nextMove(game, availableMoves);
      assertNotNull(chosen);
      assertTrue(containsMove(availableMoves, chosen));
    }
  }

  @Test
  void selectedMoveCanBeExecutedAndUpdatesGameState() {
    EList<Move> availableMoves = game.getAvailableMoves(p1);
    Move chosen = p1.nextMove(game, availableMoves);
    int sx = chosen.getSource().getX();
    int sy = chosen.getSource().getY();
    int dx = chosen.getDestination().getX();
    int dy = chosen.getDestination().getY();
    int expectedScore = Math.abs(dx - sx) + Math.abs(dy - sy);

    runSilently(() -> game.movePiece(chosen));

    assertNull(game.getPiece(sx, sy));
    assertNotNull(game.getPiece(dx, dy));
    assertEquals(1, game.getNumMoves());
    assertEquals(expectedScore, p1.getScore());
  }
}
