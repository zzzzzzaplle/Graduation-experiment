package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class Scenario19BoardControllerUndoMoveTest {

  private Cell[][] emptyCells(int rows, int cols) {
    Cell[][] cells = new Cell[rows][cols];
    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {
        cells[r][c] = TestSupport.entityCell(r, c, null);
      }
    }
    return cells;
  }

  private boolean containsPosition(EList<Position> positions, int row, int col) {
    for (Position p : positions) {
      if (p.getRow() == row && p.getCol() == col) {
        return true;
      }
    }
    return false;
  }

  @Test
  void test19_board_controller_undo_move_01() {
    // 19_board_controller_undo_move-01
    Cell[][] cells = emptyCells(3, 4);
    Player player = TestSupport.F.createPlayer();
    Gem gem = TestSupport.F.createGem();
    cells[1][0] = TestSupport.entityCell(1, 0, player);
    cells[1][1] = TestSupport.entityCell(1, 1, gem);
    GameBoard board = TestSupport.board(3, 4, cells);
    board.setPlayer(player);
    GameBoardController controller = TestSupport.boardController(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertEquals(1, alive.getCollectedGems().size());
    assertTrue(containsPosition(alive.getCollectedGems(), 1, 1));

    controller.undoMove(alive);
    assertSame(player, ((EntityCell) cells[1][0]).getEntity());
    assertSame(cells[1][0], player.getOwner());
    assertNull(((EntityCell) cells[1][3]).getEntity());
    assertTrue(((EntityCell) cells[1][1]).getEntity() instanceof Gem);
    assertNull(((EntityCell) cells[1][2]).getEntity());
  }

  @Test
  void test19_board_controller_undo_move_02() {
    // 19_board_controller_undo_move-02
    Cell[][] cells = emptyCells(3, 4);
    Player player = TestSupport.F.createPlayer();
    ExtraLife extraLife = TestSupport.F.createExtraLife();
    cells[0][1] = TestSupport.entityCell(0, 1, player);
    cells[1][1] = TestSupport.entityCell(1, 1, extraLife);
    StopCell stopCell = TestSupport.stopCell(2, 1, null);
    cells[2][1] = stopCell;
    GameBoard board = TestSupport.board(3, 4, cells);
    board.setPlayer(player);
    GameBoardController controller = TestSupport.boardController(board);

    MoveResult result = controller.makeMove(Direction.DOWN);
    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertEquals(1, alive.getCollectedExtraLives().size());
    assertTrue(containsPosition(alive.getCollectedExtraLives(), 1, 1));

    controller.undoMove(alive);
    assertSame(player, ((EntityCell) cells[0][1]).getEntity());
    assertSame(cells[0][1], player.getOwner());
    assertNull(stopCell.getEntity());
    assertTrue(((EntityCell) cells[1][1]).getEntity() instanceof ExtraLife);
    assertNull(((EntityCell) cells[0][0]).getEntity());
  }
}
