package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class KnightBlockRuleTest
{
  private BlockFixture fixture(int size, int protection)
  {
    Configuration cfg = TestSupport.config(size, protection);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Piece[][] board = TestSupport.emptyBoard(size);
    JesonMor game = TestSupport.game(cfg, board, p1);
    return new BlockFixture(game, board, p1, p2);
  }

  private static final class BlockFixture
  {
    final JesonMor game;
    final Piece[][] board;
    final Player p1;
    final Player p2;

    BlockFixture(JesonMor game, Piece[][] board, Player p1, Player p2)
    {
      this.game = game;
      this.board = board;
      this.p1 = p1;
      this.p2 = p2;
    }
  }

  @Test
  void emptyLegSquareReturnsTrue()
  {
    BlockFixture f = fixture(7, 0);
    KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();

    assertTrue(rule.validate(f.game, TestSupport.move(2, 2, 4, 3)));
    assertTrue(rule.validate(f.game, TestSupport.move(2, 2, 3, 4)));
  }

  @Test
  void occupiedLegAlongXAxisReturnsFalse()
  {
    BlockFixture f = fixture(7, 0);
    Archer blocker = Pa20Factory.eINSTANCE.createArcher();
    blocker.setPlayer(f.p2);
    f.board[3][2] = blocker;
    KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();

    assertFalse(rule.validate(f.game, TestSupport.move(2, 2, 4, 3)));
    assertFalse(rule.validate(f.game, TestSupport.move(2, 2, 4, 1)));
  }

  @Test
  void occupiedLegAlongYAxisReturnsFalse()
  {
    BlockFixture f = fixture(7, 0);
    Archer blocker = Pa20Factory.eINSTANCE.createArcher();
    blocker.setPlayer(f.p2);
    f.board[2][3] = blocker;
    KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();

    assertFalse(rule.validate(f.game, TestSupport.move(2, 2, 3, 4)));
    assertFalse(rule.validate(f.game, TestSupport.move(2, 2, 1, 4)));
  }

  @Test
  void nonLShapeMoveAlwaysReturnsTrueEvenWhenAdjacentOccupied()
  {
    BlockFixture f = fixture(7, 0);
    Archer blocker = Pa20Factory.eINSTANCE.createArcher();
    blocker.setPlayer(f.p2);
    f.board[3][2] = blocker;
    KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();

    assertTrue(rule.validate(f.game, TestSupport.move(2, 2, 3, 2)));
    assertTrue(rule.validate(f.game, TestSupport.move(2, 2, 2, 4)));
    assertTrue(rule.validate(f.game, TestSupport.move(2, 2, 2, 2)));
  }
}
