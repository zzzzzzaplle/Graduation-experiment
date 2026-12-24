package edu.pa20;

import static edu.pa20.TestSupportTest.archer;
import static edu.pa20.TestSupportTest.knight;
import static edu.pa20.TestSupportTest.move;
import static edu.pa20.TestSupportTest.newGame;
import static edu.pa20.TestSupportTest.randomPlayer;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class KnightBlockRuleTest
{
  private Player p1;
  private Player p2;
  private JesonMor game;
  private KnightBlockRule rule;

  @BeforeEach
  void setUp()
  {
    p1 = randomPlayer("P1", Color.RED);
    p2 = randomPlayer("P2", Color.BLUE);
    game = newGame(5, 0, p1, p2);
    game.getBoard()[2][2] = knight(p1);
    rule = Pa20Factory.eINSTANCE.createKnightBlockRule();
  }

  @Test
  void unblockedLegSquaresAreValid()
  {
    assertTrue(rule.validate(game, move(2, 2, 4, 3)));
    assertTrue(rule.validate(game, move(2, 2, 0, 1)));
    assertTrue(rule.validate(game, move(2, 2, 1, 4)));
    assertTrue(rule.validate(game, move(2, 2, 3, 0)));
  }

  @Test
  void pieceOnHorizontalLegBlocksMoves()
  {
    game.getBoard()[3][2] = archer(p2);
    assertFalse(rule.validate(game, move(2, 2, 4, 3)));
    assertFalse(rule.validate(game, move(2, 2, 4, 1)));
    assertTrue(rule.validate(game, move(2, 2, 0, 1)));
    assertTrue(rule.validate(game, move(2, 2, 0, 3)));
  }

  @Test
  void pieceOnVerticalLegBlocksMoves()
  {
    game.getBoard()[2][3] = archer(p2);
    assertFalse(rule.validate(game, move(2, 2, 1, 4)));
    assertFalse(rule.validate(game, move(2, 2, 3, 4)));
    assertTrue(rule.validate(game, move(2, 2, 1, 0)));
    assertTrue(rule.validate(game, move(2, 2, 3, 0)));
  }

  @Test
  void invalidShapeIsRejected()
  {
    assertFalse(rule.validate(game, move(2, 2, 3, 2)));
    assertFalse(rule.validate(game, move(2, 2, 2, 2)));
    assertFalse(rule.validate(game, move(2, 2, 3, 3)));
  }
}
