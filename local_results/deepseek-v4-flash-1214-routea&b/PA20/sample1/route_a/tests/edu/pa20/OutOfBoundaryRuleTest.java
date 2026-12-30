package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OutOfBoundaryRuleTest
{
  private JesonMor game;
  private OutOfBoundaryRule rule;

  @BeforeEach
  void setUp()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Piece[][] board = TestSupport.emptyBoard(5);
    game = TestSupport.game(cfg, board, p1);
    rule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();
  }

  @Test
  void endpointsInsideBoardReturnTrue()
  {
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 4, 4)));
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 0, 0)));
    assertTrue(rule.validate(game, TestSupport.move(4, 0, 0, 4)));
  }

  @Test
  void destinationOutsideBoardReturnsFalse()
  {
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 5, 0)));
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 0, 5)));
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 2, -1)));
  }

  @Test
  void sourceOutsideBoardReturnsFalse()
  {
    assertFalse(rule.validate(game, TestSupport.move(-1, 0, 2, 2)));
    assertFalse(rule.validate(game, TestSupport.move(0, 5, 2, 2)));
    assertFalse(rule.validate(game, TestSupport.move(5, 5, 2, 2)));
  }
}
