package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class ProtectionPhaseAndWinEvaluationTest
{
  private Move move(int sx, int sy, int dx, int dy)
  {
    Place source = Pa20Factory.eINSTANCE.createPlace();
    source.setX(sx);
    source.setY(sy);
    Place destination = Pa20Factory.eINSTANCE.createPlace();
    destination.setX(dx);
    destination.setY(dy);
    Move move = Pa20Factory.eINSTANCE.createMove();
    move.setSource(source);
    move.setDestination(destination);
    return move;
  }

  private EList<Player> twoPlayers(Player p1, Player p2)
  {
    EList<Player> players = new BasicEList<Player>();
    players.add(p1);
    players.add(p2);
    return players;
  }

  private JesonMor newGame(Configuration config, Player currentPlayer)
  {
    JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
    game.setConfiguration(config);
    game.setCurrentPlayer(currentPlayer);
    return game;
  }

  @Test
  void protectionRuleBlocksCapturesAndAllowsQuietMoves()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");
    Configuration config = Pa20Factory.eINSTANCE.createConfiguration();
    config.InitConfiguration(5, twoPlayers(p1, p2), 2);
    JesonMor game = newGame(config, p1);

    Archer a1 = Pa20Factory.eINSTANCE.createArcher();
    a1.setPlayer(p1);
    Archer a2 = Pa20Factory.eINSTANCE.createArcher();
    a2.setPlayer(p2);
    Knight screen = Pa20Factory.eINSTANCE.createKnight();
    screen.setPlayer(p1);
    Piece[][] board = new Piece[5][5];
    board[0][0] = a1;
    board[1][0] = screen;
    board[2][0] = a2;
    game.setBoard(board);

    FirstNMovesProtectionRule rule = Pa20Factory.eINSTANCE.createFirstNMovesProtectionRule();
    rule.setNumProtectedMoves(2);

    Move capture = move(0, 0, 2, 0);
    Move quiet = move(0, 0, 0, 1);

    game.setNumMoves(0);
    assertFalse(rule.validate(game, capture));
    assertTrue(rule.validate(game, quiet));

    game.setNumMoves(1);
    assertFalse(rule.validate(game, capture));

    game.setNumMoves(2);
    assertTrue(rule.validate(game, capture));
  }

  @Test
  void winnerIsSuppressedDuringProtectionForCentralSquareExit()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");
    Configuration config = Pa20Factory.eINSTANCE.createConfiguration();
    config.InitConfiguration(5, twoPlayers(p1, p2), 2);
    JesonMor game = newGame(config, p1);

    Knight p1Knight = Pa20Factory.eINSTANCE.createKnight();
    p1Knight.setPlayer(p1);
    Knight p2Knight = Pa20Factory.eINSTANCE.createKnight();
    p2Knight.setPlayer(p2);
    Piece[][] board = new Piece[5][5];
    board[2][2] = p1Knight;
    board[0][0] = p2Knight;
    game.setBoard(board);

    Move offCenter = move(2, 2, 3, 4);

    game.setNumMoves(1);
    assertNull(game.getWinner(p1, p1Knight, offCenter));

    game.setNumMoves(2);
    assertSame(p1, game.getWinner(p1, p1Knight, offCenter));
  }

  @Test
  void winnerWhenOpponentPiecesAreEliminatedAfterProtection()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");
    Configuration config = Pa20Factory.eINSTANCE.createConfiguration();
    config.InitConfiguration(5, twoPlayers(p1, p2), 2);
    JesonMor game = newGame(config, p1);

    Knight p1Knight = Pa20Factory.eINSTANCE.createKnight();
    p1Knight.setPlayer(p1);
    Piece[][] board = new Piece[5][5];
    board[0][0] = p1Knight;
    game.setBoard(board);

    Move nonCentralMove = move(0, 0, 2, 1);

    game.setNumMoves(1);
    assertNull(game.getWinner(p1, p1Knight, nonCentralMove));

    game.setNumMoves(2);
    assertSame(p1, game.getWinner(p1, p1Knight, nonCentralMove));
  }
}
