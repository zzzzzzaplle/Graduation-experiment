package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class RuleValidationTest {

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
    game = factory.createJesonMor();
    game.setConfiguration(configuration);
    game.setBoard(configuration.getInitialBoard());
    game.setCurrentPlayer(p1);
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

  private Piece putPiece(Player owner, int x, int y) {
    Archer piece = factory.createArcher();
    piece.setPlayer(owner);
    game.getBoard()[x][y] = piece;
    return piece;
  }

  private Piece putKnight(Player owner, int x, int y) {
    Knight piece = factory.createKnight();
    piece.setPlayer(owner);
    game.getBoard()[x][y] = piece;
    return piece;
  }

  @Test
  void pieceLabels() {
    assertEquals('K', factory.createKnight().getLabel());
    assertEquals('A', factory.createArcher().getLabel());
  }

  @Test
  void nilMoveRuleRejectsIdentityMove() {
    NilMoveRule rule = factory.createNilMoveRule();
    assertTrue(rule.validate(game, move(1, 1, 2, 1)));
    assertFalse(rule.validate(game, move(1, 1, 1, 1)));
  }

  @Test
  void outOfBoundaryRuleChecksBothEndpoints() {
    OutOfBoundaryRule rule = factory.createOutOfBoundaryRule();
    assertTrue(rule.validate(game, move(0, 0, 4, 4)));
    assertFalse(rule.validate(game, move(-1, 0, 1, 0)));
    assertFalse(rule.validate(game, move(0, 0, 5, 0)));
    assertFalse(rule.validate(game, move(0, 0, 0, -1)));
    assertFalse(rule.validate(game, move(0, 0, 1, 5)));
  }

  @Test
  void occupiedRuleRequiresPieceOnSourceSquare() {
    OccupiedRule rule = factory.createOccupiedRule();
    assertFalse(rule.validate(game, move(1, 1, 2, 2)));
    putPiece(p1, 1, 1);
    assertTrue(rule.validate(game, move(1, 1, 2, 2)));
  }

  @Test
  void vacantRuleRequiresEmptyDestinationSquare() {
    VacantRule rule = factory.createVacantRule();
    assertTrue(rule.validate(game, move(0, 0, 2, 2)));
    putPiece(p2, 2, 2);
    assertFalse(rule.validate(game, move(0, 0, 2, 2)));
  }

  @Test
  void knightMoveRuleValidatesLShape() {
    KnightMoveRule rule = factory.createKnightMoveRule();
    putKnight(p1, 1, 1);
    assertTrue(rule.validate(game, move(1, 1, 3, 2)));
    assertTrue(rule.validate(game, move(1, 1, 2, 3)));
    assertFalse(rule.validate(game, move(1, 1, 2, 2)));
    assertFalse(rule.validate(game, move(1, 1, 3, 1)));
    assertFalse(rule.validate(game, null));
  }

  @Test
  void knightBlockRuleRejectsBlockedLegAndInvalidShape() {
    KnightBlockRule rule = factory.createKnightBlockRule();
    putKnight(p1, 1, 1);
    assertTrue(rule.validate(game, move(1, 1, 3, 2)));
    assertTrue(rule.validate(game, move(1, 1, 2, 3)));
    assertFalse(rule.validate(game, move(1, 1, 2, 2)));
  }

  @Test
  void knightBlockRuleDetectsHorizontalAndVerticalBlockers() {
    KnightBlockRule rule = factory.createKnightBlockRule();
    putKnight(p1, 1, 1);
    putPiece(p2, 2, 1);
    assertFalse(rule.validate(game, move(1, 1, 3, 2)));
    assertFalse(rule.validate(game, move(1, 1, 3, 0)));

    putPiece(p2, 1, 2);
    assertFalse(rule.validate(game, move(1, 1, 2, 3)));
    assertFalse(rule.validate(game, move(1, 1, 0, 3)));
  }

  @Test
  void firstNMovesProtectionRuleBlocksOnlyCapturesDuringProtection() {
    FirstNMovesProtectionRule rule = factory.createFirstNMovesProtectionRule();
    rule.setNumProtectedMoves(2);
    configuration.setNumMovesProtection(2);
    putPiece(p1, 0, 0);
    putPiece(p2, 2, 0);

    game.setNumMoves(0);
    assertFalse(rule.validate(game, move(0, 0, 2, 0)));
    assertTrue(rule.validate(game, move(0, 0, 1, 0)));

    game.setNumMoves(1);
    assertFalse(rule.validate(game, move(0, 0, 2, 0)));

    game.setNumMoves(2);
    assertTrue(rule.validate(game, move(0, 0, 2, 0)));
  }

  @Test
  void archerMoveRuleNonCapturingRequiresClearOrthogonalPath() {
    ArcherMoveRule rule = factory.createArcherMoveRule();
    putPiece(p1, 0, 0);
    assertTrue(rule.validate(game, move(0, 0, 4, 0)));
    assertTrue(rule.validate(game, move(0, 0, 0, 3)));
    assertFalse(rule.validate(game, move(0, 0, 2, 2)));

    putPiece(p1, 0, 1);
    assertFalse(rule.validate(game, move(0, 0, 0, 3)));
    assertFalse(rule.validate(game, move(0, 3, 0, 0)));
  }

  @Test
  void archerMoveRuleCaptureRequiresExactlyOneScreen() {
    ArcherMoveRule rule = factory.createArcherMoveRule();
    putPiece(p1, 0, 0);
    putPiece(p1, 0, 1);
    putPiece(p2, 0, 3);

    assertTrue(rule.validate(game, move(0, 0, 0, 3)));

    putPiece(p2, 0, 2);
    assertFalse(rule.validate(game, move(0, 0, 0, 3)));
  }
}
