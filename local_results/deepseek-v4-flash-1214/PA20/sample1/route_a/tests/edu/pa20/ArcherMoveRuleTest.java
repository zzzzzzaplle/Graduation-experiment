package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class ArcherMoveRuleTest
{
  private Player p1;
  private Player p2;
  private JesonMor game;

  private void base(int protection)
  {
    p1 = TestSupport.consolePlayer("P1", Color.RED, 0);
    p2 = TestSupport.consolePlayer("P2", Color.BLUE, 0);
    game = TestSupport.newGame(7, p1, p2, protection);
    TestSupport.put(game, 0, 0, TestSupport.archer(p1));
  }

  @Test
  public void test_09_archer_move_rule_01()
  {
    base(0);
    ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 3, 0)));
  }

  @Test
  public void test_09_archer_move_rule_02()
  {
    base(0);
    TestSupport.put(game, 5, 0, TestSupport.knight(p2));
    ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 5, 0)));
  }

  @Test
  public void test_09_archer_move_rule_03()
  {
    base(0);
    TestSupport.put(game, 2, 0, TestSupport.knight(p2));
    ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 4, 0)));
  }

  @Test
  public void test_09_archer_move_rule_04()
  {
    base(0);
    ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 2, 2)));
  }

  @Test
  public void test_09_archer_move_rule_05()
  {
    base(0);
    TestSupport.put(game, 2, 0, TestSupport.knight(p2));
    TestSupport.put(game, 5, 0, TestSupport.knight(p2));
    ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 5, 0)));
  }

  @Test
  public void test_09_archer_move_rule_06()
  {
    base(0);
    TestSupport.put(game, 2, 0, TestSupport.knight(p2));
    TestSupport.put(game, 3, 0, TestSupport.knight(p1));
    TestSupport.put(game, 5, 0, TestSupport.knight(p2));
    ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 5, 0)));
  }
}
