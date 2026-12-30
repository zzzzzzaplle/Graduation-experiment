package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class OutOfBoundaryRuleTest
{
  @Test
  public void test_03_out_of_boundary_rule_01()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    OutOfBoundaryRule rule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 4, 4)));
  }

  @Test
  public void test_03_out_of_boundary_rule_02()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    OutOfBoundaryRule rule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 5, 1)));
  }

  @Test
  public void test_03_out_of_boundary_rule_03()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    OutOfBoundaryRule rule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();
    assertFalse(rule.validate(game, TestSupport.move(-1, 0, 2, 2)));
  }
}
