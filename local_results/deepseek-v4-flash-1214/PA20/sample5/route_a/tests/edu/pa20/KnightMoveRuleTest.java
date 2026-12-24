package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class KnightMoveRuleTest
{
  private JesonMor minimalGame()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    return TestSupport.game(5, 0, p1, p2);
  }

  @Test
  void allEightLShapesAreAccepted()
  {
    JesonMor game = minimalGame();
    KnightMoveRule rule = Pa20Factory.eINSTANCE.createKnightMoveRule();
    int[][] offsets = {
        {2, 1}, {1, 2}, {-1, 2}, {-2, 1}, {-2, -1}, {-1, -2}, {1, -2}, {2, -1}
    };
    for (int[] o : offsets)
    {
      assertTrue(rule.validate(game, TestSupport.move(2, 2, 2 + o[0], 2 + o[1])),
          "Expected valid for offset " + o[0] + "," + o[1]);
    }
  }

  @Test
  void nonLShapedMovesAreRejected()
  {
    JesonMor game = minimalGame();
    KnightMoveRule rule = Pa20Factory.eINSTANCE.createKnightMoveRule();
    int[][] offsets = {
        {0, 0}, {1, 1}, {2, 2}, {3, 1}, {1, 3}, {0, 1}, {1, 0}, {2, 0}, {0, 2}
    };
    for (int[] o : offsets)
    {
      assertFalse(rule.validate(game, TestSupport.move(2, 2, 2 + o[0], 2 + o[1])),
          "Expected invalid for offset " + o[0] + "," + o[1]);
    }
  }
}
