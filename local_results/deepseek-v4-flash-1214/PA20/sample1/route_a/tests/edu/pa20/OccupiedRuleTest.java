package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OccupiedRuleTest
{
  @Test
  void occupiedSourceReturnsTrue()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Piece[][] board = TestSupport.emptyBoard(5);
    Knight knight = Pa20Factory.eINSTANCE.createKnight();
    knight.setPlayer(p1);
    board[0][0] = knight;
    JesonMor game = TestSupport.game(cfg, board, p1);

    OccupiedRule rule = Pa20Factory.eINSTANCE.createOccupiedRule();
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 2, 2)));
  }

  @Test
  void emptySourceReturnsFalse()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Piece[][] board = TestSupport.emptyBoard(5);
    JesonMor game = TestSupport.game(cfg, board, p1);

    OccupiedRule rule = Pa20Factory.eINSTANCE.createOccupiedRule();
    assertFalse(rule.validate(game, TestSupport.move(1, 1, 2, 2)));
  }

  @Test
  void emptySourceEvenWithOccupiedDestinationReturnsFalse()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Piece[][] board = TestSupport.emptyBoard(5);
    Archer archer = Pa20Factory.eINSTANCE.createArcher();
    archer.setPlayer(p1);
    board[2][2] = archer;
    JesonMor game = TestSupport.game(cfg, board, p1);

    OccupiedRule rule = Pa20Factory.eINSTANCE.createOccupiedRule();
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 2, 2)));
  }
}
