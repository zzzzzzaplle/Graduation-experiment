package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ArcherTest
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
  void getLabelReturnsA()
  {
    Archer archer = TestSupport.archer(p1);
    assertEquals('A', archer.getLabel());
  }

  @Test
  void centerArcherHasTwelveMovesOnEmptySevenBySevenBoard()
  {
    JesonMor game = TestSupport.game(7, 0, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 3, 3);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(3, 3));

    assertNotNull(moves);
    assertEquals(12, moves.size());
    assertTrue(TestSupport.hasMove(moves, 3, 3, 0, 3));
    assertTrue(TestSupport.hasMove(moves, 3, 3, 6, 3));
    assertTrue(TestSupport.hasMove(moves, 3, 3, 3, 0));
    assertTrue(TestSupport.hasMove(moves, 3, 3, 3, 6));
    assertFalse(TestSupport.hasMove(moves, 3, 3, 4, 4));
  }

  @Test
  void pieceInPathBlocksNonCapturingMovesBeyondIt()
  {
    JesonMor game = TestSupport.game(7, 0, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 0, 0);
    TestSupport.put(game, TestSupport.knight(p2), 0, 1);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(0, 0));

    assertEquals(6, moves.size());
    assertTrue(TestSupport.hasMove(moves, 0, 0, 1, 0));
    assertTrue(TestSupport.hasMove(moves, 0, 0, 6, 0));
    assertFalse(TestSupport.hasMove(moves, 0, 0, 0, 1));
    assertFalse(TestSupport.hasMove(moves, 0, 0, 0, 2));
    assertFalse(TestSupport.hasMove(moves, 0, 0, 0, 6));
  }

  @Test
  void capturesEnemyWithExactlyOneScreen()
  {
    JesonMor game = TestSupport.game(7, 0, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 0, 0);
    TestSupport.put(game, TestSupport.knight(p1), 0, 1);
    TestSupport.put(game, TestSupport.knight(p2), 0, 3);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(0, 0));

    assertEquals(7, moves.size());
    assertTrue(TestSupport.hasMove(moves, 0, 0, 0, 3));
    assertFalse(TestSupport.hasMove(moves, 0, 0, 0, 1));
    assertFalse(TestSupport.hasMove(moves, 0, 0, 0, 2));
    assertFalse(TestSupport.hasMove(moves, 0, 0, 0, 4));
    assertTrue(TestSupport.hasMove(moves, 0, 0, 1, 0));
  }

  @Test
  void captureIsRejectedDuringProtection()
  {
    JesonMor game = TestSupport.game(7, 5, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 0, 0);
    TestSupport.put(game, TestSupport.knight(p1), 0, 1);
    TestSupport.put(game, TestSupport.knight(p2), 0, 3);
    game.setNumMoves(0);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(0, 0));

    assertEquals(6, moves.size());
    assertFalse(TestSupport.hasMove(moves, 0, 0, 0, 3));
    assertTrue(TestSupport.hasMove(moves, 0, 0, 1, 0));
  }

  @Test
  void captureIsAllowedAtProtectionBoundary()
  {
    JesonMor game = TestSupport.game(7, 5, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 0, 0);
    TestSupport.put(game, TestSupport.knight(p1), 0, 1);
    TestSupport.put(game, TestSupport.knight(p2), 0, 3);
    game.setNumMoves(5);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(0, 0));

    assertEquals(7, moves.size());
    assertTrue(TestSupport.hasMove(moves, 0, 0, 0, 3));
  }

  @Test
  void friendlyTargetCannotBeCaptured()
  {
    JesonMor game = TestSupport.game(7, 0, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 0, 0);
    TestSupport.put(game, TestSupport.knight(p1), 0, 1);
    TestSupport.put(game, TestSupport.knight(p1), 0, 3);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(0, 0));

    assertEquals(6, moves.size());
    assertFalse(TestSupport.hasMove(moves, 0, 0, 0, 3));
  }

  @Test
  void twoScreensCannotCapture()
  {
    JesonMor game = TestSupport.game(7, 0, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 0, 0);
    TestSupport.put(game, TestSupport.knight(p1), 0, 1);
    TestSupport.put(game, TestSupport.knight(p2), 0, 2);
    TestSupport.put(game, TestSupport.knight(p2), 0, 3);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(0, 0));

    assertEquals(6, moves.size());
    assertFalse(TestSupport.hasMove(moves, 0, 0, 0, 3));
  }

  @Test
  void getAvailableMovesDoesNotMutateGameState()
  {
    JesonMor game = TestSupport.game(7, 0, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 3, 3);

    Piece[][] before = TestSupport.copyBoard(game.getBoard(), 7);
    int movesBefore = game.getNumMoves();

    archer.getAvailableMoves(game, TestSupport.place(3, 3));

    assertEquals(movesBefore, game.getNumMoves());
    for (int x = 0; x < 7; x++)
    {
      for (int y = 0; y < 7; y++)
      {
        assertEquals(before[x][y], game.getPiece(x, y));
      }
    }
  }
}
