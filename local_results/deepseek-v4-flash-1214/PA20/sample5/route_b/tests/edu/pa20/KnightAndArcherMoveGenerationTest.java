package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class KnightAndArcherMoveGenerationTest
{
  private Place place(int x, int y)
  {
    Place place = Pa20Factory.eINSTANCE.createPlace();
    place.setX(x);
    place.setY(y);
    return place;
  }

  private EList<Player> twoPlayers(Player p1, Player p2)
  {
    EList<Player> players = new BasicEList<Player>();
    players.add(p1);
    players.add(p2);
    return players;
  }

  private JesonMor newGame(int size, Player p1, Player p2)
  {
    Configuration config = Pa20Factory.eINSTANCE.createConfiguration();
    config.InitConfiguration(size, twoPlayers(p1, p2), 0);
    JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
    game.setConfiguration(config);
    game.setCurrentPlayer(p1);
    return game;
  }

  private boolean hasMove(EList<Move> moves, int sx, int sy, int dx, int dy)
  {
    for (Move move : moves)
    {
      if (move.getSource() != null && move.getDestination() != null
          && move.getSource().getX() == sx && move.getSource().getY() == sy
          && move.getDestination().getX() == dx && move.getDestination().getY() == dy)
      {
        return true;
      }
    }
    return false;
  }

  @Test
  void knightMovesRespectLShapeBlockingAndVacantRule()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");
    JesonMor game = newGame(5, p1, p2);

    Knight knight = Pa20Factory.eINSTANCE.createKnight();
    knight.setPlayer(p1);
    Knight blocker = Pa20Factory.eINSTANCE.createKnight();
    blocker.setPlayer(p2);
    knight.setPlayer(p1);
    Archer friendly = Pa20Factory.eINSTANCE.createArcher();
    friendly.setPlayer(p1);

    Piece[][] board = new Piece[5][5];
    board[2][2] = knight;
    board[3][2] = blocker;
    board[0][3] = friendly;
    game.setBoard(board);

    EList<Move> moves = knight.getAvailableMoves(game, place(2, 2));

    assertEquals(5, moves.size());
    assertTrue(hasMove(moves, 2, 2, 0, 1));
    assertTrue(hasMove(moves, 2, 2, 3, 4));
    assertTrue(hasMove(moves, 2, 2, 1, 4));
    assertTrue(hasMove(moves, 2, 2, 3, 0));
    assertTrue(hasMove(moves, 2, 2, 1, 0));
    assertFalse(hasMove(moves, 2, 2, 4, 3));
    assertFalse(hasMove(moves, 2, 2, 4, 1));
    assertFalse(hasMove(moves, 2, 2, 0, 3));
    for (Move move : moves)
    {
      assertEquals(2, move.getSource().getX());
      assertEquals(2, move.getSource().getY());
    }
  }

  @Test
  void knightVerticalLegCanBeBlocked()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");
    JesonMor game = newGame(5, p1, p2);

    Knight knight = Pa20Factory.eINSTANCE.createKnight();
    knight.setPlayer(p1);
    Archer blocker = Pa20Factory.eINSTANCE.createArcher();
    blocker.setPlayer(p2);

    Piece[][] board = new Piece[5][5];
    board[2][2] = knight;
    board[2][3] = blocker;
    game.setBoard(board);

    EList<Move> moves = knight.getAvailableMoves(game, place(2, 2));

    assertEquals(6, moves.size());
    assertFalse(hasMove(moves, 2, 2, 3, 4));
    assertFalse(hasMove(moves, 2, 2, 1, 4));
    assertTrue(hasMove(moves, 2, 2, 4, 3));
    assertTrue(hasMove(moves, 2, 2, 4, 1));
    assertTrue(hasMove(moves, 2, 2, 0, 3));
    assertTrue(hasMove(moves, 2, 2, 0, 1));
    assertTrue(hasMove(moves, 2, 2, 3, 0));
    assertTrue(hasMove(moves, 2, 2, 1, 0));
  }

  @Test
  void archerMovesOrthogonallyWithClearPath()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");
    JesonMor game = newGame(5, p1, p2);

    Archer archer = Pa20Factory.eINSTANCE.createArcher();
    archer.setPlayer(p1);
    Piece[][] board = new Piece[5][5];
    board[0][0] = archer;
    game.setBoard(board);

    EList<Move> moves = archer.getAvailableMoves(game, place(0, 0));

    assertEquals(8, moves.size());
    assertTrue(hasMove(moves, 0, 0, 1, 0));
    assertTrue(hasMove(moves, 0, 0, 2, 0));
    assertTrue(hasMove(moves, 0, 0, 3, 0));
    assertTrue(hasMove(moves, 0, 0, 4, 0));
    assertTrue(hasMove(moves, 0, 0, 0, 1));
    assertTrue(hasMove(moves, 0, 0, 0, 2));
    assertTrue(hasMove(moves, 0, 0, 0, 3));
    assertTrue(hasMove(moves, 0, 0, 0, 4));
  }

  @Test
  void archerUsesSingleScreenForCaptureAndIsBlockedFromQuietMoves()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");
    JesonMor game = newGame(5, p1, p2);

    Archer archer = Pa20Factory.eINSTANCE.createArcher();
    archer.setPlayer(p1);
    Knight screen = Pa20Factory.eINSTANCE.createKnight();
    screen.setPlayer(p1);
    Archer enemy = Pa20Factory.eINSTANCE.createArcher();
    enemy.setPlayer(p2);

    Piece[][] board = new Piece[5][5];
    board[0][0] = archer;
    board[1][0] = screen;
    board[3][0] = enemy;
    game.setBoard(board);

    EList<Move> moves = archer.getAvailableMoves(game, place(0, 0));

    assertEquals(5, moves.size());
    assertTrue(hasMove(moves, 0, 0, 3, 0));
    assertTrue(hasMove(moves, 0, 0, 0, 1));
    assertTrue(hasMove(moves, 0, 0, 0, 2));
    assertTrue(hasMove(moves, 0, 0, 0, 3));
    assertTrue(hasMove(moves, 0, 0, 0, 4));
    assertFalse(hasMove(moves, 0, 0, 1, 0));
    assertFalse(hasMove(moves, 0, 0, 2, 0));
    assertFalse(hasMove(moves, 0, 0, 4, 0));
  }

  @Test
  void gameAggregatesMovesOfAllOwnedPiecesOnly()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");
    JesonMor game = newGame(5, p1, p2);

    Knight p1Knight = Pa20Factory.eINSTANCE.createKnight();
    p1Knight.setPlayer(p1);
    Archer p1Archer = Pa20Factory.eINSTANCE.createArcher();
    p1Archer.setPlayer(p1);
    Knight p2Knight = Pa20Factory.eINSTANCE.createKnight();
    p2Knight.setPlayer(p2);

    Piece[][] board = new Piece[5][5];
    board[0][0] = p1Knight;
    board[4][4] = p1Archer;
    board[2][2] = p2Knight;
    game.setBoard(board);

    EList<Move> moves = game.getAvailableMoves(p1);

    assertEquals(10, moves.size());
    assertTrue(hasMove(moves, 0, 0, 2, 1));
    assertTrue(hasMove(moves, 0, 0, 1, 2));
    assertTrue(hasMove(moves, 4, 4, 0, 4));
    assertTrue(hasMove(moves, 4, 4, 4, 0));
    for (Move move : moves)
    {
      assertFalse(move.getSource().getX() == 2 && move.getSource().getY() == 2);
    }
  }
}
