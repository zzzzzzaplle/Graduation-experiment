package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class Scenario18BoardControllerMakeMoveTest {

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
  void test18_board_controller_make_move_01() {
    // 18_board_controller_make_move-01
    Cell[][] cells = emptyCells(3, 4);
    Player player = TestSupport.F.createPlayer();
    cells[1][1] = TestSupport.entityCell(1, 1, player);
    cells[0][1] = TestSupport.wall(0, 1);
    GameBoard board = TestSupport.board(3, 4, cells);
    board.setPlayer(player);
    GameBoardController controller = TestSupport.boardController(board);

    MoveResult result = controller.makeMove(Direction.UP);
    assertTrue(result instanceof Invalid);
    assertEquals(1, result.getNewPosition().getRow());
    assertEquals(1, result.getNewPosition().getCol());
    assertSame(player, ((EntityCell) cells[1][1]).getEntity());
    assertSame(cells[1][1], player.getOwner());
    for (int r = 0; r < 3; r++) {
      for (int c = 0; c < 4; c++) {
        assertSame(cells[r][c], board.getBoard()[r][c]);
      }
    }
  }

  @Test
  void test18_board_controller_make_move_02() {
    // 18_board_controller_make_move-02
    Cell[][] cells = emptyCells(3, 4);
    Player player = TestSupport.F.createPlayer();
    Gem gem = TestSupport.F.createGem();
    cells[1][0] = TestSupport.entityCell(1, 0, player);
    EntityCell gemCell = TestSupport.entityCell(1, 1, gem);
    cells[1][1] = gemCell;
    GameBoard board = TestSupport.board(3, 4, cells);
    board.setPlayer(player);
    GameBoardController controller = TestSupport.boardController(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertEquals(1, alive.getOrigPosition().getRow());
    assertEquals(0, alive.getOrigPosition().getCol());
    assertEquals(1, alive.getNewPosition().getRow());
    assertEquals(3, alive.getNewPosition().getCol());
    assertEquals(1, alive.getCollectedGems().size());
    assertTrue(containsPosition(alive.getCollectedGems(), 1, 1));
    assertTrue(alive.getCollectedExtraLives().isEmpty());
    assertNull(gemCell.getEntity());
    assertSame(player, ((EntityCell) cells[1][3]).getEntity());
    assertSame(cells[1][3], player.getOwner());
  }

  @Test
  void test18_board_controller_make_move_03() {
    // 18_board_controller_make_move-03
    Cell[][] cells = emptyCells(3, 4);
    Player player = TestSupport.F.createPlayer();
    Gem gem = TestSupport.F.createGem();
    Mine mine = TestSupport.F.createMine();
    cells[1][0] = TestSupport.entityCell(1, 0, player);
    EntityCell gemCell = TestSupport.entityCell(1, 1, gem);
    cells[1][1] = gemCell;
    EntityCell mineCell = TestSupport.entityCell(1, 2, mine);
    cells[1][2] = mineCell;
    GameBoard board = TestSupport.board(3, 4, cells);
    board.setPlayer(player);
    GameBoardController controller = TestSupport.boardController(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);
    assertTrue(result instanceof Dead);
    Dead dead = (Dead) result;
    assertEquals(1, dead.getNewPosition().getRow());
    assertEquals(0, dead.getNewPosition().getCol());
    assertEquals(1, dead.getOrigPosition().getRow());
    assertEquals(0, dead.getOrigPosition().getCol());
    assertEquals(1, dead.getMinePosition().getRow());
    assertEquals(2, dead.getMinePosition().getCol());
    assertSame(gem, gemCell.getEntity());
    assertSame(player, ((EntityCell) cells[1][0]).getEntity());
    assertSame(cells[1][0], player.getOwner());
  }

  @Test
  void test18_board_controller_make_move_04() {
    // 18_board_controller_make_move-04
    Cell[][] cells = emptyCells(3, 4);
    Player player = TestSupport.F.createPlayer();
    ExtraLife extraLife = TestSupport.F.createExtraLife();
    cells[0][1] = TestSupport.entityCell(0, 1, player);
    EntityCell extraLifeCell = TestSupport.entityCell(1, 1, extraLife);
    cells[1][1] = extraLifeCell;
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
    assertTrue(alive.getCollectedGems().isEmpty());
    assertNull(extraLifeCell.getEntity());
    assertEquals(2, alive.getNewPosition().getRow());
    assertEquals(1, alive.getNewPosition().getCol());
    assertSame(player, stopCell.getEntity());
    assertSame(stopCell, player.getOwner());
  }
}
