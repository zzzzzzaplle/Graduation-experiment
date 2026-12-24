package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class FirstNMovesProtectionRuleTest
{
  private JesonMor gameWithProtection(int protection, int numMoves)
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, protection, p1, p2);
    TestSupport.put(game, TestSupport.archer(p1), 0, 0);
    TestSupport.put(game, TestSupport.knight(p2), 2, 2);
    TestSupport.put(game, TestSupport.knight(p1), 0, 2);
    game.setNumMoves(numMoves);
    return game;
  }

  private FirstNMovesProtectionRule rule(int protection)
  {
    FirstNMovesProtectionRule rule = Pa20Factory.eINSTANCE.createFirstNMovesProtectionRule();
    rule.setNumProtectedMoves(protection);
    return rule;
  }

  @Test
  void captureDuringProtectionIsRejected()
  {
    JesonMor game = gameWithProtection(3, 2);
    assertFalse(rule(3).validate(game, TestSupport.move(0, 0, 2, 2)));
  }

  @Test
  void nonCaptureDuringProtectionIsAllowed()
  {
    JesonMor game = gameWithProtection(3, 2);
    assertTrue(rule(3).validate(game, TestSupport.move(0, 0, 1, 1)));
  }

  @Test
  void friendlyDestinationDuringProtectionIsAllowed()
  {
    JesonMor game = gameWithProtection(3, 2);
    assertTrue(rule(3).validate(game, TestSupport.move(0, 0, 0, 2)));
  }

  @Test
  void captureAtExactProtectionBoundaryIsAllowed()
  {
    JesonMor game = gameWithProtection(3, 3);
    assertTrue(rule(3).validate(game, TestSupport.move(0, 0, 2, 2)));
  }

  @Test
  void captureAfterProtectionPhaseIsAllowed()
  {
    JesonMor game = gameWithProtection(3, 4);
    assertTrue(rule(3).validate(game, TestSupport.move(0, 0, 2, 2)));
  }

  @Test
  void captureWithZeroProtectionIsAllowed()
  {
    JesonMor game = gameWithProtection(0, 0);
    assertTrue(rule(0).validate(game, TestSupport.move(0, 0, 2, 2)));
  }
}
