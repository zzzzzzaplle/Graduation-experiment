package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ArcherCaptureProtectionScenarioTest {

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
    game = newGame(configuration);
  }

  private JesonMor newGame(Configuration config) {
    JesonMor g = factory.createJesonMor();
    g.setConfiguration(config);
    g.setBoard(copyBoard(config.getInitialBoard(), config.getSize()));
    g.setCurrentPlayer(config.getPlayers().get(0));
    return g;
  }

  private Piece[][] copyBoard(Piece[][] source, int size) {
    Piece[][] copy = new Piece[size][];
    for (int x = 0; x < size; x++) {
      copy[x] = Arrays.copyOf(source[x], size);
    }
    return copy;
  }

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

  private boolean containsMove(EList<Move> moves, int sx, int sy, int dx, int dy) {
    for (Move m : moves) {
      if (m.getSource().getX() == sx && m.getSource().getY() == sy
          && m.getDestination().getX() == dx && m.getDestination().getY() == dy) {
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
  void archerAvailableMovesOnOpenBoard() {
    Archer archer = factory.createArcher();
    archer.setPlayer(p1);
    configuration.addInitialPiece(archer, 0, 0);
    game = newGame(configuration);

    EList<Move> moves = archer.getAvailableMoves(game, place(0, 0));

    assertEquals(8, moves.size());
    assertTrue(containsMove(moves, 0, 0, 4, 0));
    assertTrue(containsMove(moves, 0, 0, 0, 4));
    assertTrue(containsMove(moves, 0, 0, 2, 0));
    assertFalse(containsMove(moves, 0, 0, 1, 1));
  }

  @Test
  void archerUsesSingleScreenToCaptureBeyondBlocker() {
    Archer archer = factory.createArcher();
    archer.setPlayer(p1);
    configuration.addInitialPiece(archer, 0, 0);
    Knight screen = factory.createKnight();
    screen.setPlayer(p1);
    configuration.addInitialPiece(screen, 1, 0);
    Archer enemy = factory.createArcher();
    enemy.setPlayer(p2);
    configuration.addInitialPiece(enemy, 3, 0);
    game = newGame(configuration);

    EList<Move> moves = archer.getAvailableMoves(game, place(0, 0));

    assertEquals(5, moves.size());
    assertTrue(containsMove(moves, 0, 0, 3, 0));
    assertTrue(containsMove(moves, 0, 0, 0, 4));
    assertFalse(containsMove(moves, 0, 0, 1, 0));
    assertFalse(containsMove(moves, 0, 0, 2, 0));
  }

  @Test
  void protectionPhaseBlocksCaptureThenAllowsAfterThreshold() {
    configuration.setNumMovesProtection(2);
    Archer archer = factory.createArcher();
    archer.setPlayer(p1);
    configuration.addInitialPiece(archer, 0, 0);
    Knight screen = factory.createKnight();
    screen.setPlayer(p1);
    configuration.addInitialPiece(screen, 1, 0);
    Archer enemy = factory.createArcher();
    enemy.setPlayer(p2);
    configuration.addInitialPiece(enemy, 3, 0);
    game = newGame(configuration);
    game.setNumMoves(0);

    EList<Move> protectedMoves = archer.getAvailableMoves(game, place(0, 0));
    assertEquals(4, protectedMoves.size());
    assertFalse(containsMove(protectedMoves, 0, 0, 3, 0));

    game.setNumMoves(2);
    EList<Move> unprotectedMoves = archer.getAvailableMoves(game, place(0, 0));
    assertEquals(5, unprotectedMoves.size());
    assertTrue(containsMove(unprotectedMoves, 0, 0, 3, 0));
  }

  @Test
  void archerCaptureRemovesOpponentPieceAndYieldsWin() {
    configuration.setNumMovesProtection(1);
    Archer archer = factory.createArcher();
    archer.setPlayer(p1);
    configuration.addInitialPiece(archer, 0, 0);
    Knight screen = factory.createKnight();
    screen.setPlayer(p1);
    configuration.addInitialPiece(screen, 1, 0);
    Archer enemy = factory.createArcher();
    enemy.setPlayer(p2);
    configuration.addInitialPiece(enemy, 3, 0);
    game = newGame(configuration);
    game.setNumMoves(1);

    Move capture = move(0, 0, 3, 0);
    runSilently(() -> game.movePiece(capture));

    assertNull(game.getPiece(0, 0));
    assertSame(archer, game.getPiece(3, 0));
    assertSame(screen, game.getPiece(1, 0));
    assertEquals(2, game.getNumMoves());
    assertEquals(3, p1.getScore());
    assertSame(p1, game.getWinner(p1, archer, capture));
  }
}
