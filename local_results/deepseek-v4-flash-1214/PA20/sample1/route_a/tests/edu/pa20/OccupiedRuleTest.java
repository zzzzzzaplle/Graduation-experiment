package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class OccupiedRuleTest
{
  @Test
  public void test_04_occupied_rule_01()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    OccupiedRule rule = Pa20Factory.eINSTANCE.createOccupiedRule();
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 1, 0)));
  }

  @Test
  public void test_04_occupied_rule_02()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    TestSupport.put(game, 2, 2, TestSupport.knight(p1));
    OccupiedRule rule = Pa20Factory.eINSTANCE.createOccupiedRule();
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 3, 2)));
  }
}
