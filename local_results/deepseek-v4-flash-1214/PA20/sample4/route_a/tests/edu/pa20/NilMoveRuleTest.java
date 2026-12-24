package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NilMoveRuleTest
{
  private JesonMor game;
  private NilMoveRule rule;

  @BeforeEach
  void setUp()
  {
    ConsolePlayer p1 = TestSupport.player("Alice", Color.BLACK);
    ConsolePlayer p2 = TestSupport.player("Bob", Color.RED);
    game = TestSupport.game(5, 0, p1, p2);
    rule = TestSupport.F.createNilMoveRule();
  }

  @Test
  void distinctSquaresAreValid()
  {
    assertTrue(rule.validate(game, TestSupport.move(1, 1, 1, 2)));
    assertTrue(rule.validate(game, TestSupport.move(1, 1, 2, 1)));
  }

  @Test
  void sameSquareIsNilMoveAndInvalid()
  {
    assertFalse(rule.validate(game, TestSupport.move(2, 3, 2, 3)));
  }
}
