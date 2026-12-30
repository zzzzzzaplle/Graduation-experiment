package edu.pa20;

import static edu.pa20.TestModelSupportTest.assertBoardUnchanged;
import static edu.pa20.TestModelSupportTest.game;
import static edu.pa20.TestModelSupportTest.move;
import static edu.pa20.TestModelSupportTest.place;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class KnightMoveRuleTest {

  private RandomPlayer p1;
  private RandomPlayer p2;
  private JesonMor game;
  private KnightMoveRule rule;

  @BeforeEach
  void setUp() {
    p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    game = game(5, 0, 0, p1, p1, p2);
    rule = Pa20Factory.eINSTANCE.createKnightMoveRule();
  }

  @Test
  void test_01_knight_move_rule_01() {
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    Move diagonal = move(2, 2, 3, 3);
    boolean result = rule.validate(game, diagonal);
    assertFalse(result);
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_01_knight_move_rule_02() {
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    Move lShape = move(2, 2, 4, 3);
    boolean result = rule.validate(game, lShape);
    assertTrue(result);
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_01_knight_move_rule_03() {
    assertFalse(rule.validate(game, null));
    Move missingDestination = Pa20Factory.eINSTANCE.createMove();
    missingDestination.setSource(place(2, 2));
    missingDestination.setDestination(null);
    assertFalse(rule.validate(game, missingDestination));
    assertFalse(rule.validate(null, move(2, 2, 4, 3)));
  }

}
