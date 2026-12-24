package edu.pa20;

import static edu.pa20.TestSupportTest.move;
import static edu.pa20.TestSupportTest.newGame;
import static edu.pa20.TestSupportTest.randomPlayer;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class OutOfBoundaryRuleTest
{
  private JesonMor game;
  private OutOfBoundaryRule rule;

  @BeforeEach
  void setUp()
  {
    Player p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    game = newGame(5, 0, p1, p2);
    rule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();
  }

  @Test
  void endpointsInsideBoardAreValid()
  {
    assertTrue(rule.validate(game, move(0, 0, 4, 4)));
    assertTrue(rule.validate(game, move(4, 4, 0, 0)));
    assertTrue(rule.validate(game, move(2, 3, 2, 3)));
  }

  @Test
  void sourceOutsideBoardIsInvalid()
  {
    assertFalse(rule.validate(game, move(-1, 0, 2, 2)));
    assertFalse(rule.validate(game, move(0, -1, 2, 2)));
    assertFalse(rule.validate(game, move(5, 2, 2, 2)));
    assertFalse(rule.validate(game, move(2, 5, 2, 2)));
  }

  @Test
  void destinationOutsideBoardIsInvalid()
  {
    assertFalse(rule.validate(game, move(2, 2, -1, 0)));
    assertFalse(rule.validate(game, move(2, 2, 0, -1)));
    assertFalse(rule.validate(game, move(2, 2, 5, 0)));
    assertFalse(rule.validate(game, move(2, 2, 0, 5)));
  }
}
