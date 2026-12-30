package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class Scenario20GamecontrollerProcessMoveTest {

  private Cell[][] emptyCells(int rows, int cols) {
    Cell[][] cells = new Cell[rows][cols];
    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {
        cells[r][c] = TestSupport.entityCell(r, c, null);
      }
    }
    return cells;
  }

  @Test
  void test20_gamecontroller_process_move_01() {
    // 20_gamecontroller_process_move-01
    Cell[][] cells = emptyCells(3, 4);
    Player player = TestSupport.F.createPlayer();
    cells[1][1] = TestSupport.entityCell(1, 1, player);
    cells[0][1] = TestSupport.wall(0, 1);
    GameBoard board = TestSupport.board(3, 4, cells);
    board.setPlayer(player);
    GameState gameState = TestSupport.state(board, 3, 0);
    GameController controller = TestSupport.controller(gameState);

    MoveResult result = controller.processMove(Direction.UP);
    assertTrue(result instanceof Invalid);
    assertEquals(1, result.getNewPosition().getRow());
    assertEquals(1, result.getNewPosition().getCol());
    assertEquals(0, gameState.getNumMoves());
    assertEquals(0, gameState.getNumDeaths());
    assertEquals(3, gameState.getNumLives());
    assertTrue(gameState.getMoveStack().isEmpty());
    assertSame(player, ((EntityCell) cells[1][1]).getEntity());
    assertSame(cells[1][1], player.getOwner());
  }

  @Test
  void test20_gamecontroller_process_move_02() {
    // 20_gamecontroller_process_move-02
    Cell[][] cells = emptyCells(3, 4);
    Player player = TestSupport.F.createPlayer();
    ExtraLife extraLife = TestSupport.F.createExtraLife();
    cells[0][0] = TestSupport.entityCell(0, 0, player);
    EntityCell extraLifeCell = TestSupport.entityCell(0, 1, extraLife);
    cells[0][1] = extraLifeCell;
    GameBoard board = TestSupport.board(3, 4, cells);
    board.setPlayer(player);
    GameState gameState = TestSupport.state(board, 3, 0);
    GameController controller = TestSupport.controller(gameState);

    MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertEquals(1, gameState.getNumMoves());
    assertEquals(3 + alive.getCollectedExtraLives().size(), gameState.getNumLives());
    assertEquals(4, gameState.getNumLives());
    assertSame(alive, gameState.getMoveStack().getMoves().get(0));
    assertNull(extraLifeCell.getEntity());
    assertSame(player, ((EntityCell) cells[0][3]).getEntity());
    assertSame(cells[0][3], player.getOwner());
  }

  @Test
  void test20_gamecontroller_process_move_03() {
    // 20_gamecontroller_process_move-03
    Cell[][] cells = emptyCells(3, 4);
    Player player = TestSupport.F.createPlayer();
    Mine mine = TestSupport.F.createMine();
    cells[0][0] = TestSupport.entityCell(0, 0, player);
    EntityCell mineCell = TestSupport.entityCell(0, 2, mine);
    cells[0][2] = mineCell;
    GameBoard board = TestSupport.board(3, 4, cells);
    board.setPlayer(player);
    GameState gameState = TestSupport.state(board, 3, 0);
    GameController controller = TestSupport.controller(gameState);

    MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Dead);
    Dead dead = (Dead) result;
    assertEquals(0, dead.getMinePosition().getRow());
    assertEquals(2, dead.getMinePosition().getCol());
    assertEquals(1, gameState.getNumMoves());
    assertEquals(1, gameState.getNumDeaths());
    assertEquals(2, gameState.getNumLives());
    assertTrue(gameState.getMoveStack().isEmpty());
    assertSame(player, ((EntityCell) cells[0][0]).getEntity());
    assertSame(mine, mineCell.getEntity());
  }

  @Test
  void test20_gamecontroller_process_move_04() {
    // 20_gamecontroller_process_move-04
    Cell[][] cells = emptyCells(3, 4);
    Player player = TestSupport.F.createPlayer();
    ExtraLife extraLife = TestSupport.F.createExtraLife();
    cells[0][0] = TestSupport.entityCell(0, 0, player);
    EntityCell extraLifeCell = TestSupport.entityCell(0, 1, extraLife);
    cells[0][1] = extraLifeCell;
    GameBoard board = TestSupport.board(3, 4, cells);
    board.setPlayer(player);
    GameState gameState = TestSupport.state(board, -1, 0);
    GameController controller = TestSupport.controller(gameState);

    MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertEquals(1, gameState.getNumMoves());
    assertEquals(-1, gameState.getNumLives());
    assertSame(alive, gameState.getMoveStack().getMoves().get(0));
    assertNull(extraLifeCell.getEntity());
  }
}
