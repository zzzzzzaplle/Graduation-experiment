package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.BasicEList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RandomPlayerTest
{
  private ConsolePlayer p1;
  private ConsolePlayer p2;
  private JesonMor game;
  private RandomPlayer player;

  @BeforeEach
  void setUp()
  {
    p1 = TestSupport.player("Alice", Color.BLACK);
    p2 = TestSupport.player("Bob", Color.RED);
    game = TestSupport.game(5, 0, p1, p2);
    player = TestSupport.F.createRandomPlayer();
    player.setName("Rand");
    player.setColor(Color.BLUE);
  }

  @Test
  void returnsTheOnlyAvailableMove()
  {
    Move only = TestSupport.move(0, 0, 1, 1);
    BasicEList<Move> available = TestSupport.moveList(only);

    Move result = player.nextMove(game, available);

    assertNotNull(result);
    assertSame(only, result);
  }

  @Test
  void returnsAnElementOfAvailableMoves()
  {
    Move m1 = TestSupport.move(0, 0, 1, 1);
    Move m2 = TestSupport.move(2, 2, 2, 3);
    Move m3 = TestSupport.move(1, 1, 3, 2);
    BasicEList<Move> available = TestSupport.moveList(m1, m2, m3);

    for (int i = 0; i < 100; i++)
    {
      Move result = player.nextMove(game, available);
      assertNotNull(result);
      assertTrue(available.contains(result));
    }
  }

  @Test
  void nextMoveDoesNotChangeGameState()
  {
    Move m1 = TestSupport.move(0, 0, 1, 1);
    Move m2 = TestSupport.move(2, 2, 2, 3);
    BasicEList<Move> available = TestSupport.moveList(m1, m2);
    int movesBefore = game.getNumMoves();
    Piece[][] before = TestSupport.copyBoard(game.getBoard(), 5);

    player.nextMove(game, available);

    assertTrue(movesBefore == game.getNumMoves());
    for (int x = 0; x < 5; x++)
    {
      for (int y = 0; y < 5; y++)
      {
        assertTrue(before[x][y] == game.getPiece(x, y));
      }
    }
  }
}
