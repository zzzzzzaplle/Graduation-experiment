package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class BoardControllerUndoMoveTest {

  @Test
  void test19_board_controller_undo_move_01() {
    final GameBoard board = Fixtures.emptyBoard(1, 3);
    final Player player = Fixtures.placePlayer(board, 0, 0);
    Fixtures.placeGem(board, 0, 1);
    final GameBoardController controller = Fixtures.boardControllerWith(board);

    final MoveResult result = controller.makeMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    final Alive alive = (Alive) result;
    final List<Position> collected = alive.getCollectedGems();
    assertEquals(1, collected.size());
    assertEquals(1, collected.get(0).getCol());
    assertSame(player, Fixtures.cell(board, 0, 2).getEntity());

    controller.undoMove(alive);
    assertSame(player, Fixtures.cell(board, 0, 0).getEntity());
    assertNull(Fixtures.cell(board, 0, 2).getEntity());
    assertTrue(Fixtures.cell(board, 0, 1).getEntity() instanceof Gem);
    assertSame(player, board.getPlayer());
  }

  @Test
  void test19_board_controller_undo_move_02() {
    final GameBoard board = Fixtures.emptyBoard(1, 3);
    final Player player = Fixtures.placePlayer(board, 0, 0);
    Fixtures.placeExtraLife(board, 0, 1);
    final GameBoardController controller = Fixtures.boardControllerWith(board);

    final MoveResult result = controller.makeMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    final Alive alive = (Alive) result;
    final List<Position> collected = alive.getCollectedExtraLives();
    assertEquals(1, collected.size());
    assertEquals(1, collected.get(0).getCol());
    assertSame(player, Fixtures.cell(board, 0, 2).getEntity());

    controller.undoMove(alive);
    assertSame(player, Fixtures.cell(board, 0, 0).getEntity());
    assertTrue(Fixtures.cell(board, 0, 1).getEntity() instanceof ExtraLife);
    assertNull(Fixtures.cell(board, 0, 2).getEntity());
  }
}
