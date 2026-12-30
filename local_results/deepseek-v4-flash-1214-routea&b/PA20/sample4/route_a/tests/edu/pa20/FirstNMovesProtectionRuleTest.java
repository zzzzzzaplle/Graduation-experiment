package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FirstNMovesProtectionRuleTest
{
  private ConsolePlayer p1;
  private ConsolePlayer p2;
  private JesonMor game;
  private FirstNMovesProtectionRule rule;

  @BeforeEach
  void setUp()
  {
    p1 = TestSupport.player("Alice", Color.BLACK);
    p2 = TestSupport.player("Bob", Color.RED);
    game = TestSupport.game(5, 0, p1, p2);
    rule = TestSupport.F.createFirstNMovesProtectionRule();
    TestSupport.put(game, TestSupport.knight(p1), 0, 0);
    TestSupport.put(game, TestSupport.knight(p2), 2, 2);
  }

  @Test
  void emptyDestinationAllowedDuringProtection()
  {
    rule.setNumProtectedMoves(5);
    game.setNumMoves(0);
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 1, 1)));
  }

  @Test
  void occupiedDestinationRejectedWhileProtectionActive()
  {
    rule.setNumProtectedMoves(5);
    game.setNumMoves(0);
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 2, 2)));

    game.setNumMoves(4);
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 2, 2)));
  }

  @Test
  void occupiedDestinationAllowedOnceProtectionInactive()
  {
    rule.setNumProtectedMoves(5);
    game.setNumMoves(5);
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 2, 2)));

    game.setNumMoves(6);
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 2, 2)));
  }

  @Test
  void zeroProtectedMovesMeansNoProtection()
  {
    rule.setNumProtectedMoves(0);
    game.setNumMoves(0);
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 2, 2)));
  }

  @Test
  void ruleUsesItsOwnProtectedMoveCount()
  {
    rule.setNumProtectedMoves(3);
    game.setNumMoves(1);
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 2, 2)));
    game.setNumMoves(2);
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 2, 2)));
    game.setNumMoves(3);
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 2, 2)));
  }
}
