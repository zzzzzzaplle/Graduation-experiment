package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class VacantRuleTest
{
  @Test
  void destinationEmptyReturnsTrue()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Piece[][] board = TestSupport.emptyBoard(5);
    Archer source = Pa20Factory.eINSTANCE.createArcher();
    source.setPlayer(p1);
    board[0][0] = source;
    Knight enemy = Pa20Factory.eINSTANCE.createKnight();
    enemy.setPlayer(p2);
    board[4][4] = enemy;
    JesonMor game = TestSupport.game(cfg, board, p1);

    VacantRule rule = Pa20Factory.eINSTANCE.createVacantRule();
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 2, 2)));
  }

  @Test
  void destinationOccupiedByEnemyReturnsFalse()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Player p2 = cfg.getPlayers().get(1);
    Piece[][] board = TestSupport.emptyBoard(5);
    Archer source = Pa20Factory.eINSTANCE.createArcher();
    source.setPlayer(p1);
    board[0][0] = source;
    Knight enemy = Pa20Factory.eINSTANCE.createKnight();
    enemy.setPlayer(p2);
    board[4][4] = enemy;
    JesonMor game = TestSupport.game(cfg, board, p1);

    VacantRule rule = Pa20Factory.eINSTANCE.createVacantRule();
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 4, 4)));
  }

  @Test
  void destinationOccupiedByFriendlyReturnsFalse()
  {
    Configuration cfg = TestSupport.config(5, 0);
    Player p1 = cfg.getPlayers().get(0);
    Piece[][] board = TestSupport.emptyBoard(5);
    Archer source = Pa20Factory.eINSTANCE.createArcher();
    source.setPlayer(p1);
    board[0][0] = source;
    Knight friendly = Pa20Factory.eINSTANCE.createKnight();
    friendly.setPlayer(p1);
    board[4][4] = friendly;
    JesonMor game = TestSupport.game(cfg, board, p1);

    VacantRule rule = Pa20Factory.eINSTANCE.createVacantRule();
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 4, 4)));
  }
}
