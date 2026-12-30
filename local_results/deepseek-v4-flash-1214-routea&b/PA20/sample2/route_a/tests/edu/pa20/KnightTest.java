package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class KnightTest
{
  @Test
  void openCenterHasEightLShapedMoves()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 2, 2);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(8, moves.size());
    int[][] expected = {
        {0, 1}, {0, 3}, {1, 0}, {1, 4}, {3, 0}, {3, 4}, {4, 1}, {4, 3}
    };
    for (int[] d : expected)
    {
      assertTrue(TestSupport.hasDestination(moves, d[0], d[1]),
          "Expected destination " + d[0] + "," + d[1]);
    }
  }

  @Test
  void cornerAtThreeByThreeBoardHasTwoMoves()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(3, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 0, 0);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(0, 0));

    assertEquals(2, moves.size());
    assertTrue(TestSupport.hasDestination(moves, 2, 1));
    assertTrue(TestSupport.hasDestination(moves, 1, 2));
  }

  @Test
  void blockingPieceOnTwoSquareAxisPreventsMove()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 2, 2);
    TestSupport.put(game, TestSupport.archer(p2), 3, 2);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(6, moves.size());
    assertFalse(TestSupport.hasDestination(moves, 4, 1));
    assertFalse(TestSupport.hasDestination(moves, 4, 3));
    assertTrue(TestSupport.hasDestination(moves, 0, 1));
  }

  @Test
  void friendlyDestinationIsExcluded()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 2, 2);
    TestSupport.put(game, TestSupport.archer(p1), 4, 1);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(7, moves.size());
    assertFalse(TestSupport.hasDestination(moves, 4, 1));
  }

  @Test
  void enemyDestinationIsCapturableWhenProtectionInactive()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 2, 2);
    TestSupport.put(game, TestSupport.archer(p2), 4, 1);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(8, moves.size());
    assertTrue(TestSupport.hasDestination(moves, 4, 1));
  }

  @Test
  void enemyDestinationExcludedDuringProtection()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 1, p1, p2);
    Knight knight = TestSupport.knight(p1);
    TestSupport.put(game, knight, 2, 2);
    TestSupport.put(game, TestSupport.archer(p2), 4, 1);
    game.setNumMoves(0);

    EList<Move> moves = knight.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(7, moves.size());
    assertFalse(TestSupport.hasDestination(moves, 4, 1));
  }
}
