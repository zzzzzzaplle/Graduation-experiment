package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class OutOfBoundaryRuleTest
{
  private JesonMor gameWithSize(int size)
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    return TestSupport.game(size, 0, p1, p2);
  }

  @Test
  void endpointsInsideBoardAreAllowed()
  {
    JesonMor game = gameWithSize(5);
    OutOfBoundaryRule rule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();

    assertTrue(rule.validate(game, TestSupport.move(0, 0, 4, 4)));
    assertTrue(rule.validate(game, TestSupport.move(4, 4, 0, 0)));
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 0, 0)));
  }

  @Test
  void destinationAtSizeOrNegativeIsRejected()
  {
    JesonMor game = gameWithSize(5);
    OutOfBoundaryRule rule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();

    assertFalse(rule.validate(game, TestSupport.move(0, 0, 5, 0)));
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 0, 5)));
    assertFalse(rule.validate(game, TestSupport.move(0, 0, -1, 0)));
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 0, -1)));
  }

  @Test
  void sourceAtSizeOrNegativeIsRejected()
  {
    JesonMor game = gameWithSize(5);
    OutOfBoundaryRule rule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();

    assertFalse(rule.validate(game, TestSupport.move(5, 0, 0, 0)));
    assertFalse(rule.validate(game, TestSupport.move(0, 5, 0, 0)));
    assertFalse(rule.validate(game, TestSupport.move(-1, 0, 0, 0)));
    assertFalse(rule.validate(game, TestSupport.move(0, -1, 0, 0)));
  }
}
