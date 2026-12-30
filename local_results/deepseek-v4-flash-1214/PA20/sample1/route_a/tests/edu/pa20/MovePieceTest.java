package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

public class MovePieceTest
{
  @Test
  public void test_14_move_piece_01()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 5);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 7);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    Piece moved = TestSupport.knight(p1);
    Piece captured = TestSupport.archer(p2);
    TestSupport.put(game, 1, 0, moved);
    TestSupport.put(game, 2, 2, captured);
    Move move = TestSupport.move(1, 0, 2, 2);
    game.movePiece(move);
    assertNull(game.getPiece(1, 0));
    assertSame(moved, game.getPiece(2, 2));
    assertNotSame(captured, game.getPiece(2, 2));
    for (int x = 0; x < 5; x++)
    {
      for (int y = 0; y < 5; y++)
      {
        assertFalse(game.getPiece(x, y) == captured);
      }
    }
    assertEquals(0, game.getNumMoves());
    assertEquals(5, p1.getScore());
    assertEquals(7, p2.getScore());
  }

  @Test
  public void test_14_move_piece_02()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 5);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 7);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    Piece moved = TestSupport.knight(p1);
    Piece other = TestSupport.archer(p2);
    TestSupport.put(game, 1, 0, moved);
    TestSupport.put(game, 4, 4, other);
    Move move = TestSupport.move(1, 0, 2, 2);
    game.movePiece(move);
    assertNull(game.getPiece(1, 0));
    assertSame(moved, game.getPiece(2, 2));
    assertSame(other, game.getPiece(4, 4));
    assertEquals(0, game.getNumMoves());
    assertEquals(5, p1.getScore());
    assertEquals(7, p2.getScore());
  }
}
