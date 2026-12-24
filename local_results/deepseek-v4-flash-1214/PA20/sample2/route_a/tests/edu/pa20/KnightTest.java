package edu.pa20;

import static edu.pa20.TestSupportTest.archer;
import static edu.pa20.TestSupportTest.hasMove;
import static edu.pa20.TestSupportTest.knight;
import static edu.pa20.TestSupportTest.move;
import static edu.pa20.TestSupportTest.newGame;
import static edu.pa20.TestSupportTest.place;
import static edu.pa20.TestSupportTest.randomPlayer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class KnightTest
{
  private Player p1;
  private Player p2;
  private JesonMor game;

  private void init(int protection)
  {
    p1 = randomPlayer("P1", Color.RED);
    p2 = randomPlayer("P2", Color.BLUE);
    game = newGame(5, protection, p1, p2);
  }

  @Test
  void centerKnightHasEightMovesOnEmptyBoard()
  {
    init(0);
    Knight k = knight(p1);
    game.getBoard()[2][2] = k;
    EList<Move> result = k.getAvailableMoves(game, place(2, 2));
    List<Move> list = result;
    assertEquals(8, list.size());
    assertTrue(hasMove(list, 2, 2, 0, 1));
    assertTrue(hasMove(list, 2, 2, 0, 3));
    assertTrue(hasMove(list, 2, 2, 1, 0));
    assertTrue(hasMove(list, 2, 2, 1, 4));
    assertTrue(hasMove(list, 2, 2, 3, 0));
    assertTrue(hasMove(list, 2, 2, 3, 4));
    assertTrue(hasMove(list, 2, 2, 4, 1));
    assertTrue(hasMove(list, 2, 2, 4, 3));
    assertEquals(k, game.getBoard()[2][2]);
  }

  @Test
  void cornerKnightHasTwoMoves()
  {
    init(0);
    Knight k = knight(p1);
    game.getBoard()[0][0] = k;
    List<Move> list = k.getAvailableMoves(game, place(0, 0));
    assertEquals(2, list.size());
    assertTrue(hasMove(list, 0, 0, 2, 1));
    assertTrue(hasMove(list, 0, 0, 1, 2));
  }

  @Test
  void blockedKnightExcludesMovesCrossingOccupiedLeg()
  {
    init(0);
    Knight k = knight(p1);
    game.getBoard()[2][2] = k;
    game.getBoard()[3][2] = archer(p2);
    List<Move> list = k.getAvailableMoves(game, place(2, 2));
    assertEquals(6, list.size());
    assertFalse(hasMove(list, 2, 2, 4, 1));
    assertFalse(hasMove(list, 2, 2, 4, 3));
    assertTrue(hasMove(list, 2, 2, 0, 1));
    assertTrue(hasMove(list, 2, 2, 0, 3));
    assertTrue(hasMove(list, 2, 2, 1, 0));
    assertTrue(hasMove(list, 2, 2, 1, 4));
    assertTrue(hasMove(list, 2, 2, 3, 0));
    assertTrue(hasMove(list, 2, 2, 3, 4));
  }

  @Test
  void knightCannotLandOnFriendlyPiece()
  {
    init(0);
    Knight k = knight(p1);
    game.getBoard()[2][2] = k;
    game.getBoard()[4][1] = archer(p1);
    List<Move> list = k.getAvailableMoves(game, place(2, 2));
    assertEquals(7, list.size());
    assertFalse(hasMove(list, 2, 2, 4, 1));
    assertTrue(hasMove(list, 2, 2, 4, 3));
  }

  @Test
  void knightCanCaptureEnemyWhenProtectionInactive()
  {
    init(0);
    Knight k = knight(p1);
    game.getBoard()[2][2] = k;
    game.getBoard()[4][1] = archer(p2);
    List<Move> list = k.getAvailableMoves(game, place(2, 2));
    assertEquals(8, list.size());
    assertTrue(hasMove(list, 2, 2, 4, 1));
  }

  @Test
  void knightCannotCaptureEnemyDuringProtectionPhase()
  {
    init(3);
    Knight k = knight(p1);
    game.getBoard()[2][2] = k;
    game.getBoard()[4][1] = archer(p2);
    List<Move> list = k.getAvailableMoves(game, place(2, 2));
    assertEquals(7, list.size());
    assertFalse(hasMove(list, 2, 2, 4, 1));
    assertTrue(hasMove(list, 2, 2, 4, 3));
  }
}
