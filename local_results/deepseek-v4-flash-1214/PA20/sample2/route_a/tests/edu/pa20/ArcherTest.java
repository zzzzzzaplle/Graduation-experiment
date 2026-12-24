package edu.pa20;

import static edu.pa20.TestSupportTest.archer;
import static edu.pa20.TestSupportTest.hasMove;
import static edu.pa20.TestSupportTest.knight;
import static edu.pa20.TestSupportTest.newGame;
import static edu.pa20.TestSupportTest.place;
import static edu.pa20.TestSupportTest.randomPlayer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class ArcherTest
{
  private Player p1;
  private Player p2;
  private JesonMor game;
  private Archer a;

  private void init(int protection)
  {
    p1 = randomPlayer("P1", Color.RED);
    p2 = randomPlayer("P2", Color.BLUE);
    game = newGame(5, protection, p1, p2);
    a = archer(p1);
    game.getBoard()[0][0] = a;
  }

  @Test
  void emptyBoardArcherMovesAlongRowAndColumnOnly()
  {
    init(0);
    EList<Move> result = a.getAvailableMoves(game, place(0, 0));
    List<Move> list = result;
    assertEquals(8, list.size());
    assertTrue(hasMove(list, 0, 0, 1, 0));
    assertTrue(hasMove(list, 0, 0, 4, 0));
    assertTrue(hasMove(list, 0, 0, 0, 1));
    assertTrue(hasMove(list, 0, 0, 0, 4));
    assertFalse(hasMove(list, 0, 0, 1, 1));
    assertFalse(hasMove(list, 0, 0, 2, 3));
    assertEquals(a, game.getBoard()[0][0]);
  }

  @Test
  void archerCannotJumpOverBlockingPieceOrCaptureWithoutScreen()
  {
    init(0);
    game.getBoard()[2][0] = archer(p2);
    List<Move> list = a.getAvailableMoves(game, place(0, 0));
    assertEquals(5, list.size());
    assertTrue(hasMove(list, 0, 0, 1, 0));
    assertTrue(hasMove(list, 0, 0, 0, 1));
    assertTrue(hasMove(list, 0, 0, 0, 4));
    assertFalse(hasMove(list, 0, 0, 2, 0));
    assertFalse(hasMove(list, 0, 0, 3, 0));
    assertFalse(hasMove(list, 0, 0, 4, 0));
  }

  @Test
  void archerCapturesEnemyOverExactlyOneScreen()
  {
    init(0);
    game.getBoard()[1][0] = archer(p1);
    game.getBoard()[2][0] = archer(p2);
    List<Move> list = a.getAvailableMoves(game, place(0, 0));
    assertEquals(5, list.size());
    assertTrue(hasMove(list, 0, 0, 2, 0));
    assertFalse(hasMove(list, 0, 0, 1, 0));
    assertFalse(hasMove(list, 0, 0, 3, 0));
    assertTrue(hasMove(list, 0, 0, 0, 4));
  }

  @Test
  void archerCannotCaptureOverTwoScreens()
  {
    init(0);
    game.getBoard()[1][0] = archer(p1);
    game.getBoard()[2][0] = archer(p1);
    game.getBoard()[3][0] = archer(p2);
    List<Move> list = a.getAvailableMoves(game, place(0, 0));
    assertEquals(4, list.size());
    assertFalse(hasMove(list, 0, 0, 3, 0));
    assertFalse(hasMove(list, 0, 0, 1, 0));
    assertFalse(hasMove(list, 0, 0, 2, 0));
    assertFalse(hasMove(list, 0, 0, 4, 0));
    assertTrue(hasMove(list, 0, 0, 0, 4));
  }

  @Test
  void archerCannotCaptureDuringProtectionPhase()
  {
    init(5);
    game.getBoard()[1][0] = archer(p1);
    game.getBoard()[2][0] = archer(p2);
    List<Move> list = a.getAvailableMoves(game, place(0, 0));
    assertEquals(4, list.size());
    assertFalse(hasMove(list, 0, 0, 2, 0));
    assertTrue(hasMove(list, 0, 0, 0, 4));
  }

  @Test
  void archerCannotCaptureFriendlyPieceEvenWithScreen()
  {
    init(0);
    game.getBoard()[1][0] = knight(p1);
    game.getBoard()[2][0] = knight(p1);
    List<Move> list = a.getAvailableMoves(game, place(0, 0));
    assertEquals(4, list.size());
    assertFalse(hasMove(list, 0, 0, 2, 0));
    assertTrue(hasMove(list, 0, 0, 0, 4));
  }
}
