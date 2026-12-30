package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GameControllerProcessUndoTest {

  @Test
  void test21_game_controller_process_undo_01() {
    final GameBoard board = Fixtures.emptyBoard(2, 2);
    final Player player = Fixtures.placePlayer(board, 0, 0);
    final GameState state = Fixtures.stateWith(board);
    state.setNumLives(2);
    state.setNumMoves(0);
    final GameController controller = Fixtures.controllerWith(state);

    assertFalse(controller.processUndo());
    assertEquals(0, state.getMoveStack().getPopCount());
    assertSame(player, Fixtures.cell(board, 0, 0).getEntity());
    assertEquals(0, state.getNumMoves());
    assertEquals(2, state.getNumLives());
  }

  @Test
  void test21_game_controller_process_undo_02() {
    final GameBoard board = Fixtures.emptyBoard(1, 4);
    final Player player = Fixtures.placePlayer(board, 0, 0);
    Fixtures.placeGem(board, 0, 1);
    Fixtures.placeExtraLife(board, 0, 2);
    final GameState state = Fixtures.stateWith(board);
    state.setNumLives(2);
    state.setNumMoves(0);
    final GameController controller = Fixtures.controllerWith(state);

    final MoveResult moveResult = controller.processMove(Direction.RIGHT);
    assertTrue(moveResult instanceof Alive);
    assertEquals(1, state.getMoveStack().getMoves().size());
    assertEquals(1, state.getNumMoves());
    assertSame(player, Fixtures.cell(board, 0, 3).getEntity());
    assertNull(Fixtures.cell(board, 0, 1).getEntity());
    assertNull(Fixtures.cell(board, 0, 2).getEntity());

    assertTrue(controller.processUndo());
    assertTrue(state.getMoveStack().isEmpty());
    assertEquals(1, state.getMoveStack().getPopCount());
    assertEquals(1, state.getNumMoves());
    assertSame(player, Fixtures.cell(board, 0, 0).getEntity());
    assertTrue(Fixtures.cell(board, 0, 1).getEntity() instanceof Gem);
    assertTrue(Fixtures.cell(board, 0, 2).getEntity() instanceof ExtraLife);
    assertEquals(2, state.getNumLives());
  }
}
