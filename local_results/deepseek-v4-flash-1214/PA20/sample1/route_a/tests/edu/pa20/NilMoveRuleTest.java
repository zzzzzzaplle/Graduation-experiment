package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NilMoveRuleTest
{
  @Test
  void moveToDifferentSquareReturnsTrue()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    JesonMor game = TestSupport.game(cfg, TestSupport.emptyBoard(5), p1);
    NilMoveRule rule = Pa20Factory.eINSTANCE.createNilMoveRule();

    assertTrue(rule.validate(game, TestSupport.move(2, 2, 2, 3)));
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 3, 2)));
  }

  @Test
  void moveToSameSquareReturnsFalse()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    JesonMor game = TestSupport.game(cfg, TestSupport.emptyBoard(5), p1);
    NilMoveRule rule = Pa20Factory.eINSTANCE.createNilMoveRule();

    assertFalse(rule.validate(game, TestSupport.move(2, 2, 2, 2)));
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 0, 0)));
  }
}
