package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class GameStateMoveTest {

  @Test
  void test07_gamestate_move_01_boxIntoEmpty() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    Box box = TestFixtures.box(0);
    TestFixtures.put(entities, 1, 1, box);
    TestFixtures.put(entities, 2, 1, TestFixtures.empty());
    Position destination = TestFixtures.pos(2, 2);
    GameState state = TestFixtures.state(3, 3, 2, entities, destination);
    Position from = TestFixtures.pos(1, 1);
    Position to = TestFixtures.pos(2, 1);

    state.move(from, to);

    assertSame(box, state.getEntity(to));
    assertEquals(0, ((Box) state.getEntity(to)).getPlayerId());
    assertInstanceOf(Empty.class, state.getEntity(from));
    assertEquals(to, TestFixtures.moves(state).get(from));
    assertEquals(1, state.getDestinations().size());
    assertEquals(destination, state.getDestinations().get(0));
    assertEquals(2, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
  }

  @Test
  void test07_gamestate_move_02_playerIntoEmpty() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    Player player = TestFixtures.player(0);
    TestFixtures.put(entities, 1, 1, player);
    TestFixtures.put(entities, 2, 1, TestFixtures.empty());
    Position destination = TestFixtures.pos(2, 2);
    GameState state = TestFixtures.state(3, 3, 3, entities, destination);
    Position from = TestFixtures.pos(1, 1);
    Position to = TestFixtures.pos(2, 1);

    state.move(from, to);

    assertSame(player, state.getEntity(to));
    assertEquals(0, ((Player) state.getEntity(to)).getId());
    assertInstanceOf(Empty.class, state.getEntity(from));
    assertEquals(to, TestFixtures.moves(state).get(from));
    assertEquals(1, state.getDestinations().size());
    assertEquals(destination, state.getDestinations().get(0));
    assertEquals(3, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
  }
}
