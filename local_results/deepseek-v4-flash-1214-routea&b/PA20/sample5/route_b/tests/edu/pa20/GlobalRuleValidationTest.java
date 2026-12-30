package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class GlobalRuleValidationTest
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

  private EList<Player> twoPlayers(Player p1, Player p2)
  {
    EList<Player> players = new BasicEList<Player>();
    players.add(p1);
    players.add(p2);
    return players;
  }

  private JesonMor newGame(Player p1, Player p2)
  {
    Configuration config = Pa20Factory.eINSTANCE.createConfiguration();
    config.InitConfiguration(5, twoPlayers(p1, p2), 2);
    JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
    game.setConfiguration(config);
    game.setCurrentPlayer(p1);
    game.setNumMoves(0);
    return game;
  }

  @Test
  void nilMoveRuleRejectsOnlySameSquare()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");
    JesonMor game = newGame(p1, p2);

    NilMoveRule rule = Pa20Factory.eINSTANCE.createNilMoveRule();
    assertFalse(rule.validate(game, move(1, 1, 1, 1)));
    assertTrue(rule.validate(game, move(1, 1, 2, 1)));
  }

  @Test
  void outOfBoundaryRuleRequiresBothEndpointsInsideBoard()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");
    JesonMor game = newGame(p1, p2);

    OutOfBoundaryRule rule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();
    assertTrue(rule.validate(game, move(0, 0, 4, 4)));
    assertFalse(rule.validate(game, move(0, 0, 5, 0)));
    assertFalse(rule.validate(game, move(0, 0, 0, 5)));
    assertFalse(rule.validate(game, move(-1, 0, 0, 0)));
    assertFalse(rule.validate(game, move(0, 0, 0, -1)));
  }

  @Test
  void occupiedRuleChecksSourceSquare()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");
    JesonMor game = newGame(p1, p2);

    Knight knight = Pa20Factory.eINSTANCE.createKnight();
    knight.setPlayer(p1);
    Piece[][] board = new Piece[5][5];
    board[1][1] = knight;
    game.setBoard(board);

    OccupiedRule rule = Pa20Factory.eINSTANCE.createOccupiedRule();
    assertFalse(rule.validate(game, move(0, 0, 1, 1)));
    assertTrue(rule.validate(game, move(1, 1, 0, 0)));
  }

  @Test
  void vacantRuleRejectsFriendlyDestinationAndAllowsVacantOrOpponent()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");
    JesonMor game = newGame(p1, p2);

    Knight p1Source = Pa20Factory.eINSTANCE.createKnight();
    p1Source.setPlayer(p1);
    Archer p1Friendly = Pa20Factory.eINSTANCE.createArcher();
    p1Friendly.setPlayer(p1);
    Knight p2Opponent = Pa20Factory.eINSTANCE.createKnight();
    p2Opponent.setPlayer(p2);

    Piece[][] board = new Piece[5][5];
    board[1][1] = p1Source;
    board[2][1] = p1Friendly;
    board[3][1] = p2Opponent;
    game.setBoard(board);

    VacantRule rule = Pa20Factory.eINSTANCE.createVacantRule();
    assertFalse(rule.validate(game, move(1, 1, 2, 1)));
    assertTrue(rule.validate(game, move(1, 1, 0, 0)));
    assertTrue(rule.validate(game, move(1, 1, 3, 1)));
  }

  @Test
  void knightMoveRuleAcceptsOnlyLShapedDisplacements()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");
    JesonMor game = newGame(p1, p2);

    KnightMoveRule rule = Pa20Factory.eINSTANCE.createKnightMoveRule();
    assertTrue(rule.validate(game, move(1, 1, 3, 2)));
    assertTrue(rule.validate(game, move(1, 1, 2, 3)));
    assertFalse(rule.validate(game, move(1, 1, 2, 1)));
    assertFalse(rule.validate(game, move(1, 1, 3, 3)));
    assertFalse(rule.validate(game, move(1, 1, 1, 1)));
  }

  @Test
  void knightBlockRuleRejectsOccupiedAdjacentLeg()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");
    JesonMor game = newGame(p1, p2);

    Knight knight = Pa20Factory.eINSTANCE.createKnight();
    knight.setPlayer(p1);
    Archer blocker = Pa20Factory.eINSTANCE.createArcher();
    blocker.setPlayer(p2);
    Piece[][] board = new Piece[5][5];
    board[1][1] = knight;
    board[2][1] = blocker;
    game.setBoard(board);

    KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();
    assertFalse(rule.validate(game, move(1, 1, 3, 2)));
    assertFalse(rule.validate(game, move(1, 1, 3, 0)));
    assertTrue(rule.validate(game, move(1, 1, 2, 3)));
    assertTrue(rule.validate(game, move(1, 1, 0, 3)));
    assertFalse(rule.validate(game, move(1, 1, 2, 1)));
  }

  @Test
  void archerMoveRuleValidatesOrthogonalPathAndScreenCount()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");
    JesonMor game = newGame(p1, p2);

    Archer archer = Pa20Factory.eINSTANCE.createArcher();
    archer.setPlayer(p1);
    Piece[][] board = new Piece[5][5];
    board[0][0] = archer;
    game.setBoard(board);

    ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();
    assertTrue(rule.validate(game, move(0, 0, 2, 0)));
    assertTrue(rule.validate(game, move(0, 0, 0, 1)));
    assertFalse(rule.validate(game, move(0, 0, 2, 1)));
    assertFalse(rule.validate(game, move(0, 0, 0, 0)));

    Knight screen = Pa20Factory.eINSTANCE.createKnight();
    screen.setPlayer(p2);
    board[1][0] = screen;
    assertFalse(rule.validate(game, move(0, 0, 2, 0)));
    assertFalse(rule.validate(game, move(0, 0, 1, 0)));

    Archer destinationPiece = Pa20Factory.eINSTANCE.createArcher();
    destinationPiece.setPlayer(p2);
    board[2][0] = destinationPiece;
    assertTrue(rule.validate(game, move(0, 0, 2, 0)));

    Archer farPiece = Pa20Factory.eINSTANCE.createArcher();
    farPiece.setPlayer(p2);
    board[4][0] = farPiece;
    assertFalse(rule.validate(game, move(0, 0, 4, 0)));
  }
}
