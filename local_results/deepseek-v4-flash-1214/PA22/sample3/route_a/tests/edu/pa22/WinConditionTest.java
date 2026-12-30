package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WinConditionTest {

  // 05_win_condition-01
  @Test
  void testAllDestinationsContainBoxes() {
    GameState state = TestFixtures.state(5, 5, -1);
    Position d1 = TestFixtures.pos(1, 1);
    Position d2 = TestFixtures.pos(3, 1);
    state.getDestinations().add(d1);
    state.getDestinations().add(d2);
    TestFixtures.put(state, d1, TestFixtures.box(0));
    TestFixtures.put(state, d2, TestFixtures.box(0));

    assertTrue(state.isWin());
    assertInstanceOf(Box.class, state.getEntity(d1));
    assertInstanceOf(Box.class, state.getEntity(d2));
  }

  // 05_win_condition-02
  @Test
  void testOneDestinationEmpty() {
    GameState state = TestFixtures.state(5, 5, -1);
    Position d1 = TestFixtures.pos(1, 1);
    Position d2 = TestFixtures.pos(3, 1);
    state.getDestinations().add(d1);
    state.getDestinations().add(d2);
    Box box = TestFixtures.box(0);
    Empty empty = TestFixtures.empty();
    TestFixtures.put(state, d1, box);
    TestFixtures.put(state, d2, empty);

    assertFalse(state.isWin());
    assertTrue(state.getEntity(d1) == box);
    assertTrue(state.getEntity(d2) == empty);
  }

  // 05_win_condition-03
  @Test
  void testDestinationOccupiedByPlayer() {
    GameState state = TestFixtures.state(5, 5, -1);
    Position d1 = TestFixtures.pos(1, 1);
    Position d2 = TestFixtures.pos(3, 1);
    state.getDestinations().add(d1);
    state.getDestinations().add(d2);
    TestFixtures.put(state, d1, TestFixtures.player(0));
    TestFixtures.put(state, d2, TestFixtures.box(0));

    assertFalse(state.isWin());
  }
}
