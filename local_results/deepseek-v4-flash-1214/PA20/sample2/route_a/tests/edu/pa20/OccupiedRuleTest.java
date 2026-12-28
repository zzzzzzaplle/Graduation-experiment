package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class OccupiedRuleTest
{
  @Test
  void occupiedSourceIsAllowed()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    TestSupport.put(game, TestSupport.knight(p1), 1, 1);
    OccupiedRule rule = Pa20Factory.eINSTANCE.createOccupiedRule();

    assertTrue(rule.validate(game, TestSupport.move(1, 1, 2, 3)));
  }

  @Test
  void emptySourceIsRejected()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    OccupiedRule rule = Pa20Factory.eINSTANCE.createOccupiedRule();

    assertFalse(rule.validate(game, TestSupport.move(0, 0, 1, 2)));
  }
}
