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

public class ArcherMoveRuleTest {

  private RandomPlayer p1;
  private RandomPlayer p2;
  private ArcherMoveRule rule;

  @BeforeEach
  void setUp() {
    p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    rule = Pa20Factory.eINSTANCE.createArcherMoveRule();
  }

  @Test
  void test_04_archer_move_rule_01() {
    JesonMor game = game(7, 0, 0, p1, p1, p2);
    Archer archer = TestModelSupportTest.archer(p1);
    Knight screen = TestModelSupportTest.knight(p1);
    Archer enemy = TestModelSupportTest.archer(p2);
    put(game, archer, 1, 1);
    put(game, screen, 2, 1);
    put(game, enemy, 4, 1);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 7);
    assertTrue(rule.validate(game, move(1, 1, 4, 1)));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_04_archer_move_rule_02() {
    JesonMor game = game(7, 0, 0, p1, p1, p2);
    Archer archer = TestModelSupportTest.archer(p1);
    Knight screen1 = TestModelSupportTest.knight(p1);
    Archer screen2 = TestModelSupportTest.archer(p1);
    Archer enemy = TestModelSupportTest.archer(p2);
    put(game, archer, 1, 1);
    put(game, screen1, 2, 1);
    put(game, screen2, 3, 1);
    put(game, enemy, 5, 1);
    put(game, TestModelSupportTest.knight(p1), 4, 1);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 7);
    assertFalse(rule.validate(game, move(1, 1, 5, 1)));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_04_archer_move_rule_03() {
    JesonMor game = game(7, 0, 0, p1, p1, p2);
    Archer archer = TestModelSupportTest.archer(p1);
    Archer enemy = TestModelSupportTest.archer(p2);
    put(game, archer, 1, 1);
    put(game, enemy, 3, 1);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 7);
    assertFalse(rule.validate(game, move(1, 1, 3, 1)));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_04_archer_move_rule_04() {
    JesonMor game = game(7, 0, 0, p1, p1, p2);
    Archer archer = TestModelSupportTest.archer(p1);
    put(game, archer, 1, 1);
    assertFalse(rule.validate(game, move(1, 1, 3, 3)));
    assertFalse(rule.validate(game, move(1, 1, 8, 1)));
    assertFalse(rule.validate(game, null));
  }

  @Test
  void test_04_archer_move_rule_05() {
    JesonMor game = game(7, 0, 0, p1, p1, p2);
    Archer archer = TestModelSupportTest.archer(p1);
    put(game, archer, 1, 1);
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 7);
    assertTrue(rule.validate(game, move(1, 1, 4, 1)));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

}
