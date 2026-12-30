package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class NilMoveRuleTest
{
  private JesonMor minimalGame()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    return TestSupport.game(5, 0, p1, p2);
  }

  @Test
  void distinctNonNullEndpointsAreAllowed()
  {
    NilMoveRule rule = Pa20Factory.eINSTANCE.createNilMoveRule();
    assertTrue(rule.validate(minimalGame(), TestSupport.move(0, 0, 1, 0)));
  }

  @Test
  void sameCoordinatesAreRejected()
  {
    NilMoveRule rule = Pa20Factory.eINSTANCE.createNilMoveRule();
    assertFalse(rule.validate(minimalGame(), TestSupport.move(2, 3, 2, 3)));
  }

  @Test
  void nullMoveIsRejected()
  {
    NilMoveRule rule = Pa20Factory.eINSTANCE.createNilMoveRule();
    assertFalse(rule.validate(minimalGame(), null));
  }

  @Test
  void nullSourceIsRejected()
  {
    NilMoveRule rule = Pa20Factory.eINSTANCE.createNilMoveRule();
    Move move = Pa20Factory.eINSTANCE.createMove();
    move.setDestination(TestSupport.place(1, 1));
    assertFalse(rule.validate(minimalGame(), move));
  }

  @Test
  void nullDestinationIsRejected()
  {
    NilMoveRule rule = Pa20Factory.eINSTANCE.createNilMoveRule();
    Move move = Pa20Factory.eINSTANCE.createMove();
    move.setSource(TestSupport.place(0, 0));
    assertFalse(rule.validate(minimalGame(), move));
  }
}
