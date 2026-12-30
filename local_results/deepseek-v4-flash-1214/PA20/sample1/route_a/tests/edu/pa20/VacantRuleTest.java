package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class VacantRuleTest
{
  @Test
  public void test_05_vacant_rule_01()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    TestSupport.put(game, 2, 2, TestSupport.knight(p1));
    VacantRule rule = Pa20Factory.eINSTANCE.createVacantRule();
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 1, 2)));
  }

  @Test
  public void test_05_vacant_rule_02()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    TestSupport.put(game, 2, 2, TestSupport.knight(p1));
    TestSupport.put(game, 2, 3, TestSupport.archer(p2));
    VacantRule rule = Pa20Factory.eINSTANCE.createVacantRule();
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 2, 3)));
  }

  @Test
  public void test_05_vacant_rule_03()
  {
    Player p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    Player p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    JesonMor game = TestSupport.newGame(5, p1, p2, 0);
    TestSupport.put(game, 2, 2, TestSupport.knight(p1));
    TestSupport.put(game, 2, 4, TestSupport.archer(p1));
    VacantRule rule = Pa20Factory.eINSTANCE.createVacantRule();
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 2, 4)));
  }
}
