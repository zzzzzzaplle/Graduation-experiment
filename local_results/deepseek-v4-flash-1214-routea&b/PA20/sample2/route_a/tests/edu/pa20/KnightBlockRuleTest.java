package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class KnightBlockRuleTest
{
  @Test
  void unblockedLMoveIsAllowed()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    TestSupport.put(game, TestSupport.knight(p1), 2, 2);
    KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();

    assertTrue(rule.validate(game, TestSupport.move(2, 2, 4, 1)));
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 3, 4)));
  }

  @Test
  void pieceOnHorizontalTwoSquareAxisBlocksMove()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    TestSupport.put(game, TestSupport.knight(p1), 2, 2);
    TestSupport.put(game, TestSupport.archer(p1), 3, 2);
    KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();

    assertFalse(rule.validate(game, TestSupport.move(2, 2, 4, 1)));
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 4, 3)));
  }

  @Test
  void pieceOnVerticalTwoSquareAxisBlocksMove()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    TestSupport.put(game, TestSupport.knight(p1), 2, 2);
    TestSupport.put(game, TestSupport.archer(p2), 2, 3);
    KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();

    assertFalse(rule.validate(game, TestSupport.move(2, 2, 1, 4)));
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 3, 4)));
  }

  @Test
  void nonLShapedMoveIsAllowedRegardlessOfOccupancy()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    TestSupport.put(game, TestSupport.knight(p1), 2, 2);
    TestSupport.put(game, TestSupport.archer(p1), 3, 2);
    KnightBlockRule rule = Pa20Factory.eINSTANCE.createKnightBlockRule();

    assertTrue(rule.validate(game, TestSupport.move(2, 2, 3, 2)));
  }
}
