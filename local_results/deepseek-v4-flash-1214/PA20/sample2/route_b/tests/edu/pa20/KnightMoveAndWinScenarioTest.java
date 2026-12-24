package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class KnightMoveAndWinScenarioTest {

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
  void knightAvailableMovesOnOpenBoard() {
    Knight knight = factory.createKnight();
    knight.setPlayer(p1);
    configuration.addInitialPiece(knight, 1, 1);
    game = newGame(configuration);

    EList<Move> moves = knight.getAvailableMoves(game, place(1, 1));

    assertEquals(4, moves.size());
    assertTrue(containsMove(moves, 1, 1, 3, 2));
    assertTrue(containsMove(moves, 1, 1, 3, 0));
    assertTrue(containsMove(moves, 1, 1, 2, 3));
    assertTrue(containsMove(moves, 1, 1, 0, 3));
  }

  @Test
  void knightBlockedByPieceOnLegSquare() {
    Knight knight = factory.createKnight();
    knight.setPlayer(p1);
    configuration.addInitialPiece(knight, 1, 1);
    game = newGame(configuration);

    Knight blocker = factory.createKnight();
    blocker.setPlayer(p2);
    game.getBoard()[2][1] = blocker;

    EList<Move> moves = knight.getAvailableMoves(game, place(1, 1));

    assertEquals(2, moves.size());
    assertFalse(containsMove(moves, 1, 1, 3, 2));
    assertFalse(containsMove(moves, 1, 1, 3, 0));
    assertTrue(containsMove(moves, 1, 1, 2, 3));
    assertTrue(containsMove(moves, 1, 1, 0, 3));
  }

  @Test
  void knightCannotLandOnFriendlyPieceOrCaptureDuringProtection() {
    configuration.setNumMovesProtection(2);
    Knight knight = factory.createKnight();
    knight.setPlayer(p1);
    configuration.addInitialPiece(knight, 1, 1);
    game = newGame(configuration);

    Knight friendly = factory.createKnight();
    friendly.setPlayer(p1);
    game.getBoard()[2][3] = friendly;

    EList<Move> friendlyBlocked = knight.getAvailableMoves(game, place(1, 1));
    assertEquals(3, friendlyBlocked.size());
    assertFalse(containsMove(friendlyBlocked, 1, 1, 2, 3));

    game.getBoard()[2][3] = null;
    Knight opponent = factory.createKnight();
    opponent.setPlayer(p2);
    game.getBoard()[2][3] = opponent;
    game.setNumMoves(0);

    EList<Move> protectedMoves = knight.getAvailableMoves(game, place(1, 1));
    assertEquals(3, protectedMoves.size());
    assertFalse(containsMove(protectedMoves, 1, 1, 2, 3));

    game.setNumMoves(2);
    EList<Move> captureAllowedMoves = knight.getAvailableMoves(game, place(1, 1));
    assertEquals(4, captureAllowedMoves.size());
    assertTrue(containsMove(captureAllowedMoves, 1, 1, 2, 3));
  }

  @Test
  void movePieceRelocatesPieceIncrementsMovesAndUpdatesScore() {
    Knight knight = factory.createKnight();
    knight.setPlayer(p1);
    configuration.addInitialPiece(knight, 1, 1);
    Archer opponent = factory.createArcher();
    opponent.setPlayer(p2);
    configuration.addInitialPiece(opponent, 4, 4);
    game = newGame(configuration);

    Move move = move(1, 1, 3, 2);
    runSilently(() -> game.movePiece(move));

    assertNull(game.getPiece(1, 1));
    assertSame(knight, game.getPiece(3, 2));
    assertEquals(1, game.getNumMoves());
    assertEquals(3, p1.getScore());
    assertEquals(0, p2.getScore());
  }

  @Test
  void updateScoreAddsManhattanDistance() {
    Archer piece = factory.createArcher();
    piece.setPlayer(p1);
    p1.setScore(4);

    game.updateScore(p1, piece, move(3, 2, 0, 0));

    assertEquals(9, p1.getScore());
  }

  @Test
  void getAvailableMovesAggregatesOnlyRequestedPlayersPieces() {
    Knight p1Knight = factory.createKnight();
    p1Knight.setPlayer(p1);
    configuration.addInitialPiece(p1Knight, 1, 1);
    Archer p1Archer = factory.createArcher();
    p1Archer.setPlayer(p1);
    configuration.addInitialPiece(p1Archer, 0, 0);
    Knight p2Knight = factory.createKnight();
    p2Knight.setPlayer(p2);
    configuration.addInitialPiece(p2Knight, 4, 4);
    game = newGame(configuration);

    EList<Move> p1Moves = game.getAvailableMoves(p1);
    assertEquals(12, p1Moves.size());
    assertTrue(containsMove(p1Moves, 1, 1, 3, 2));
    assertTrue(containsMove(p1Moves, 0, 0, 4, 0));
    assertTrue(containsMove(p1Moves, 0, 0, 0, 4));
    assertFalse(containsMove(p1Moves, 4, 4, 2, 3));

    EList<Move> p2Moves = game.getAvailableMoves(p2);
    assertEquals(2, p2Moves.size());
    assertTrue(containsMove(p2Moves, 4, 4, 2, 3));
    assertTrue(containsMove(p2Moves, 4, 4, 3, 2));
    assertFalse(containsMove(p2Moves, 1, 1, 3, 2));
  }

  @Test
  void getWinnerAfterKnightLeavesCenterRespectsProtectionLength() {
    configuration.setNumMovesProtection(2);
    Knight knight = factory.createKnight();
    knight.setPlayer(p1);
    game = newGame(configuration);
    game.getBoard()[4][3] = knight;
    Archer opponent = factory.createArcher();
    opponent.setPlayer(p2);
    game.getBoard()[0][0] = opponent;

    Move lastMove = move(2, 2, 4, 3);
    game.setNumMoves(1);
    assertNull(game.getWinner(p1, knight, lastMove));

    game.setNumMoves(2);
    assertSame(p1, game.getWinner(p1, knight, lastMove));
  }

  @Test
  void getWinnerWhenOpponentHasNoPiecesRemaining() {
    Archer archer = factory.createArcher();
    archer.setPlayer(p1);
    game.getBoard()[3][0] = archer;
    game.setNumMoves(1);

    assertSame(p1, game.getWinner(p1, archer, move(0, 0, 3, 0)));
  }

  @Test
  void getWinnerReturnsNullWhenNoConditionMet() {
    Archer archer = factory.createArcher();
    archer.setPlayer(p1);
    game.getBoard()[1][0] = archer;
    Archer opponent = factory.createArcher();
    opponent.setPlayer(p2);
    game.getBoard()[4][4] = opponent;
    game.setNumMoves(1);

    assertNull(game.getWinner(p1, archer, move(0, 0, 1, 0)));
  }
}
