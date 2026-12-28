package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class MoveExecutionAndScoringTest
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

  @Test
  void movePieceUpdatesBoardCounterAndCapture()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");
    EList<Player> players = new BasicEList<Player>();
    players.add(p1);
    players.add(p2);

    Configuration config = Pa20Factory.eINSTANCE.createConfiguration();
    config.InitConfiguration(5, players, 2);
    JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
    game.setConfiguration(config);
    game.setCurrentPlayer(p1);

    Knight knight = Pa20Factory.eINSTANCE.createKnight();
    knight.setPlayer(p1);
    Archer target = Pa20Factory.eINSTANCE.createArcher();
    target.setPlayer(p2);
    Piece[][] board = new Piece[5][5];
    board[0][0] = knight;
    board[2][1] = target;
    game.setBoard(board);
    game.setNumMoves(0);

    game.movePiece(move(0, 0, 2, 1));

    assertNull(game.getPiece(0, 0));
    assertSame(knight, game.getPiece(2, 1));
    assertEquals(1, game.getNumMoves());
  }

  @Test
  void updateScoreAddsManhattanDistancePerMove()
  {
    RandomPlayer p1 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p1.setName("P1");
    RandomPlayer p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
    p2.setName("P2");
    EList<Player> players = new BasicEList<Player>();
    players.add(p1);
    players.add(p2);

    Configuration config = Pa20Factory.eINSTANCE.createConfiguration();
    config.InitConfiguration(5, players, 2);
    JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
    game.setConfiguration(config);
    game.setCurrentPlayer(p1);

    Knight knight = Pa20Factory.eINSTANCE.createKnight();
    knight.setPlayer(p1);
    Piece[][] board = new Piece[5][5];
    board[0][0] = knight;
    game.setBoard(board);
    game.setNumMoves(0);

    Move diagonal = move(0, 0, 2, 1);
    game.updateScore(p1, knight, diagonal);
    assertEquals(3, p1.getScore());
    assertEquals(0, p2.getScore());

    game.updateScore(p1, knight, diagonal);
    assertEquals(6, p1.getScore());

    Move horizontal = move(0, 0, 3, 0);
    game.updateScore(p1, knight, horizontal);
    assertEquals(9, p1.getScore());
    assertEquals(0, p2.getScore());
    assertEquals(0, game.getNumMoves());
  }
}
