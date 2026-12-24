package edu.pa20;

import static edu.pa20.TestSupportTest.knight;
import static edu.pa20.TestSupportTest.move;
import static edu.pa20.TestSupportTest.newGame;
import static edu.pa20.TestSupportTest.randomPlayer;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class VacantRuleTest
{
  private Player p1;
  private Player p2;
  private JesonMor game;
  private VacantRule rule;

  @BeforeEach
  void setUp()
  {
    p1 = randomPlayer("P1", Color.RED);
    p2 = randomPlayer("P2", Color.BLUE);
    game = newGame(5, 0, p1, p2);
    rule = Pa20Factory.eINSTANCE.createVacantRule();
  }

  @Test
  void destinationEmptyAndSourceOccupiedIsValid()
  {
    game.getBoard()[0][0] = knight(p1);
    assertTrue(rule.validate(game, move(0, 0, 2, 2)));
  }

  @Test
  void sourceEmptyAndDestinationOccupiedIsInvalid()
  {
    game.getBoard()[1][0] = knight(p2);
    assertFalse(rule.validate(game, move(3, 3, 1, 0)));
  }
}
