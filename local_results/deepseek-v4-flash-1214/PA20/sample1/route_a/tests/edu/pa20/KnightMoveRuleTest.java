package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class KnightMoveRuleTest
{
  private KnightMoveRule newRule()
  {
    return Pa20Factory.eINSTANCE.createKnightMoveRule();
  }

  @Test
  public void test_07_knight_move_rule_01()
  {
    KnightMoveRule rule = newRule();
    assertTrue(rule.validate(null, TestSupport.move(0, 0, 2, 1)));
  }

  @Test
  public void test_07_knight_move_rule_02()
  {
    KnightMoveRule rule = newRule();
    assertFalse(rule.validate(null, TestSupport.move(0, 0, 2, 0)));
  }

  @Test
  public void test_07_knight_move_rule_03()
  {
    KnightMoveRule rule = newRule();
    assertFalse(rule.validate(null, TestSupport.move(0, 0, 1, 1)));
  }
}
