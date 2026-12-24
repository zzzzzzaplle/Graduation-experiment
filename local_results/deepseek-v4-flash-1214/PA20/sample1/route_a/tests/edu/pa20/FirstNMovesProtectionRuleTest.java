package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FirstNMovesProtectionRuleTest
{
  private Fixture fixture(int protection)
  {
    Configuration cfg = TestSupport.config(5, protection);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Piece[][] board = TestSupport.emptyBoard(5);
    Archer mover = Pa20Factory.eINSTANCE.createArcher();
    mover.setPlayer(p1);
    Knight target = Pa20Factory.eINSTANCE.createKnight();
    target.setPlayer(p2);
    board[0][0] = mover;
    board[2][2] = target;
    JesonMor game = TestSupport.game(cfg, board, p1);
    FirstNMovesProtectionRule rule = Pa20Factory.eINSTANCE.createFirstNMovesProtectionRule();
    rule.setNumProtectedMoves(protection);
    return new Fixture(game, rule);
  }

  private static final class Fixture
  {
    final JesonMor game;
    final FirstNMovesProtectionRule rule;

    Fixture(JesonMor game, FirstNMovesProtectionRule rule)
    {
      this.game = game;
      this.rule = rule;
    }
  }

  @Test
  void captureDuringProtectionReturnsFalse()
  {
    Fixture f = fixture(3);
    f.game.setNumMoves(0);
    assertFalse(f.rule.validate(f.game, TestSupport.move(0, 0, 2, 2)));

    f.game.setNumMoves(2);
    assertFalse(f.rule.validate(f.game, TestSupport.move(0, 0, 2, 2)));
  }

  @Test
  void captureAfterProtectionReturnsTrue()
  {
    Fixture f = fixture(3);
    f.game.setNumMoves(3);
    assertTrue(f.rule.validate(f.game, TestSupport.move(0, 0, 2, 2)));

    f.game.setNumMoves(4);
    assertTrue(f.rule.validate(f.game, TestSupport.move(0, 0, 2, 2)));
  }

  @Test
  void nonCaptureDuringProtectionReturnsTrue()
  {
    Fixture f = fixture(3);
    f.game.setNumMoves(0);
    assertTrue(f.rule.validate(f.game, TestSupport.move(0, 0, 0, 2)));
    assertTrue(f.rule.validate(f.game, TestSupport.move(0, 0, 1, 0)));
  }

  @Test
  void zeroProtectionAllowsCaptureImmediately()
  {
    Fixture f = fixture(0);
    f.game.setNumMoves(0);
    assertTrue(f.rule.validate(f.game, TestSupport.move(0, 0, 2, 2)));
  }
}
