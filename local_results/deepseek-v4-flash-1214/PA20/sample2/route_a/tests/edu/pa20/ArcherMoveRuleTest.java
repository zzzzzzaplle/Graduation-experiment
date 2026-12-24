package edu.pa20;

import static edu.pa20.TestSupportTest.archer;
import static edu.pa20.TestSupportTest.move;
import static edu.pa20.TestSupportTest.newGame;
import static edu.pa20.TestSupportTest.randomPlayer;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ArcherMoveRuleTest
{
  private Player p1;
  private Player p2;
  private JesonMor game;
  private ArcherMoveRule rule;

  @BeforeEach
  void setUp()
  {
    p1 = randomPlayer("P1", Color.RED);
    p2 = randomPlayer("P2", Color.BLUE);
    game = newGame(5, 0, p1, p2);
    game.getBoard()[0][0] = archer(p1);
    rule = Pa20Factory.eINSTANCE.createArcherMoveRule();
  }

  @Test
  void clearOrthogonalNonCaptureIsValid()
  {
    assertTrue(rule.validate(game, move(0, 0, 4, 0)));
    assertTrue(rule.validate(game, move(0, 0, 0, 4)));
    assertTrue(rule.validate(game, move(0, 0, 0, 1)));
  }

  @Test
  void nonOrthogonalMoveIsInvalid()
  {
    assertFalse(rule.validate(game, move(0, 0, 1, 1)));
    assertFalse(rule.validate(game, move(0, 0, 2, 3)));
  }

  @Test
  void obstructedNonCaptureMoveIsInvalid()
  {
    game.getBoard()[0][2] = archer(p2);
    assertFalse(rule.validate(game, move(0, 0, 0, 4)));
    assertTrue(rule.validate(game, move(0, 0, 0, 1)));
  }

  @Test
  void captureWithNoScreenIsInvalid()
  {
    game.getBoard()[2][0] = archer(p2);
    assertFalse(rule.validate(game, move(0, 0, 2, 0)));
  }

  @Test
  void captureWithExactlyOneScreenIsValid()
  {
    game.getBoard()[1][0] = archer(p1);
    game.getBoard()[2][0] = archer(p2);
    assertTrue(rule.validate(game, move(0, 0, 2, 0)));
  }

  @Test
  void captureWithTwoScreensIsInvalid()
  {
    game.getBoard()[1][0] = archer(p1);
    game.getBoard()[2][0] = archer(p1);
    game.getBoard()[3][0] = archer(p2);
    assertFalse(rule.validate(game, move(0, 0, 3, 0)));
  }
}
