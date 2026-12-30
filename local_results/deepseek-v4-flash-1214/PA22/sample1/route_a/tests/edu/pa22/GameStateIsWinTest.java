package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class GameStateIsWinTest {

  @Test
  void test10_gamestate_iswin_01_destinationNotOccupiedByBox() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.box(0));
    TestFixtures.put(entities, 2, 1, TestFixtures.empty());
    TestFixtures.put(entities, 3, 1, TestFixtures.player(0));
    GameState state = TestFixtures.state(5, 3, 1, entities,
        TestFixtures.pos(1, 1), TestFixtures.pos(2, 1));

    assertFalse(state.isWin());
  }

  @Test
  void test10_gamestate_iswin_02_allDestinationsOccupiedByBoxes() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 1, 1, TestFixtures.box(0));
    TestFixtures.put(entities, 2, 1, TestFixtures.box(0));
    TestFixtures.put(entities, 3, 1, TestFixtures.player(0));
    GameState state = TestFixtures.state(5, 3, 1, entities,
        TestFixtures.pos(1, 1), TestFixtures.pos(2, 1));

    assertTrue(state.isWin());
  }
}
