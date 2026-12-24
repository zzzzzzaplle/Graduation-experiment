package edu.pa20;

import static edu.pa20.TestSupportTest.knight;
import static edu.pa20.TestSupportTest.move;
import static edu.pa20.TestSupportTest.newGame;
import static edu.pa20.TestSupportTest.randomPlayer;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class OccupiedRuleTest
{
  private Player p1;
  private Player p2;
  private JesonMor game;
  private OccupiedRule rule;

  @BeforeEach
  void setUp()
  {
    p1 = randomPlayer("P1", Color.RED);
    p2 = randomPlayer("P2", Color.BLUE);
    game = newGame(5, 0, p1, p2);
    rule = Pa20Factory.eINSTANCE.createOccupiedRule();
  }

  @Test
  void moveFromOccupiedSourceToEmptyDestinationIsValid()
  {
    game.getBoard()[0][0] = knight(p1);
    assertTrue(rule.validate(game, move(0, 0, 2, 2)));
  }

  @Test
  void moveFromOccupiedSourceToEnemyDestinationIsValid()
  {
    game.getBoard()[0][0] = knight(p1);
    game.getBoard()[1][0] = knight(p2);
    assertTrue(rule.validate(game, move(0, 0, 1, 0)));
  }

  @Test
  void moveFromOccupiedSourceToFriendlyDestinationIsInvalid()
  {
    game.getBoard()[0][0] = knight(p1);
    game.getBoard()[4][4] = knight(p1);
    assertFalse(rule.validate(game, move(0, 0, 4, 4)));
  }
}
