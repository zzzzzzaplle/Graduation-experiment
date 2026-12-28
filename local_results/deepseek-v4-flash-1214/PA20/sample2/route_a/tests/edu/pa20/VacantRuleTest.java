package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class VacantRuleTest
{
  @Test
  void emptyDestinationIsAllowed()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    TestSupport.put(game, TestSupport.archer(p1), 0, 0);
    VacantRule rule = Pa20Factory.eINSTANCE.createVacantRule();

    assertTrue(rule.validate(game, TestSupport.move(0, 0, 1, 1)));
  }

  @Test
  void opponentDestinationIsAllowed()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    TestSupport.put(game, TestSupport.archer(p1), 0, 0);
    TestSupport.put(game, TestSupport.knight(p2), 2, 2);
    VacantRule rule = Pa20Factory.eINSTANCE.createVacantRule();

    assertTrue(rule.validate(game, TestSupport.move(0, 0, 2, 2)));
  }

  @Test
  void friendlyDestinationIsRejected()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    TestSupport.put(game, TestSupport.archer(p1), 0, 0);
    TestSupport.put(game, TestSupport.knight(p1), 0, 2);
    VacantRule rule = Pa20Factory.eINSTANCE.createVacantRule();

    assertFalse(rule.validate(game, TestSupport.move(0, 0, 0, 2)));
  }
}
