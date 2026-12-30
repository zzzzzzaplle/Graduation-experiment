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
    ConsolePlayer p1 = TestSupport.player("Alice", Color.BLACK);
    ConsolePlayer p2 = TestSupport.player("Bob", Color.RED);
    game = TestSupport.game(5, 0, p1, p2);
    rule = TestSupport.F.createOutOfBoundaryRule();
  }

  @Test
  void endpointsInsideBoardAreValid()
  {
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 4, 4)));
    assertTrue(rule.validate(game, TestSupport.move(4, 0, 0, 4)));
  }

  @Test
  void destinationOutsideBoardIsInvalid()
  {
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 5, 0)));
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 0, 5)));
    assertFalse(rule.validate(game, TestSupport.move(0, 0, -1, 0)));
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 0, -1)));
  }

  @Test
  void sourceOutsideBoardIsInvalid()
  {
    assertFalse(rule.validate(game, TestSupport.move(5, 0, 0, 0)));
    assertFalse(rule.validate(game, TestSupport.move(0, -1, 0, 0)));
  }
}
