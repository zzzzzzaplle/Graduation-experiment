package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VacantRuleTest
{
  private ConsolePlayer p1;
  private ConsolePlayer p2;
  private JesonMor game;
  private VacantRule rule;

  @BeforeEach
  void setUp()
  {
    p1 = TestSupport.player("Alice", Color.BLACK);
    p2 = TestSupport.player("Bob", Color.RED);
    game = TestSupport.game(5, 0, p1, p2);
    rule = TestSupport.F.createVacantRule();
    TestSupport.put(game, TestSupport.knight(p1), 0, 0);
  }

  @Test
  void vacantDestinationIsValid()
  {
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 2, 2)));
  }

  @Test
  void destinationWithOpponentPieceIsValid()
  {
    TestSupport.put(game, TestSupport.knight(p2), 2, 2);
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 2, 2)));
  }

  @Test
  void destinationWithFriendlyPieceIsInvalid()
  {
    TestSupport.put(game, TestSupport.archer(p1), 2, 2);
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 2, 2)));
  }

  @Test
  void validateDoesNotMutateBoard()
  {
    Piece[][] before = TestSupport.copyBoard(game.getBoard(), 5);
    rule.validate(game, TestSupport.move(0, 0, 2, 2));
    for (int x = 0; x < 5; x++)
    {
      for (int y = 0; y < 5; y++)
      {
        assertTrue(before[x][y] == game.getPiece(x, y));
      }
    }
  }
}
