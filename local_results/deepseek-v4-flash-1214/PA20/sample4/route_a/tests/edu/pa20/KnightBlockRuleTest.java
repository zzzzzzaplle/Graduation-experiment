package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class KnightBlockRuleTest
{
  private ConsolePlayer p1;
  private ConsolePlayer p2;
  private JesonMor game;
  private KnightBlockRule rule;

  @BeforeEach
  void setUp()
  {
    p1 = TestSupport.player("Alice", Color.BLACK);
    p2 = TestSupport.player("Bob", Color.RED);
    game = TestSupport.game(5, 0, p1, p2);
    rule = TestSupport.F.createKnightBlockRule();
    TestSupport.put(game, TestSupport.knight(p1), 0, 0);
  }

  @Test
  void unblockedKnightMoveIsValid()
  {
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 2, 1)));
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 1, 2)));
  }

  @Test
  void pieceOnHorizontalLegBlocksMove()
  {
    TestSupport.put(game, TestSupport.archer(p2), 1, 0);
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 2, 1)));
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 1, 2)));
  }

  @Test
  void pieceOnVerticalLegBlocksMove()
  {
    TestSupport.put(game, TestSupport.archer(p1), 0, 1);
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 1, 2)));
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 2, 1)));
  }

  @Test
  void unrelatedPieceDoesNotBlock()
  {
    TestSupport.put(game, TestSupport.archer(p2), 1, 1);
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 2, 1)));
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 1, 2)));
  }

  @Test
  void negativeDirectionLegBlockWorks()
  {
    JesonMor g = TestSupport.game(5, 0, p1, p2);
    TestSupport.put(g, TestSupport.knight(p1), 4, 4);
    TestSupport.put(g, TestSupport.archer(p2), 3, 4);

    assertFalse(rule.validate(g, TestSupport.move(4, 4, 2, 3)));
  }
}
