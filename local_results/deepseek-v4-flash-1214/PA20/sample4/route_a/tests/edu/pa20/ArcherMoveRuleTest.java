package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ArcherMoveRuleTest
{
  private ConsolePlayer p1;
  private ConsolePlayer p2;
  private ArcherMoveRule rule;

  @BeforeEach
  void setUp()
  {
    p1 = TestSupport.player("Alice", Color.BLACK);
    p2 = TestSupport.player("Bob", Color.RED);
    rule = TestSupport.F.createArcherMoveRule();
  }

  private JesonMor emptyGameWithArcher(int x, int y)
  {
    JesonMor game = TestSupport.game(7, 0, p1, p2);
    TestSupport.put(game, TestSupport.archer(p1), x, y);
    return game;
  }

  @Test
  void orthogonalClearPathToEmptySquareIsValid()
  {
    JesonMor game = emptyGameWithArcher(0, 0);
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 0, 3)));
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 3, 0)));
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 1, 0)));
  }

  @Test
  void nonOrthogonalMovesAreInvalid()
  {
    JesonMor game = emptyGameWithArcher(0, 0);
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 3, 3)));
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 2, 3)));
  }

  @Test
  void capturingWithZeroScreensIsInvalid()
  {
    JesonMor game = emptyGameWithArcher(0, 0);
    TestSupport.put(game, TestSupport.knight(p2), 0, 1);
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 0, 1)));
  }

  @Test
  void capturingWithExactlyOneScreenIsValid()
  {
    JesonMor game = emptyGameWithArcher(0, 0);
    TestSupport.put(game, TestSupport.knight(p1), 0, 1);
    TestSupport.put(game, TestSupport.knight(p2), 0, 3);
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 0, 3)));
  }

  @Test
  void horizontalCapturingWithExactlyOneScreenIsValid()
  {
    JesonMor game = emptyGameWithArcher(0, 0);
    TestSupport.put(game, TestSupport.knight(p1), 2, 0);
    TestSupport.put(game, TestSupport.knight(p2), 5, 0);
    assertTrue(rule.validate(game, TestSupport.move(0, 0, 5, 0)));
  }

  @Test
  void capturingWithTwoScreensIsInvalid()
  {
    JesonMor game = emptyGameWithArcher(0, 0);
    TestSupport.put(game, TestSupport.knight(p1), 0, 1);
    TestSupport.put(game, TestSupport.knight(p2), 0, 2);
    TestSupport.put(game, TestSupport.knight(p2), 0, 3);
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 0, 3)));
  }

  @Test
  void nonCapturingMoveWithBlockedPathIsInvalid()
  {
    JesonMor game = emptyGameWithArcher(0, 0);
    TestSupport.put(game, TestSupport.knight(p1), 0, 1);
    assertFalse(rule.validate(game, TestSupport.move(0, 0, 0, 3)));
  }

  @Test
  void reverseDirectionScreenIsCounted()
  {
    JesonMor game = emptyGameWithArcher(0, 3);
    TestSupport.put(game, TestSupport.knight(p2), 0, 1);
    TestSupport.put(game, TestSupport.knight(p2), 0, 0);
    assertTrue(rule.validate(game, TestSupport.move(0, 3, 0, 0)));
  }
}
