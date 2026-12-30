package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class KnightBlockRuleTest
{
  @Test
  public void test_08_knight_block_rule_01()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    TestSupport.put(game, 1, 0, TestSupport.knight(p2));
    KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 2, 1)));
  }

  @Test
  public void test_08_knight_block_rule_02()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 2, 1)));
  }

  @Test
  public void test_08_knight_block_rule_03()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    TestSupport.put(game, 1, 1, TestSupport.knight(p2));
    KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 1, 1)));
  }
}
