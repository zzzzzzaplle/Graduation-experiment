package edu.pa20;

import static edu.pa20.TestModelSupportTest.assertBoardUnchanged;
import static edu.pa20.TestModelSupportTest.game;
import static edu.pa20.TestModelSupportTest.move;
import static edu.pa20.TestModelSupportTest.put;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class KnightBlockRuleTest {

  private RandomPlayer p1;
  private RandomPlayer p2;
  private JesonMor game;
  private KnightBlockRule rule;

  @BeforeEach
  void setUp() {
    p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    game = game(5, 0, 0, p1, p1, p2);
    rule = Pa20Factory.eINSTANCE.createKnightBlockRule();
  }

  @Test
  void test_02_knight_block_rule_01() {
    Knight knight = TestModelSupportTest.knight(p1);
    Archer blocker = TestModelSupportTest.archer(p2);
    put(game, knight, 1, 1);
    put(game, blocker, 2, 1);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    boolean result = rule.validate(game, move(1, 1, 3, 2));
    assertFalse(result);
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_02_knight_block_rule_02() {
    Knight knight = TestModelSupportTest.knight(p1);
    put(game, knight, 1, 1);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    boolean result = rule.validate(game, move(1, 1, 3, 2));
    assertTrue(result);
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_02_knight_block_rule_03() {
    assertFalse(rule.validate(game, move(1, 1, 1, 2)));
    assertFalse(rule.validate(game, null));
    assertFalse(rule.validate(null, move(1, 1, 3, 2)));
  }

}
