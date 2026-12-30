package edu.pa20;

import static edu.pa20.TestModelSupportTest.assertBoardUnchanged;
import static edu.pa20.TestModelSupportTest.game;
import static edu.pa20.TestModelSupportTest.move;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class OutOfBoundaryRuleTest {

  private RandomPlayer p1;
  private RandomPlayer p2;
  private JesonMor game;
  private OutOfBoundaryRule rule;

  @BeforeEach
  void setUp() {
    p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    game = game(5, 0, 0, p1, p1, p2);
    rule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();
  }

  @Test
  void test_08_out_of_boundary_rule_01() {
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    assertFalse(rule.validate(game, move(-1, 1, 2, 2)));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_08_out_of_boundary_rule_02() {
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    assertTrue(rule.validate(game, move(1, 1, 4, 4)));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_08_out_of_boundary_rule_03() {
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    assertFalse(rule.validate(game, move(1, 1, 5, 2)));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

}
