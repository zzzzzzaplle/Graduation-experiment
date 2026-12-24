package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OccupiedRuleTest
{
  private ConsolePlayer p1;
  private ConsolePlayer p2;
  private JesonMor game;
  private OccupiedRule rule;

  @BeforeEach
  void setUp()
  {
    p1 = TestSupport.player("Alice", Color.BLACK);
    p2 = TestSupport.player("Bob", Color.RED);
    game = TestSupport.game(5, 0, p1, p2);
    rule = TestSupport.F.createOccupiedRule();
    TestSupport.put(game, TestSupport.knight(p1), 1, 1);
  }

  @Test
  void occupiedSourceIsValid()
  {
    assertTrue(rule.validate(game, TestSupport.move(1, 1, 2, 2)));
  }

  @Test
  void emptySourceIsInvalid()
  {
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 1, 1)));
  }

  @Test
  void sourceWithOpponentPieceIsOccupied()
  {
    TestSupport.put(game, TestSupport.archer(p2), 3, 3);
    assertTrue(rule.validate(game, TestSupport.move(3, 3, 2, 2)));
  }
}
