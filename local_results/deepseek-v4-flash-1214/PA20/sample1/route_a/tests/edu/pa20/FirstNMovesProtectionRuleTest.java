package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class FirstNMovesProtectionRuleTest
{
  private JesonMor setupGame(int numMoves)
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 2);
    TestSupport.put(game, 2, 2, TestSupport.knight(p1));
    TestSupport.put(game, 2, 3, TestSupport.archer(p2));
    game.setNumMoves(numMoves);
    return game;
  }

  private FirstNMovesProtectionRule newRule()
  {
    FirstNMovesProtectionRule rule = Pa20Factory.eINSTANCE.createFirstNMovesProtectionRule();
    rule.setNumProtectedMoves(2);
    return rule;
  }

  @Test
  public void test_06_first_n_moves_protection_rule_01()
  {
    JesonMor game = setupGame(1);
    FirstNMovesProtectionRule rule = newRule();
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 2, 3)));
  }

  @Test
  public void test_06_first_n_moves_protection_rule_02()
  {
    JesonMor game = setupGame(2);
    FirstNMovesProtectionRule rule = newRule();
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 2, 3)));
  }

  @Test
  public void test_06_first_n_moves_protection_rule_03()
  {
    JesonMor game = setupGame(0);
    FirstNMovesProtectionRule rule = newRule();
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 1, 2)));
  }
}
