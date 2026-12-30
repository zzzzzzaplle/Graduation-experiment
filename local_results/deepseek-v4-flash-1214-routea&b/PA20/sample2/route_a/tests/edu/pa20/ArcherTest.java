package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class ArcherTest
{
  @Test
  void openCenterHasEightOrthogonalMoves()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 2, 2);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(8, moves.size());
    assertTrue(TestSupport.hasDestination(moves, 0, 2));
    assertTrue(TestSupport.hasDestination(moves, 3, 2));
    assertTrue(TestSupport.hasDestination(moves, 2, 0));
    assertTrue(TestSupport.hasDestination(moves, 2, 4));
  }

  @Test
  void nonCapturingPathBlockedByPiece()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 2, 2);
    TestSupport.put(game, TestSupport.knight(p1), 3, 2);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(6, moves.size());
    assertFalse(TestSupport.hasDestination(moves, 3, 2));
    assertFalse(TestSupport.hasDestination(moves, 4, 2));
    assertTrue(TestSupport.hasDestination(moves, 0, 2));
  }

  @Test
  void captureAllowedWithExactlyOneScreenWhenProtectionInactive()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 2, 2);
    TestSupport.put(game, TestSupport.knight(p1), 3, 2);
    TestSupport.put(game, TestSupport.knight(p2), 4, 2);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(7, moves.size());
    assertTrue(TestSupport.hasDestination(moves, 4, 2));
  }

  @Test
  void captureDisallowedDuringProtection()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 1, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 2, 2);
    TestSupport.put(game, TestSupport.knight(p1), 3, 2);
    TestSupport.put(game, TestSupport.knight(p2), 4, 2);
    game.setNumMoves(0);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(6, moves.size());
    assertFalse(TestSupport.hasDestination(moves, 4, 2));
  }

  @Test
  void captureNotAllowedWithTwoScreens()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(7, 0, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 0, 3);
    TestSupport.put(game, TestSupport.knight(p1), 1, 3);
    TestSupport.put(game, TestSupport.knight(p1), 2, 3);
    TestSupport.put(game, TestSupport.knight(p2), 3, 3);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(0, 3));

    assertEquals(6, moves.size());
    assertFalse(TestSupport.hasDestination(moves, 3, 3));
  }

  @Test
  void adjacentEnemyWithoutScreenIsNotCapturable()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 2, 2);
    TestSupport.put(game, TestSupport.knight(p2), 3, 2);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(2, 2));

    assertEquals(6, moves.size());
    assertFalse(TestSupport.hasDestination(moves, 3, 2));
    assertFalse(TestSupport.hasDestination(moves, 4, 2));
  }

  @Test
  void nonCapturingMoveOverOnePieceToEmptySquareIsNotAllowed()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(7, 0, p1, p2);
    Archer archer = TestSupport.archer(p1);
    TestSupport.put(game, archer, 0, 3);
    TestSupport.put(game, TestSupport.knight(p1), 1, 3);

    EList<Move> moves = archer.getAvailableMoves(game, TestSupport.place(0, 3));

    assertEquals(6, moves.size());
    assertFalse(TestSupport.hasDestination(moves, 3, 3));
  }
}
