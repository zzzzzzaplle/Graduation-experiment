package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ArcherMoveRuleTest
{
  private Fixture fixture(int size)
  {
    Configuration cfg = TestSupport.config(size, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Piece[][] board = TestSupport.emptyBoard(size);
    JesonMor game = TestSupport.game(cfg, board, p1);
    ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();
    return new Fixture(game, board, rule, p1, p2);
  }

  private static final class Fixture
  {
    final JesonMor game;
    final Piece[][] board;
    final ArcherMoveRule rule;
    final Player p1;
    final Player p2;

    Fixture(JesonMor game, Piece[][] board, ArcherMoveRule rule, Player p1, Player p2)
    {
      this.game = game;
      this.board = board;
      this.rule = rule;
      this.p1 = p1;
      this.p2 = p2;
    }
  }

  @Test
  void clearOrthogonalNonCaptureReturnsTrue()
  {
    Fixture f = fixture(5);
    assertTrue(f.rule.validate(f.game, TestSupport.move(0, 0, 4, 0)));
    assertTrue(f.rule.validate(f.game, TestSupport.move(0, 0, 0, 4)));
    assertTrue(f.rule.validate(f.game, TestSupport.move(0, 0, 1, 0)));
  }

  @Test
  void nonOrthogonalMoveReturnsFalse()
  {
    Fixture f = fixture(5);
    assertFalse(f.rule.validate(f.game, TestSupport.move(0, 0, 2, 2)));
    assertFalse(f.rule.validate(f.game, TestSupport.move(1, 1, 2, 2)));
  }

  @Test
  void blockedNonCaptureReturnsFalse()
  {
    Fixture f = fixture(5);
    Archer blocker = Pa20Factory.eINSTANCE.createArcher();
    blocker.setPlayer(f.p2);
    f.board[2][0] = blocker;

    assertFalse(f.rule.validate(f.game, TestSupport.move(0, 0, 4, 0)));
    assertFalse(f.rule.validate(f.game, TestSupport.move(0, 0, 3, 0)));
  }

  @Test
  void captureWithOneScreenReturnsTrue()
  {
    Fixture f = fixture(5);
    Knight screen = Pa20Factory.eINSTANCE.createKnight();
    screen.setPlayer(f.p1);
    Archer target = Pa20Factory.eINSTANCE.createArcher();
    target.setPlayer(f.p2);
    f.board[2][0] = screen;
    f.board[4][0] = target;

    assertTrue(f.rule.validate(f.game, TestSupport.move(0, 0, 4, 0)));
  }

  @Test
  void captureWithoutScreenReturnsFalse()
  {
    Fixture f = fixture(5);
    Archer target = Pa20Factory.eINSTANCE.createArcher();
    target.setPlayer(f.p2);
    f.board[4][0] = target;

    assertFalse(f.rule.validate(f.game, TestSupport.move(0, 0, 4, 0)));
  }

  @Test
  void captureWithTwoScreensReturnsFalse()
  {
    Fixture f = fixture(7);
    Knight screen1 = Pa20Factory.eINSTANCE.createKnight();
    screen1.setPlayer(f.p1);
    Knight screen2 = Pa20Factory.eINSTANCE.createKnight();
    screen2.setPlayer(f.p2);
    Archer target = Pa20Factory.eINSTANCE.createArcher();
    target.setPlayer(f.p2);
    f.board[2][0] = screen1;
    f.board[4][0] = screen2;
    f.board[6][0] = target;

    assertFalse(f.rule.validate(f.game, TestSupport.move(0, 0, 6, 0)));
  }

  @Test
  void verticalCaptureWithOneScreenReturnsTrue()
  {
    Fixture f = fixture(5);
    Knight screen = Pa20Factory.eINSTANCE.createKnight();
    screen.setPlayer(f.p2);
    Archer target = Pa20Factory.eINSTANCE.createArcher();
    target.setPlayer(f.p2);
    f.board[3][2] = screen;
    f.board[3][4] = target;

    assertTrue(f.rule.validate(f.game, TestSupport.move(3, 1, 3, 4)));
  }
}
