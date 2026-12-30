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
    ConsolePlayer p1 = TestSupport.player("Alice", Color.BLACK);
    ConsolePlayer p2 = TestSupport.player("Bob", Color.RED);
    game = TestSupport.game(5, 0, p1, p2);
    rule = TestSupport.F.createKnightMoveRule();
  }

  @Test
  void validLShapesAreAccepted()
  {
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 4, 3)));
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 3, 4)));
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 0, 1)));
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 1, 0)));
  }

  @Test
  void nonLShapesAreRejected()
  {
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 3, 3)));
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 4, 4)));
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 4, 2)));
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 2, 5)));
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 5, 3)));
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 2, 2)));
  }
}
