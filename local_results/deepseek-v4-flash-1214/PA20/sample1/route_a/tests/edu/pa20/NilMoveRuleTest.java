package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class NilMoveRuleTest
{
  @Test
  public void test_02_nil_move_rule_01()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    NilMoveRule rule = Pa20Factory.eINSTANCE.createNilMoveRule();
    Move move = TestSupport.move(2, 2, 2, 2);
    assertFalse(rule.validate(game, move));
  }

  @Test
  public void test_02_nil_move_rule_02()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    NilMoveRule rule = Pa20Factory.eINSTANCE.createNilMoveRule();
    Move move = TestSupport.move(0, 0, 1, 1);
    assertTrue(rule.validate(game, move));
  }
}
