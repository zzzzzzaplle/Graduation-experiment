package edu.pa20;

import static edu.pa20.TestSupportTest.move;
import static edu.pa20.TestSupportTest.newGame;
import static edu.pa20.TestSupportTest.randomPlayer;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class NilMoveRuleTest
{
  private JesonMor game;
  private NilMoveRule rule;

  @BeforeEach
  void setUp()
  {
    Player p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    game = newGame(5, 0, p1, p2);
    rule = Pa20Factory.eINSTANCE.createNilMoveRule();
  }

  @Test
  void differentPlacesAreValid()
  {
    assertTrue(rule.validate(game, move(0, 0, 1, 1)));
    assertTrue(rule.validate(game, move(2, 2, 2, 1)));
    assertTrue(rule.validate(game, move(2, 2, 3, 2)));
  }

  @Test
  void equalSourceAndDestinationAreInvalid()
  {
    assertFalse(rule.validate(game, move(2, 2, 2, 2)));
    assertFalse(rule.validate(game, move(0, 4, 0, 4)));
  }
}
