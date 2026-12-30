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

public class VacantRuleTest {

  private RandomPlayer p1;
  private RandomPlayer p2;
  private JesonMor game;
  private VacantRule rule;
  private Piece knight;
  private Piece friendly;
  private Piece opponent;

  @BeforeEach
  void setUp() {
    p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    game = game(5, 0, 0, p1, p1, p2);
    knight = TestModelSupportTest.knight(p1);
    friendly = TestModelSupportTest.archer(p1);
    opponent = TestModelSupportTest.archer(p2);
    put(game, knight, 1, 1);
    put(game, friendly, 2, 2);
    put(game, opponent, 3, 1);
    rule = Pa20Factory.eINSTANCE.createVacantRule();
  }

  @Test
  void test_06_vacant_rule_01() {
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    assertFalse(rule.validate(game, move(1, 1, 2, 2)));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_06_vacant_rule_02() {
    assertFalse(rule.validate(game, move(0, 0, 1, 1)));
    assertFalse(rule.validate(game, move(1, 1, 9, 9)));
  }

  @Test
  void test_06_vacant_rule_03() {
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    assertTrue(rule.validate(game, move(1, 1, 4, 4)));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_06_vacant_rule_04() {
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    assertTrue(rule.validate(game, move(1, 1, 3, 1)));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

}
