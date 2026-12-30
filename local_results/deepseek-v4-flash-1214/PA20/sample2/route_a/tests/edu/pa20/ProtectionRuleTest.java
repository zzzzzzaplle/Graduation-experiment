package edu.pa20;

import static edu.pa20.TestModelSupportTest.assertBoardUnchanged;
import static edu.pa20.TestModelSupportTest.game;
import static edu.pa20.TestModelSupportTest.move;
import static edu.pa20.TestModelSupportTest.put;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class ProtectionRuleTest {

  private JesonMor setupGame(int numMoves) {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    JesonMor game = game(5, 2, numMoves, p1, p1, p2);
    put(game, TestModelSupportTest.knight(p1), 1, 1);
    put(game, TestModelSupportTest.archer(p2), 3, 1);
    return game;
  }

  private FirstNMovesProtectionRule rule() {
    FirstNMovesProtectionRule rule = Pa20Factory.eINSTANCE.createFirstNMovesProtectionRule();
    rule.setNumProtectedMoves(2);
    return rule;
  }

  @Test
  void test_10_protection_rule_01() {
    JesonMor game = setupGame(2);
    RandomPlayer p1 = (RandomPlayer) game.getConfiguration().getPlayers().get(0);
    FirstNMovesProtectionRule rule = rule();
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    assertTrue(rule.validate(game, move(1, 1, 3, 1)));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(2, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_10_protection_rule_02() {
    JesonMor game = setupGame(3);
    RandomPlayer p1 = (RandomPlayer) game.getConfiguration().getPlayers().get(0);
    FirstNMovesProtectionRule rule = rule();
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    assertTrue(rule.validate(game, move(1, 1, 3, 1)));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(3, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_10_protection_rule_03() {
    JesonMor game = setupGame(0);
    RandomPlayer p1 = (RandomPlayer) game.getConfiguration().getPlayers().get(0);
    FirstNMovesProtectionRule rule = rule();
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    assertTrue(rule.validate(game, move(1, 1, 4, 4)));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

  @Test
  void test_10_protection_rule_04() {
    JesonMor game = setupGame(0);
    RandomPlayer p1 = (RandomPlayer) game.getConfiguration().getPlayers().get(0);
    FirstNMovesProtectionRule rule = rule();
    Piece[][] before = TestModelSupportTest.copyBoard(game.getBoard(), 5);
    assertFalse(rule.validate(game, move(1, 1, 3, 1)));
    assertBoardUnchanged(before, game.getBoard());
    assertEquals(0, game.getNumMoves());
    assertSame(p1, game.getCurrentPlayer());
  }

}
