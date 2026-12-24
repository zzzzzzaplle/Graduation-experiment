package edu.pa20;

import static edu.pa20.TestSupportTest.archer;
import static edu.pa20.TestSupportTest.move;
import static edu.pa20.TestSupportTest.newGame;
import static edu.pa20.TestSupportTest.randomPlayer;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class FirstNMovesProtectionRuleTest
{
  private Player p1;
  private Player p2;
  private JesonMor game;
  private FirstNMovesProtectionRule rule;

  @BeforeEach
  void setUp()
  {
    p1 = randomPlayer("P1", Color.RED);
    p2 = randomPlayer("P2", Color.BLUE);
    game = newGame(5, 2, p1, p2);
    game.getBoard()[2][2] = archer(p2);
    rule = Pa20Factory.eINSTANCE.createFirstNMovesProtectionRule();
    rule.setNumProtectedMoves(2);
  }

  @Test
  void captureIsForbiddenWhileProtectionActive()
  {
    game.setNumMoves(0);
    assertFalse(rule.validate(game, move(0, 0, 2, 2)));
    game.setNumMoves(1);
    assertFalse(rule.validate(game, move(0, 0, 2, 2)));
  }

  @Test
  void nonCaptureIsAllowedWhileProtectionActive()
  {
    game.setNumMoves(0);
    assertTrue(rule.validate(game, move(0, 0, 1, 1)));
    game.setNumMoves(1);
    assertTrue(rule.validate(game, move(0, 0, 1, 1)));
  }

  @Test
  void captureIsAllowedOnceProtectionIsOver()
  {
    game.setNumMoves(2);
    assertTrue(rule.validate(game, move(0, 0, 2, 2)));
    game.setNumMoves(3);
    assertTrue(rule.validate(game, move(0, 0, 2, 2)));
  }
}
