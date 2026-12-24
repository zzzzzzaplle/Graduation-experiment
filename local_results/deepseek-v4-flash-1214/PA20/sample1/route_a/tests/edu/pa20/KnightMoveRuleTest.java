package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class KnightMoveRuleTest
{
  private JesonMor game;
  private KnightMoveRule rule;

  @BeforeEach
  void setUp()
  {
    Configuration cfg = TestSupport.config(7, 0);
    Player p1 = cfg.getPlayers().get(0);
    game = TestSupport.game(cfg, TestSupport.emptyBoard(7), p1);
    rule = Pa20Factory.eINSTANCE.createKnightMoveRule();
  }

  @Test
  void lShapeMovesReturnTrue()
  {
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 4, 3)));
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 4, 1)));
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 3, 4)));
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 1, 0)));
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 0, 1)));
  }

  @Test
  void nonLShapeMovesReturnFalse()
  {
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 2, 2)));
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 2, 3)));
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 4, 4)));
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 3, 3)));
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 3, 2)));
  }
}
