package edu.pa20;

import static edu.pa20.TestSupportTest.move;
import static edu.pa20.TestSupportTest.newGame;
import static edu.pa20.TestSupportTest.randomPlayer;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class KnightMoveRuleTest
{
  private JesonMor game;
  private KnightMoveRule rule;

  @BeforeEach
  void setUp()
  {
    Player p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    game = newGame(5, 0, p1, p2);
    rule = Pa20Factory.eINSTANCE.createKnightMoveRule();
  }

  @Test
  void allKnightLShapesAreValid()
  {
    assertTrue(rule.validate(game, move(2, 2, 0, 1)));
    assertTrue(rule.validate(game, move(2, 2, 0, 3)));
    assertTrue(rule.validate(game, move(2, 2, 1, 0)));
    assertTrue(rule.validate(game, move(2, 2, 1, 4)));
    assertTrue(rule.validate(game, move(2, 2, 3, 0)));
    assertTrue(rule.validate(game, move(2, 2, 3, 4)));
    assertTrue(rule.validate(game, move(2, 2, 4, 1)));
    assertTrue(rule.validate(game, move(2, 2, 4, 3)));
  }

  @Test
  void nonLShapedMovesAreInvalid()
  {
    assertFalse(rule.validate(game, move(2, 2, 3, 2)));
    assertFalse(rule.validate(game, move(2, 2, 2, 3)));
    assertFalse(rule.validate(game, move(2, 2, 3, 3)));
    assertFalse(rule.validate(game, move(2, 2, 4, 2)));
    assertFalse(rule.validate(game, move(2, 2, 2, 2)));
    assertFalse(rule.validate(game, move(2, 2, 3, 1)));
  }

  @Test
  void nullMoveIsInvalid()
  {
    assertFalse(rule.validate(game, null));
  }
}
