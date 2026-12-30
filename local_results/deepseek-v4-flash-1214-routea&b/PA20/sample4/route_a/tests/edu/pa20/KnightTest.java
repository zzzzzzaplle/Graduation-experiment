package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class KnightTest
{
  private ConsolePlayer p1;
  private ConsolePlayer p2;

  @BeforeEach
  void setUp()
  {
    p1 = TestSupport.player("Alice", Color.BLACK);
    p2 = TestSupport.player("Bob", Color.RED);
  }

  @Test
  void getLabelReturnsK()
  {
    Knight knight = TestSupport.knight(p1);
    assertEquals('K', knight.getLabel());
  }

  @Test
  void centerKnightHasEightMovesOnEmptyBoard()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 2, 2);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));

    assertNotNull(moves);
    assertEquals(8, moves.size());
    int[][] expected = {
        {4, 1}, {4, 3}, {0, 1}, {0, 3},
        {3, 0}, {3, 4}, {1, 0}, {1, 4}
    };
    for (int[] d : expected)
    {
      assertTrue(TestSupport.hasMove(moves, 2, 2, d[0], d[1]),
          "Missing knight move to (" + d[0] + "," + d[1] + ")");
    }
  }

  @Test
  void cornerKnightHasOnlyTwoMoves()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 0, 0);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(0, 0));

    assertEquals(2, moves.size());
    assertTrue(TestSupport.hasMove(moves, 0, 0, 2, 1));
    assertTrue(TestSupport.hasMove(moves, 0, 0, 1, 2));
  }

  @Test
  void blockerOnHorizontalLegDisablesTwoMoves()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 2, 2);
    TestSupport.put(game, TestSupport.archer(p2), 3, 2);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(6, moves.size());
    assertFalse(TestSupport.hasMove(moves, 2, 2, 4, 1));
    assertFalse(TestSupport.hasMove(moves, 2, 2, 4, 3));
    assertTrue(TestSupport.hasMove(moves, 2, 2, 0, 1));
    assertTrue(TestSupport.hasMove(moves, 2, 2, 0, 3));
  }

  @Test
  void blockerOnVerticalLegDisablesTwoMoves()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 2, 2);
    TestSupport.put(game, TestSupport.archer(p2), 2, 3);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(6, moves.size());
    assertFalse(TestSupport.hasMove(moves, 2, 2, 1, 4));
    assertFalse(TestSupport.hasMove(moves, 2, 2, 3, 4));
    assertTrue(TestSupport.hasMove(moves, 2, 2, 4, 1));
    assertTrue(TestSupport.hasMove(moves, 2, 2, 4, 3));
  }

  @Test
  void friendlyDestinationIsNotReturned()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 2, 2);
    TestSupport.put(game, TestSupport.archer(p1), 4, 3);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(7, moves.size());
    assertFalse(TestSupport.hasMove(moves, 2, 2, 4, 3));
  }

  @Test
  void enemyDestinationIsCapturableWhenProtectionInactive()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 2, 2);
    TestSupport.put(game, TestSupport.archer(p2), 4, 3);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(8, moves.size());
    assertTrue(TestSupport.hasMove(moves, 2, 2, 4, 3));
  }

  @Test
  void enemyDestinationIsBlockedDuringProtection()
  {
    JesonMor game = TestSupport.game(5, 5, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 2, 2);
    TestSupport.put(game, TestSupport.archer(p2), 4, 3);
    game.setNumMoves(0);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(7, moves.size());
    assertFalse(TestSupport.hasMove(moves, 2, 2, 4, 3));
  }

  @Test
  void enemyDestinationIsCapturableAtProtectionBoundary()
  {
    JesonMor game = TestSupport.game(5, 5, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 2, 2);
    TestSupport.put(game, TestSupport.archer(p2), 4, 3);
    game.setNumMoves(5);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(8, moves.size());
    assertTrue(TestSupport.hasMove(moves, 2, 2, 4, 3));
  }

  @Test
  void getAvailableMovesDoesNotMutateGameState()
  {
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 2, 2);
    Piece enemy = TestSupport.archer(p2);
    TestSupport.put(game, enemy, 4, 1);

    Piece[][] before = TestSupport.copyBoard(game.getBoard(), 5);
    int movesBefore = game.getNumMoves();

    knight.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(movesBefore, game.getNumMoves());
    for (int x = 0; x < 5; x++)
    {
      for (int y = 0; y < 5; y++)
      {
        assertEquals(before[x][y], game.getPiece(x, y));
      }
    }
  }
}
