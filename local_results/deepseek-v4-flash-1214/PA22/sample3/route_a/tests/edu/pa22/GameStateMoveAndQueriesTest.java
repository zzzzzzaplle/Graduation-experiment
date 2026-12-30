package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class GameStateMoveAndQueriesTest {

  // 03_game_state_move_and_queries-01
  @Test
  void testPlayerMoveAndQueries() {
    GameState state = TestFixtures.state(5, 5, 3);
    Position playerFrom = TestFixtures.pos(1, 1);
    Position playerTo = TestFixtures.pos(2, 1);
    TestFixtures.put(state, playerFrom, TestFixtures.player(0));
    TestFixtures.put(state, playerTo, TestFixtures.empty());

    state.move(playerFrom, playerTo);

    Entity atPlayerTo = state.getEntity(playerTo);
    assertInstanceOf(Player.class, atPlayerTo);
    assertEquals(0, ((Player) atPlayerTo).getId());
    assertInstanceOf(Empty.class, state.getEntity(playerFrom));
    assertNotNull(state.getCurrentTransition().getMoves());
    assertEquals(1, state.getCurrentTransition().getMoves().size());
    assertEquals(playerTo, state.getCurrentTransition().getMoves().get(playerFrom));
    assertEquals(3, state.getUndoQuota());

    Position found = state.getPlayerPositionById(0);
    assertNotNull(found);
    assertEquals(playerTo, found);
    assertEquals(playerTo.getX(), found.getX());
    assertEquals(playerTo.getY(), found.getY());

    EList<Position> allPositions = state.getAllPlayerPositions();
    assertEquals(1, allPositions.size());
    assertTrue(allPositions.contains(playerTo));
    assertFalse(allPositions.contains(playerFrom));

    Entity entity = state.getEntity(playerTo);
    assertInstanceOf(Player.class, entity);
    assertEquals(0, ((Player) entity).getId());
  }

  // 03_game_state_move_and_queries-02
  @Test
  void testBoxMoveAndPlayerPositionsUnchanged() {
    GameState state = TestFixtures.state(5, 5, 3);
    Position boxFrom = TestFixtures.pos(2, 2);
    Position boxTo = TestFixtures.pos(3, 2);
    Position playerPosition = TestFixtures.pos(0, 0);
    TestFixtures.put(state, boxFrom, TestFixtures.box(1));
    TestFixtures.put(state, boxTo, TestFixtures.empty());
    TestFixtures.put(state, playerPosition, TestFixtures.player(0));

    state.move(boxFrom, boxTo);

    Entity movedBox = state.getEntity(boxTo);
    assertInstanceOf(Box.class, movedBox);
    assertEquals(1, ((Box) movedBox).getPlayerId());
    assertInstanceOf(Empty.class, state.getEntity(boxFrom));
    assertNotNull(state.getCurrentTransition().getMoves());
    assertEquals(1, state.getCurrentTransition().getMoves().size());
    assertEquals(boxTo, state.getCurrentTransition().getMoves().get(boxFrom));

    EList<Position> allPositions = state.getAllPlayerPositions();
    assertEquals(1, allPositions.size());
    assertTrue(allPositions.contains(playerPosition));
    assertTrue(state.getEntities().get(playerPosition) instanceof Player);
  }

  // 03_game_state_move_and_queries-03
  @Test
  void testMissingPlayerAndOutOfBoundsQueries() {
    GameState state = TestFixtures.state(5, 5, 3);
    Position playerPosition = TestFixtures.pos(1, 1);
    TestFixtures.put(state, playerPosition, TestFixtures.player(0));

    assertNull(state.getPlayerPositionById(7));
    assertNull(state.getPlayerPositionById(40));
    assertNull(state.getEntity(TestFixtures.pos(5, 5)));
    assertInstanceOf(Player.class, state.getEntity(playerPosition));
    assertEquals(0, ((Player) state.getEntity(playerPosition)).getId());
  }
}
