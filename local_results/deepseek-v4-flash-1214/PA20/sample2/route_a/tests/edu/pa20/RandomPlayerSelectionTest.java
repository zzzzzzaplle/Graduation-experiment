package edu.pa20;

import static edu.pa20.TestModelSupportTest.assertBoardUnchanged;
import static edu.pa20.TestModelSupportTest.containsMove;
import static edu.pa20.TestModelSupportTest.game;
import static edu.pa20.TestModelSupportTest.move;
import static edu.pa20.TestModelSupportTest.moves;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class RandomPlayerSelectionTest {

  @Test
  void test_19_random_player_selection_01() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 0, 0, p1, p1, p2);
    Move onlyMove = move(1, 1, 3, 2);
    EList<Move> available = moves(onlyMove);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    Move returned = p1.nextMove(game, available);
    assertTrue(returned.equal(onlyMove));
    assertEquals(1, available.size());
    assertSame(onlyMove, available.get(0));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_19_random_player_selection_02() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 0, 0, p1, p1, p2);
    Move first = move(1, 1, 3, 2);
    Move second = move(1, 1, 0, 3);
    Move third = move(1, 1, 2, 3);
    EList<Move> available = moves(first, second, third);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    Move returned = p1.nextMove(game, available);
    assertNotNull(returned);
    assertTrue(containsMove(available, returned));
    assertEquals(3, available.size());
    assertSame(first, available.get(0));
    assertSame(second, available.get(1));
    assertSame(third, available.get(2));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

}
