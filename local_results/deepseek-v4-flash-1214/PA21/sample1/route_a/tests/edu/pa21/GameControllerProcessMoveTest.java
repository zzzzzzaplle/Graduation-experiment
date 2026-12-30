package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GameControllerProcessMoveTest {

  @Test
  void test20_game_controller_process_move_01() {
    final GameBoard board = Fixtures.emptyBoard(1, 3);
    final Player player = Fixtures.placePlayer(board, 0, 0);
    Fixtures.placeExtraLife(board, 0, 1);
    final GameState state = Fixtures.stateWith(board);
    state.setNumLives(2);
    state.setNumMoves(0);
    state.setNumDeaths(0);
    final GameController controller = Fixtures.controllerWith(state);

    final MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getMoveStack().getMoves().size());
    assertSame(result, state.getMoveStack().getMoves().get(0));
    assertEquals(3, state.getNumLives());
    assertNull(Fixtures.cell(board, 0, 1).getEntity());
    assertSame(player, Fixtures.cell(board, 0, 2).getEntity());
  }

  @Test
  void test20_game_controller_process_move_02() {
    final GameBoard board = Fixtures.emptyBoard(3, 1);
    Fixtures.placePlayer(board, 0, 0);
    Fixtures.placeMine(board, 1, 0);
    final GameState state = Fixtures.stateWith(board);
    state.setNumLives(3);
    state.setNumMoves(0);
    state.setNumDeaths(0);
    final GameController controller = Fixtures.controllerWith(state);

    final MoveResult result = controller.processMove(Direction.DOWN);
    assertTrue(result instanceof Dead);
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getNumDeaths());
    assertEquals(2, state.getNumLives());
    assertTrue(state.getMoveStack().isEmpty());
  }

  @Test
  void test20_game_controller_process_move_03() {
    final GameBoard board = Fixtures.emptyBoard(2, 2);
    Fixtures.placeWall(board, 0, 0);
    Fixtures.placePlayer(board, 0, 1);
    final GameState state = Fixtures.stateWith(board);
    state.setNumLives(2);
    state.setNumMoves(0);
    state.setNumDeaths(0);
    final GameController controller = Fixtures.controllerWith(state);

    final MoveResult result = controller.processMove(Direction.LEFT);
    assertTrue(result instanceof Invalid);
    assertEquals(0, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
    assertEquals(2, state.getNumLives());
    assertTrue(state.getMoveStack().isEmpty());
  }
}
