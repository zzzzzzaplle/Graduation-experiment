package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class ArcherMoveRuleTest
{
  @Test
  void clearOrthogonalMovesAreAllowedAndNonOrthogonalRejected()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    TestSupport.put(game, TestSupport.archer(p1), 2, 2);
    ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

    assertTrue(rule.validate(game, TestSupport.move(2, 2, 2, 4)));
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 0, 2)));
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 2, 0)));
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 2, 2)));
    assertFalse(rule.validate(game, TestSupport.move(2, 2, 4, 4)));
  }

  @Test
  void blockedNonCapturingPathIsRejected()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    TestSupport.put(game, TestSupport.archer(p1), 2, 2);
    TestSupport.put(game, TestSupport.knight(p1), 3, 2);
    ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

    assertFalse(rule.validate(game, TestSupport.move(2, 2, 4, 2)));
    assertTrue(rule.validate(game, TestSupport.move(2, 2, 2, 4)));
  }

  @Test
  void captureWithExactlyOneScreenIsAllowed()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    TestSupport.put(game, TestSupport.archer(p1), 2, 2);
    TestSupport.put(game, TestSupport.knight(p1), 3, 2);
    TestSupport.put(game, TestSupport.knight(p2), 4, 2);
    ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

    assertTrue(rule.validate(game, TestSupport.move(2, 2, 4, 2)));
  }

  @Test
  void occupiedDestinationWithOneScreenIsValidatedEvenIfFriendly()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    TestSupport.put(game, TestSupport.archer(p1), 2, 2);
    TestSupport.put(game, TestSupport.knight(p1), 3, 2);
    TestSupport.put(game, TestSupport.knight(p1), 4, 2);
    ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

    assertTrue(rule.validate(game, TestSupport.move(2, 2, 4, 2)));
  }

  @Test
  void captureWithTwoScreensIsRejected()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(7, 0, p1, p2);
    TestSupport.put(game, TestSupport.archer(p1), 0, 3);
    TestSupport.put(game, TestSupport.knight(p1), 1, 3);
    TestSupport.put(game, TestSupport.knight(p1), 2, 3);
    TestSupport.put(game, TestSupport.knight(p2), 3, 3);
    ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

    assertFalse(rule.validate(game, TestSupport.move(0, 3, 3, 3)));
  }

  @Test
  void captureWithZeroScreensIsRejected()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(5, 0, p1, p2);
    TestSupport.put(game, TestSupport.archer(p1), 2, 2);
    TestSupport.put(game, TestSupport.knight(p2), 3, 2);
    ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

    assertFalse(rule.validate(game, TestSupport.move(2, 2, 3, 2)));
  }

  @Test
  void emptyDestinationWithInterveningPieceIsRejected()
  {
    Player p1 = TestSupport.player("P1");
    Player p2 = TestSupport.player("P2");
    JesonMor game = TestSupport.game(7, 0, p1, p2);
    TestSupport.put(game, TestSupport.archer(p1), 0, 3);
    TestSupport.put(game, TestSupport.knight(p1), 1, 3);
    ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

    assertFalse(rule.validate(game, TestSupport.move(0, 3, 3, 3)));
  }
}
